import { setGlobalOptions, logger } from "firebase-functions/v2";
import { onDocumentWritten, onDocumentCreated, onDocumentDeleted } from "firebase-functions/v2/firestore";
import * as functionsV1 from "firebase-functions/v1";
import { defineSecret } from "firebase-functions/params";
import { initializeApp } from "firebase-admin/app";
import { getFirestore, FieldValue, Timestamp, type DocumentData, type DocumentReference } from "firebase-admin/firestore";
import Anthropic from "@anthropic-ai/sdk";
import { moderatePost, type Outcome } from "./moderate";
import { classify } from "./llm";
import { fetchSourceText } from "./source";
import type { Post } from "./checks";
import { planCleanup, ANONYMOUS } from "./accountCleanup";
import { authorsToRecount, STATS_FIELD } from "./stats";
import { needsModeration, writeOutcome } from "./outcome";
import { shouldHold } from "./reports";
import { nextUsage } from "./usage";

initializeApp();
setGlobalOptions({ region: "europe-west3", maxInstances: 3 });

const ANTHROPIC_API_KEY = defineSecret("ANTHROPIC_API_KEY");
const db = getFirestore();
const NOT_FOUND = 5;

async function countRecent(uid: string): Promise<number> {
  const since = Timestamp.fromMillis(Date.now() - 24 * 60 * 60 * 1000);
  const [threads, replies] = await Promise.all([
    db.collection("threads").where("authorUid", "==", uid).where("createdAt", ">=", since).count().get(),
    db.collectionGroup("replies").where("authorUid", "==", uid).where("createdAt", ">=", since).count().get(),
  ]);
  return threads.data().count + replies.data().count;
}

async function countCheck(uid: string): Promise<number> {
  const ref = db.doc(`moderationUsage/${uid}`);
  return db.runTransaction(async (tx) => {
    const usage = nextUsage((await tx.get(ref)).data(), new Date());
    tx.set(ref, usage);
    return usage.checks;
  });
}

async function runModeration(ref: DocumentReference, data: DocumentData, post: Post, updateTime: Timestamp): Promise<void> {
  const client = new Anthropic({ apiKey: ANTHROPIC_API_KEY.value(), timeout: 20_000, maxRetries: 1 });
  let outcome: Outcome;
  try {
    outcome = await moderatePost(post, {
      countRecent,
      countCheck,
      fetchSourceText: (u) => fetchSourceText(u),
      classify: (input) => classify(client, input),
    });
  } catch (e) {
    logger.error("moderation failed", { path: ref.path, error: String(e) });
    outcome = { status: "needs_review", reason: "Verificarea automată nu a reușit", code: "auto_failed", sourceSupports: null };
  }
  const written = await writeOutcome<Timestamp>({
    update: (o, readAt) => ref.update(
      {
        status: o.status,
        moderation: {
          reason: o.reason,
          code: o.code,
          sourceSupports: o.sourceSupports,
          by: "auto",
          at: FieldValue.serverTimestamp(),
        },
      },
      { lastUpdateTime: readAt },
    ),
    read: async () => {
      const snap = await ref.get();
      return { data: snap.data(), readAt: snap.updateTime };
    },
  }, data, updateTime, outcome);
  if (written) logger.info("moderated", { path: ref.path, status: outcome.status, code: outcome.code });
}

export const moderateThread = onDocumentWritten(
  { document: "threads/{threadId}", secrets: [ANTHROPIC_API_KEY], timeoutSeconds: 60 },
  async (event) => {
    const after = event.data?.after;
    const data = after?.data();
    if (!after?.exists || !data || !needsModeration(event.data?.before.data(), data)) return;
    await runModeration(after.ref, data, {
      kind: "thread",
      themeId: String(data.themeId ?? ""),
      title: String(data.title ?? ""),
      body: String(data.body ?? ""),
      sourceUrl: typeof data.sourceUrl === "string" ? data.sourceUrl : undefined,
      authorUid: String(data.authorUid ?? ""),
    }, after.updateTime!);
  },
);

export const moderateReply = onDocumentWritten(
  { document: "threads/{threadId}/replies/{replyId}", secrets: [ANTHROPIC_API_KEY], timeoutSeconds: 60 },
  async (event) => {
    const after = event.data?.after;
    const data = after?.data();
    if (!after?.exists || !data || !needsModeration(event.data?.before.data(), data)) return;
    const thread = await db.doc(`threads/${event.params.threadId}`).get();
    if (!thread.exists) return;
    await runModeration(after.ref, data, {
      kind: "reply",
      themeId: String(thread.get("themeId") ?? ""),
      title: "",
      body: String(data.body ?? ""),
      thread: { title: String(thread.get("title") ?? ""), body: String(thread.get("body") ?? "") },
      sourceUrl: typeof data.sourceUrl === "string" ? data.sourceUrl : undefined,
      authorUid: String(data.authorUid ?? ""),
    }, after.updateTime!);
  },
);

