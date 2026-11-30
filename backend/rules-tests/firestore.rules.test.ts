import { readFileSync } from "node:fs";
import { afterAll, beforeAll, beforeEach, describe, it } from "vitest";
import {
  assertFails, assertSucceeds, initializeTestEnvironment, RulesTestEnvironment,
} from "@firebase/rules-unit-testing";
import {
  collection, deleteDoc, doc, getDoc, getDocs, query, setDoc, updateDoc, where,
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

const as = (uid: string) => env.authenticatedContext(uid).firestore();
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
  it("a user can create their own profile as a normal user", async () => {
    await assertSucceeds(setDoc(doc(as("bob"), "users/bob"), { displayName: "Bob", themes: [], role: "user", createdAt: 1 }));
  });
  it("a user cannot make themselves a moderator", async () => {
    await assertFails(setDoc(doc(as("bob"), "users/bob"), { displayName: "Bob", themes: [], role: "moderator", createdAt: 1 }));
    await assertFails(updateDoc(doc(as("alice"), "users/alice"), { role: "moderator" }));
  });
});

describe("threads: create", () => {
  it("a signed-out visitor cannot create a thread", async () => {
    await assertFails(setDoc(doc(anon(), "threads/t1"), thread()));
  });
  it("a user can create a pending thread as themselves", async () => {
    await assertSucceeds(setDoc(doc(as("alice"), "threads/t1"), thread()));
  });
  it("a user cannot publish directly or post as someone else", async () => {
    await assertFails(setDoc(doc(as("alice"), "threads/t1"), thread({ status: "approved" })));
    await assertFails(setDoc(doc(as("alice"), "threads/t2"), thread({ authorUid: "bob" })));
  });
  it("lengths and the source link are checked", async () => {
    await assertFails(setDoc(doc(as("alice"), "threads/t1"), thread({ title: "x".repeat(121) })));
    await assertFails(setDoc(doc(as("alice"), "threads/t2"), thread({ body: "x".repeat(2001) })));
    await assertFails(setDoc(doc(as("alice"), "threads/t3"), thread({ sourceUrl: "http://exemplu.ro" })));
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
    await assertFails(updateDoc(doc(as("alice"), "threads/a"), { body: "Text nou." }));
    await assertSucceeds(updateDoc(doc(as("alice"), "threads/a"), { body: "Text nou.", status: "pending" }));
  });
  it("someone else cannot edit the thread", async () => {
    await seed("threads/a", thread({ status: "approved" }));
    await assertFails(updateDoc(doc(as("bob"), "threads/a"), { body: "x", status: "pending" }));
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
  it("a reply follows the same rules", async () => {
    await seed("threads/a", thread({ status: "approved" }));
    const r = { authorUid: "bob", authorName: "Bob", body: "Și au și pietre.", status: "pending", reportCount: 0, createdAt: 2 };
    await assertSucceeds(setDoc(doc(as("bob"), "threads/a/replies/r1"), r));
    await assertFails(setDoc(doc(as("bob"), "threads/a/replies/r2"), { ...r, status: "approved" }));
    await assertFails(getDoc(doc(as("alice"), "threads/a/replies/r1")));
  });
  it("anyone signed in can report, only moderators read reports", async () => {
    const rep = { reporterUid: "bob", path: "threads/a", reason: "jignire", createdAt: 3 };
    await assertSucceeds(setDoc(doc(as("bob"), "reports/x"), rep));
    await assertFails(setDoc(doc(as("bob"), "reports/y"), { ...rep, reporterUid: "alice" }));
    await assertFails(getDoc(doc(as("bob"), "reports/x")));
    await assertSucceeds(getDoc(doc(as("mod"), "reports/x")));
  });
});
