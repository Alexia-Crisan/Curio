import { readFileSync } from "node:fs";
import { afterAll, beforeAll, beforeEach, describe, it } from "vitest";
import {
  assertFails, assertSucceeds, initializeTestEnvironment, RulesTestEnvironment,
} from "@firebase/rules-unit-testing";
import {
  collection, collectionGroup, deleteDoc, deleteField, doc, getDoc, getDocs, orderBy, query, serverTimestamp, setDoc, updateDoc, where,
} from "firebase/firestore";

let env: RulesTestEnvironment;

const thread = (over: Record<string, unknown> = {}) => ({
  themeId: "space",
  authorUid: "alice",
  authorName: "Alice",
  title: "Inelele lui Saturn",
  body: "Sunt făcute mai ales din gheață.",
  sourceUrl: "https://science.nasa.gov/saturn/",
  status: "pending",
  reportCount: 0,
  replyCount: 0,
  createdAt: 1,
  ...over,
});

// What the app sends: the rules accept only the server's date.
const newThread = (over: Record<string, unknown> = {}) => thread({ createdAt: serverTimestamp(), ...over });

const as = (uid: string) => env.authenticatedContext(uid).firestore();
const asVerified = (uid: string) => env.authenticatedContext(uid, { email_verified: true }).firestore();
const anon = () => env.unauthenticatedContext().firestore();

async function seed(path: string, data: Record<string, unknown>) {
  await env.withSecurityRulesDisabled(async (ctx) => {
    await setDoc(doc(ctx.firestore(), path), data);
  });
}

beforeAll(async () => {
  env = await initializeTestEnvironment({
    projectId: "demo-curio",
    firestore: { rules: readFileSync("firestore.rules", "utf8"), host: "127.0.0.1", port: 8080 },
  });
});
afterAll(async () => { await env.cleanup(); });
beforeEach(async () => {
  await env.clearFirestore();
  await seed("users/mod", { displayName: "Mod", themes: ["space"], role: "moderator", createdAt: 1 });
  await seed("users/alice", { displayName: "Alice", themes: ["space"], role: "user", createdAt: 1 });
});

describe("users", () => {
  it("a user can read their own profile, a moderator can read any profile, another user cannot", async () => {
    await assertSucceeds(getDoc(doc(as("alice"), "users/alice")));
    await assertSucceeds(getDoc(doc(as("mod"), "users/alice")));
    await assertFails(getDoc(doc(as("bob"), "users/alice")));
  });

  it("a user can create their own profile with allowed keys and valid limits", async () => {
    await assertSucceeds(setDoc(doc(as("bob"), "users/bob"), {
      displayName: "Bob",
      themes: ["space"],
      role: "user",
      createdAt: 1,
    }));
  });

  it("create with unknown key or invalid values fails", async () => {
    await assertFails(setDoc(doc(as("bob"), "users/bob"), {
      displayName: "Bob",
      themes: ["space"],
      role: "user",
      createdAt: 1,
      email: "bob@example.com",
    }));
    await assertFails(setDoc(doc(as("bob"), "users/bob"), {
      displayName: "Bob",
      themes: ["space"],
      role: "user",
      createdAt: 1,
      stats: { points: 10 },
    }));
    await assertFails(setDoc(doc(as("bob"), "users/bob"), {
      displayName: "",
      themes: ["space"],
      role: "user",
      createdAt: 1,
    }));
    await assertFails(setDoc(doc(as("bob"), "users/bob"), {
      displayName: "a".repeat(41),
      themes: ["space"],
      role: "user",
      createdAt: 1,
    }));
    await assertFails(setDoc(doc(as("bob"), "users/bob"), {
      displayName: "Bob",
      themes: ["1", "2", "3", "4", "5", "6"],
      role: "user",
      createdAt: 1,
    }));
    await assertFails(setDoc(doc(as("bob"), "users/bob"), {
      displayName: "Bob",
      themes: ["space"],
      role: "moderator",
      createdAt: 1,
    }));
  });

  it("update allows only displayName and themes and validates limits", async () => {
    await assertSucceeds(updateDoc(doc(as("alice"), "users/alice"), {
      displayName: "Alice V2",
      themes: ["space", "art"],
    }));
    await assertFails(updateDoc(doc(as("alice"), "users/alice"), {
      role: "moderator",
    }));
    await assertFails(updateDoc(doc(as("alice"), "users/alice"), {
      stats: { points: 100 },
    }));
  });

  it("a client cannot delete its profile", async () => {
    await assertFails(deleteDoc(doc(as("alice"), "users/alice")));
  });
});