export const countReplies = onDocumentWritten("threads/{threadId}/replies/{replyId}", async (event) => {
  const was = event.data?.before.data()?.status === "approved";
  const now = event.data?.after.data()?.status === "approved";
  if (was === now) return;
  const thread = db.doc(`threads/${event.params.threadId}`);
  try {
    await thread.update({ replyCount: FieldValue.increment(now ? 1 : -1) });
  } catch {
  }
});

export const onReport = onDocumentCreated("reports/{reportId}", async (event) => {
  const report = event.data;
  const data = report?.data();
  if (!report || !data) return;
  const path = String(data.path ?? "");
  const reporter = String(data.reporterUid ?? "");
  if (!/^threads\/[A-Za-z0-9_-]+(\/replies\/[A-Za-z0-9_-]+)?$/.test(path)) { await report.ref.delete(); return; }

  const same = await db.collection("reports").where("reporterUid", "==", reporter).where("path", "==", path).count().get();
  if (same.data().count > 1) { await report.ref.delete(); return; }

  const target = db.doc(path);
  await db.runTransaction(async (tx) => {
    const snap = await tx.get(target);
    if (!snap.exists) return;
    const n = Number(snap.get("reportCount") ?? 0) + 1;
    const update: DocumentData = { reportCount: n };
    if (shouldHold(n, snap.get("status"))) {
      update.status = "needs_review";
      update.moderation = {
        reason: "Raportată de 3 utilizatori", code: "reported", sourceSupports: null, by: "reports", at: FieldValue.serverTimestamp(),
      };
    }
    tx.update(target, update);
  });
});

async function recountStats(uid: string, kind: "thread" | "reply"): Promise<void> {
  const approved = kind === "thread"
    ? db.collection("threads").where("authorUid", "==", uid).where("status", "==", "approved")
    : db.collectionGroup("replies").where("authorUid", "==", uid).where("status", "==", "approved");
  const n = (await approved.count().get()).data().count;
  try {
    // update(), never set(): a deleted account must not get its users/{uid} document back.
    await db.doc(`users/${uid}`).update({
      [`stats.${STATS_FIELD[kind]}`]: n,
      "stats.updatedAt": FieldValue.serverTimestamp(),
    });
  } catch (e: unknown) {
    if ((e as { code?: number }).code === NOT_FOUND) return;
    throw e;
  }
}

export const threadStats = onDocumentWritten("threads/{threadId}", async (event) => {
  const uids = authorsToRecount(event.data?.before.data(), event.data?.after.data());
  await Promise.all(uids.map((uid) => recountStats(uid, "thread")));
});

export const replyStats = onDocumentWritten("threads/{threadId}/replies/{replyId}", async (event) => {
  const uids = authorsToRecount(event.data?.before.data(), event.data?.after.data());
  await Promise.all(uids.map((uid) => recountStats(uid, "reply")));
});

export const cleanupThread = onDocumentDeleted("threads/{threadId}", async (event) => {
  await db.recursiveDelete(db.collection(`threads/${event.params.threadId}/replies`));
});

export const onUserDeleted = functionsV1.region("europe-west3").auth.user().onDelete(async (user) => {
  const uid = user.uid;
  const [threads, replies, reports] = await Promise.all([
    db.collection("threads").where("authorUid", "==", uid).get(),
    db.collectionGroup("replies").where("authorUid", "==", uid).get(),
    db.collection("reports").where("reporterUid", "==", uid).get(),
  ]);
  const posts = [...threads.docs, ...replies.docs].map((d) => ({ path: d.ref.path, status: String(d.get("status") ?? "") }));
  const plan = planCleanup(uid, posts);
  const writer = db.bulkWriter();
  plan.deletePaths.forEach((p) => writer.delete(db.doc(p)));
  plan.anonymizePaths.forEach((p) => writer.update(db.doc(p), ANONYMOUS));
  reports.docs.forEach((d) => writer.update(d.ref, { reporterUid: "deleted" }));
  await writer.close();
  logger.info("account cleaned", { deleted: plan.deletePaths.length, anonymized: plan.anonymizePaths.length });
});
