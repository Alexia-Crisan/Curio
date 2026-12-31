import { describe, it, expect } from "vitest";
import { moderatePost, type Deps } from "../src/moderate";
import type { Post } from "../src/checks";
import type { ClassifyInput } from "../src/llm";
import type { ModerationVerdict } from "../src/verdict";

const post: Post = { kind: "thread", themeId: "space", title: "Olympus Mons", body: "Are 22 km.", sourceUrl: "https://nasa.gov", authorUid: "u1" };
const verdict = (o: Partial<ModerationVerdict> = {}): ModerationVerdict => ({
  offensive: false, spam: false, risky_advice: false, on_topic: "da", factual_claim: true, source_supports: "da", reason: "", ...o,
});
const deps = (o: Partial<Deps> = {}): Deps => ({
  countRecent: async () => 1,
  countCheck: async () => 1,
  fetchSourceText: async () => "Olympus Mons are aproape 22 km.",
  classify: async () => verdict(),
  ...o,
});
const spy = () => {
  const calls: ClassifyInput[] = [];
  return { calls, classify: async (i: ClassifyInput) => { calls.push(i); return verdict(); } };
};

describe("moderatePost", () => {
  it("approves a sourced, supported fact", async () =>
    expect(await moderatePost(post, deps())).toMatchObject({ status: "approved", code: "ok" }));
  it("rejects offensive text", async () =>
    expect((await moderatePost(post, deps({ classify: async () => verdict({ offensive: true }) }))).status).toBe("rejected"));
  it("rejects over the daily limit without calling the LLM", async () => {
    const s = spy();
    const r = await moderatePost(post, deps({ countRecent: async () => 11, classify: s.classify }));
    expect(r).toMatchObject({ status: "rejected", code: "rate_limit" });
    expect(s.calls).toHaveLength(0);
  });
  it("after 30 checks in a day a moderator decides, without calling the LLM", async () => {
    const s = spy();
    const r = await moderatePost(post, deps({ countCheck: async () => 31, classify: s.classify }));
    expect(r).toMatchObject({ status: "needs_review", code: "rate_limit" });
    expect(s.calls).toHaveLength(0);
    expect((await moderatePost(post, deps({ countCheck: async () => 30 }))).status).toBe("approved");
  });
  it("a post with personal data does not use up a check", async () => {
    let used = 0;
    await moderatePost({ ...post, body: "Sună-mă la 0722 123 456" }, deps({ countCheck: async () => ++used }));
    expect(used).toBe(0);
  });
  it("unreadable source -> needs_review with a clear reason", async () => {
    const r = await moderatePost(post, deps({ fetchSourceText: async () => { throw new Error("private"); } }));
    expect(r).toMatchObject({ status: "needs_review", reason: "Sursa nu a putut fi citită", code: "source_unreadable" });
  });
  it("LLM failure -> needs_review, never approved", async () =>
    expect((await moderatePost(post, deps({ classify: async () => null }))).status).toBe("needs_review"));

  it("an off-topic thread is rejected with the theme's name", async () => {
    const r = await moderatePost({ ...post, title: "Meciul de aseară", body: "Ce gol a dat!", sourceUrl: undefined },
      deps({ classify: async () => verdict({ on_topic: "nu", factual_claim: false }) }));
    expect(r).toMatchObject({ status: "rejected", reason: "Nu ține de tema Spațiu", code: "off_topic" });
  });
  it("an unknown theme is rejected without calling the LLM", async () => {
    const s = spy();
    const r = await moderatePost({ ...post, themeId: "football" }, deps({ classify: s.classify }));
    expect(r).toMatchObject({ status: "rejected", code: "unknown_theme" });
    expect(s.calls).toHaveLength(0);
  });
  it("personal data goes to review and is never sent to the LLM or the source fetcher", async () => {
    const s = spy();
    let fetched = false;
    const r = await moderatePost({ ...post, body: "Scrie-mi la ana.pop@gmail.com" },
      deps({ classify: s.classify, fetchSourceText: async () => { fetched = true; return ""; } }));
    expect(r).toMatchObject({ status: "needs_review", code: "personal_data" });
    expect(s.calls).toHaveLength(0);
    expect(fetched).toBe(false);
  });
  it("a reply is judged with its theme and its thread", async () => {
    const s = spy();
    await moderatePost(
      { kind: "reply", themeId: "art", title: "", body: "Mulțumesc!", authorUid: "u1", thread: { title: "Dormitorul", body: "Van Gogh l-a pictat de trei ori." } },
      deps({ classify: s.classify }),
    );
    expect(s.calls[0]).toMatchObject({ kind: "reply", theme: { id: "art", name: "Artă" }, thread: { title: "Dormitorul" } });
  });
  it("a thread never carries a discussion block", async () => {
    const s = spy();
    await moderatePost({ ...post, thread: { title: "x", body: "y" } }, deps({ classify: s.classify }));
    expect(s.calls[0].thread).toBeUndefined();
  });
});
