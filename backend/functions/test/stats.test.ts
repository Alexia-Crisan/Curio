import { describe, it, expect } from "vitest";
import { authorsToRecount } from "../src/stats";

const doc = (status: string, authorUid = "u1") => ({ status, authorUid });

describe("authorsToRecount", () => {
  it.each([
    ["pending -> approved", doc("pending"), doc("approved"), ["u1"]],
    ["approved -> pending (edited)", doc("approved"), doc("pending"), ["u1"]],
    ["approved -> needs_review (reported)", doc("approved"), doc("needs_review"), ["u1"]],
    ["approved post deleted", doc("approved"), undefined, ["u1"]],
    ["created already approved", undefined, doc("approved"), ["u1"]],
    ["pending -> rejected", doc("pending"), doc("rejected"), []],
    ["pending post deleted", doc("pending"), undefined, []],
    ["approved, only replyCount changed", doc("approved"), doc("approved"), []],
    ["approved post anonymized after account deletion", doc("approved"), doc("approved", "deleted"), ["u1"]],
    ["missing author", { status: "approved" }, undefined, []],
  ] as const)("%s", (_name, before, after, expected) => {
    expect(authorsToRecount(before, after)).toEqual(expected);
  });
});
