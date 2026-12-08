import { describe, it, expect } from "vitest";
import { decide, type DecideContext } from "../src/decide";
import type { ModerationVerdict } from "../src/verdict";

const base: ModerationVerdict = {
  offensive: false, spam: false, risky_advice: false, on_topic: "da", factual_claim: true, source_supports: "da", reason: "",
};
const v = (o: Partial<ModerationVerdict>) => ({ ...base, ...o });
const ctx = (o: Partial<DecideContext> = {}): DecideContext => ({ themeName: "Spațiu", kind: "thread", hasSource: true, ...o });

describe("decide", () => {
  it.each([
    ["null verdict", null, ctx(), "needs_review", "auto_failed"],
    ["offensive wins over everything", v({ offensive: true, spam: true, on_topic: "nu" }), ctx(), "rejected", "offensive"],
    ["spam", v({ spam: true }), ctx(), "rejected", "spam"],
    ["off topic", v({ on_topic: "nu" }), ctx(), "rejected", "off_topic"],
    ["off topic beats risky advice", v({ on_topic: "nu", risky_advice: true }), ctx(), "rejected", "off_topic"],
    ["risky advice", v({ risky_advice: true }), ctx(), "needs_review", "risky_advice"],
    ["partly off topic", v({ on_topic: "partial" }), ctx(), "needs_review", "partly_off_topic"],
    ["partly off topic, even with a good source", v({ on_topic: "partial", source_supports: "da" }), ctx(), "needs_review", "partly_off_topic"],
    ["opinion, no fact", v({ factual_claim: false, source_supports: "fara_sursa" }), ctx({ hasSource: false }), "approved", "ok"],
    ["fact without source", v({ source_supports: "fara_sursa" }), ctx({ hasSource: false }), "needs_review", "no_source"],
    ["fact, source given but unreadable", v({ source_supports: "da" }), ctx({ hasSource: false }), "needs_review", "no_source"],
    ["source contradicts", v({ source_supports: "nu" }), ctx(), "rejected", "source_contradicts"],
    ["source partial", v({ source_supports: "partial" }), ctx(), "needs_review", "source_partial"],
    ["source supports", v({}), ctx(), "approved", "ok"],
  ] as const)("%s", (_name, verdict, c, status, code) => {
    expect(decide(verdict as ModerationVerdict | null, c)).toMatchObject({ status, code });
  });

  it("rejection always carries a reason", () => {
    expect(decide(v({ source_supports: "nu" }), ctx()).reason).toBe("Sursa nu susține afirmația");
  });

  it("off-topic reasons name the theme, and the discussion for replies", () => {
    expect(decide(v({ on_topic: "nu" }), ctx()).reason).toBe("Nu ține de tema Spațiu");
    expect(decide(v({ on_topic: "nu" }), ctx({ themeName: "Artă", kind: "reply" })).reason)
      .toBe("Nu ține de discuție sau de tema Artă");
  });
});
