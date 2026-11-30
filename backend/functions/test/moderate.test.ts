import { describe, it, expect } from "vitest";
import { moderatePost, type Deps } from "../src/moderate";
import type { Post } from "../src/checks";
import type { ModerationVerdict } from "../src/verdict";

const post: Post = { kind: "thread", themeId: "space", title: "Olympus Mons", body: "Are 22 km.", sourceUrl: "https://nasa.gov", authorUid: "u1" };
const verdict = (o: Partial<ModerationVerdict> = {}): ModerationVerdict => ({
  offensive: false, spam: false, risky_advice: false, factual_claim: true, source_supports: "da", reason: "", ...o,
});
const deps = (o: Partial<Deps> = {}): Deps => ({
  countRecent: async () => 1,
  fetchSourceText: async () => "Olympus Mons are aproape 22 km.",
  classify: async () => verdict(),
  ...o,
});

describe("moderatePost", () => {
  it("approves a sourced, supported fact", async () => expect((await moderatePost(post, deps())).status).toBe("approved"));
  it("rejects offensive text", async () =>
    expect((await moderatePost(post, deps({ classify: async () => verdict({ offensive: true }) }))).status).toBe("rejected"));
  it("rejects over the daily limit without calling the LLM", async () => {
    let called = false;
    const r = await moderatePost(post, deps({ countRecent: async () => 11, classify: async () => { called = true; return verdict(); } }));
    expect(r.status).toBe("rejected");
    expect(called).toBe(false);
  });
  it("unreadable source -> needs_review with a clear reason", async () => {
    const r = await moderatePost(post, deps({ fetchSourceText: async () => { throw new Error("private"); } }));
    expect(r).toMatchObject({ status: "needs_review", reason: "Sursa nu a putut fi citită" });
  });
  it("LLM failure -> needs_review, never approved", async () =>
    expect((await moderatePost(post, deps({ classify: async () => null }))).status).toBe("needs_review"));
});