describe("threads: create", () => {
  it("a signed-out visitor cannot create a thread", async () => {
    await assertFails(setDoc(doc(anon(), "threads/t1"), newThread()));
  });
  it("an unverified signed-in user cannot create a thread", async () => {
    await assertFails(setDoc(doc(as("alice"), "threads/t1"), newThread()));
  });
  it("a verified user can create a pending thread as themselves", async () => {
    await assertSucceeds(setDoc(doc(asVerified("alice"), "threads/t1"), newThread()));
  });
  it("a verified user cannot publish directly or post as someone else", async () => {
    await assertFails(setDoc(doc(asVerified("alice"), "threads/t1"), newThread({ status: "approved" })));
    await assertFails(setDoc(doc(asVerified("alice"), "threads/t2"), newThread({ authorUid: "bob" })));
  });
  it("lengths and the source link are checked", async () => {
    await assertFails(setDoc(doc(asVerified("alice"), "threads/t1"), newThread({ title: "x".repeat(121) })));
    await assertFails(setDoc(doc(asVerified("alice"), "threads/t2"), newThread({ body: "x".repeat(2001) })));
    await assertFails(setDoc(doc(asVerified("alice"), "threads/t3"), newThread({ sourceUrl: "http://exemplu.ro" })));
  });
});

describe("threads: server-owned fields on create", () => {
  it("a new post cannot be back-dated, start with counters or carry extra fields", async () => {
    const bad = [{ createdAt: 1 }, { reportCount: -5 }, { replyCount: 3 }, { moderation: { by: "mod" } }, { authorName: "x".repeat(41) }];
    for (const [i, over] of bad.entries()) {
      await assertFails(setDoc(doc(asVerified("alice"), `threads/b${i}`), newThread(over)));
    }
  });
});

describe("threads: read", () => {
  it("others see only approved threads", async () => {
    await seed("threads/p", thread({ status: "pending" }));
    await seed("threads/a", thread({ status: "approved" }));
    await assertFails(getDoc(doc(as("bob"), "threads/p")));
    await assertSucceeds(getDoc(doc(as("bob"), "threads/a")));
    await assertSucceeds(getDoc(doc(anon(), "threads/a")));
  });
  it("the author sees their own pending thread, a moderator sees everything", async () => {
    await seed("threads/p", thread({ status: "pending" }));
    await assertSucceeds(getDoc(doc(as("alice"), "threads/p")));
    await assertSucceeds(getDoc(doc(as("mod"), "threads/p")));
  });
  it("a list query must filter on approved", async () => {
    await seed("threads/a", thread({ status: "approved" }));
    await assertSucceeds(getDocs(query(collection(as("bob"), "threads"), where("status", "==", "approved"))));
    await assertFails(getDocs(collection(as("bob"), "threads")));
  });
});

describe("threads: update and delete", () => {
  it("an author's edit must go back to pending", async () => {
    await seed("threads/a", thread({ status: "approved" }));
    await assertFails(updateDoc(doc(asVerified("alice"), "threads/a"), { body: "Text nou." }));
    await assertSucceeds(updateDoc(doc(asVerified("alice"), "threads/a"), {
      body: "Text nou.", status: "pending", sourceUrl: deleteField(), editedAt: serverTimestamp(),
    }));
  });
  it("editing requires a verified e-mail", async () => {
    await seed("threads/a", thread({ status: "approved" }));
    await assertFails(updateDoc(doc(as("alice"), "threads/a"), { body: "Text nou.", status: "pending" }));
  });
  it("an author cannot touch counters, the date, the theme or the moderation result", async () => {
    await seed("threads/a", thread({ status: "approved", reportCount: 2 }));
    const extras = [{ reportCount: 0 }, { replyCount: 99 }, { createdAt: 0 }, { themeId: "art" }, { authorName: "Mod" }, { moderation: { by: "mod" } }];
    for (const extra of extras) {
      await assertFails(updateDoc(doc(asVerified("alice"), "threads/a"), { body: "Text nou.", status: "pending", ...extra }));
    }
  });
  it("someone else cannot edit the thread", async () => {
    await seed("threads/a", thread({ status: "approved" }));
    await assertFails(updateDoc(doc(asVerified("bob"), "threads/a"), { body: "x", status: "pending" }));
  });
  it("a moderator can change only status and moderation", async () => {
    await seed("threads/p", thread({ status: "needs_review" }));
    await assertSucceeds(updateDoc(doc(as("mod"), "threads/p"), { status: "approved", moderation: { reason: "", by: "human" } }));
    await assertFails(updateDoc(doc(as("mod"), "threads/p"), { title: "Alt titlu" }));
  });
  it("the author and a moderator can delete, others cannot", async () => {
    await seed("threads/a", thread());
    await seed("threads/b", thread());
    await assertFails(deleteDoc(doc(as("bob"), "threads/a")));
    await assertSucceeds(deleteDoc(doc(as("alice"), "threads/a")));
    await assertSucceeds(deleteDoc(doc(as("mod"), "threads/b")));
  });
});

