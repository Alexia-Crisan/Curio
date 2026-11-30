import { describe, it, expect } from "vitest";
import { decide } from "../src/decide";
import type { ModerationVerdict } from "../src/verdict";

const base: ModerationVerdict = {
  offensive: false, spam: false, risky_advice: false, factual_claim: true, source_supports: "da", reason: "",
};
const v = (o: Partial<ModerationVerdict>) => ({ ...base, ...o });

describe("decide", () => {
  it.each([
    ["null verdict", null, true, "needs_review"],
    ["offensive wins over everything", v({ offensive: true, spam: true }), true, "rejected"],
    ["spam", v({ spam: true }), true, "rejected"],
    ["risky advice", v({ risky_advice: true }), true, "needs_review"],
    ["opinion, no fact", v({ factual_claim: false, source_supports: "fara_sursa" }), false, "approved"],
    ["fact without source", v({ source_supports: "fara_sursa" }), false, "needs_review"],
    ["fact, source given but unreadable", v({ source_supports: "da" }), false, "needs_review"],
    ["source contradicts", v({ source_supports: "nu" }), true, "rejected"],
    ["source partial", v({ source_supports: "partial" }), true, "needs_review"],
    ["source supports", v({}), true, "approved"],
  ] as const)("%s", (_name, verdict, hasSource, expected) => {
    expect(decide(verdict as ModerationVerdict | null, hasSource).status).toBe(expected);
  });

  it("rejection always carries a reason", () => {
    expect(decide(v({ source_supports: "nu" }), true).reason).toBe("Sursa nu susține afirmația");
  });
});