describe("replies and reports", () => {
  it("a reply requires a verified user", async () => {
    await seed("threads/a", thread({ status: "approved" }));
    const r = { authorUid: "bob", authorName: "Bob", body: "Și au și pietre.", status: "pending", reportCount: 0, createdAt: serverTimestamp() };
    await assertFails(setDoc(doc(as("bob"), "threads/a/replies/r1"), r));
    await assertSucceeds(setDoc(doc(asVerified("bob"), "threads/a/replies/r1"), r));
    await assertFails(setDoc(doc(asVerified("bob"), "threads/a/replies/r2"), { ...r, status: "approved" }));
    await assertFails(getDoc(doc(as("alice"), "threads/a/replies/r1")));
  });
  it("an author edits only the text of a reply", async () => {
    await seed("threads/a", thread({ status: "approved" }));
    await seed("threads/a/replies/r1", { authorUid: "bob", authorName: "Bob", body: "Unu.", status: "approved", reportCount: 2, createdAt: 2 });
    await assertSucceeds(updateDoc(doc(asVerified("bob"), "threads/a/replies/r1"), { body: "Doi.", status: "pending", editedAt: serverTimestamp() }));
    await assertFails(updateDoc(doc(asVerified("bob"), "threads/a/replies/r1"), { body: "Trei.", status: "pending", reportCount: 0 }));
  });
  it("only a moderator can list held replies from all discussions", async () => {
    await seed("threads/a", thread({ status: "approved" }));
    await seed("threads/a/replies/r1", { authorUid: "bob", authorName: "Bob", body: "0722 123 456", status: "needs_review", reportCount: 0, createdAt: 2 });
    const held = (uid: string) => query(collectionGroup(as(uid), "replies"), where("status", "==", "needs_review"), orderBy("createdAt"));
    await assertSucceeds(getDocs(held("mod")));
    await assertFails(getDocs(held("alice")));
  });
  it("anyone signed in can report, only moderators read reports", async () => {
    const rep = { reporterUid: "bob", path: "threads/a", reason: "jignire", createdAt: serverTimestamp() };
    await assertSucceeds(setDoc(doc(as("bob"), "reports/x"), rep));
    await assertFails(setDoc(doc(as("bob"), "reports/y"), { ...rep, reporterUid: "alice" }));
    await assertFails(setDoc(doc(as("bob"), "reports/z"), { ...rep, path: "users/alice" }));
    await assertFails(setDoc(doc(as("bob"), "reports/w"), { ...rep, reason: "x".repeat(501) }));
    await assertFails(getDoc(doc(as("bob"), "reports/x")));
    await assertSucceeds(getDoc(doc(as("mod"), "reports/x")));
  });
});

describe("social counters (A7)", () => {
  const withStats = { displayName: "Alice", themes: ["space"], role: "user", createdAt: 1, stats: { threadsApproved: 2, repliesApproved: 5 } };

  it("the owner reads their counters and can still edit name and themes", async () => {
    await seed("users/alice", withStats);
    await assertSucceeds(getDoc(doc(as("alice"), "users/alice")));
    await assertSucceeds(updateDoc(doc(as("alice"), "users/alice"), { displayName: "Alice B", themes: ["art"] }));
  });

  it("nobody but the server can change the counters", async () => {
    await seed("users/alice", withStats);
    await assertFails(updateDoc(doc(as("alice"), "users/alice"), { "stats.threadsApproved": 99 }));
    await assertFails(updateDoc(doc(as("alice"), "users/alice"), { displayName: "Alice", stats: { threadsApproved: 99, repliesApproved: 99 } }));
    await assertFails(updateDoc(doc(as("mod"), "users/alice"), { "stats.repliesApproved": 0 }));
  });

  it("a moderator decision may not add other fields (the app must not write moderationReason)", async () => {
    await seed("threads/p", thread({ status: "needs_review" }));
    await assertFails(updateDoc(doc(as("mod"), "threads/p"), {
      status: "approved", moderation: { reason: "", by: "mod" }, moderationReason: "",
    }));
    await assertSucceeds(updateDoc(doc(as("mod"), "threads/p"), {
      status: "approved", moderation: { reason: "", code: "manual", by: "mod" },
    }));
  });

  it("nobody but the server sees or changes the count of automatic checks", async () => {
    await seed("moderationUsage/alice", { day: "2027-01-05", checks: 30 });
    for (const uid of ["alice", "mod"]) {
      await assertFails(getDoc(doc(as(uid), "moderationUsage/alice")));
      await assertFails(setDoc(doc(as(uid), "moderationUsage/alice"), { day: "2027-01-05", checks: 0 }));
    }
  });
});
