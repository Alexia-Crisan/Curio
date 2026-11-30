import { describe, it, expect } from "vitest";
import { basicChecks, rateCheck, type Post } from "../src/checks";

const post = (o: Partial<Post> = {}): Post => ({
  kind: "thread", themeId: "space", title: "Olympus Mons", body: "Cel mai înalt vulcan.", authorUid: "u1", ...o,
});

describe("basicChecks", () => {
  it("accepts a normal thread", () => expect(basicChecks(post()).ok).toBe(true));
  it("rejects a short title", () => expect(basicChecks(post({ title: "ab" })).ok).toBe(false));
  it("ignores title length for replies", () => expect(basicChecks(post({ kind: "reply", title: "" })).ok).toBe(true));
  it("rejects an empty body", () => expect(basicChecks(post({ body: "   " })).ok).toBe(false));
  it("rejects a body over 2000", () => expect(basicChecks(post({ body: "x".repeat(2001) })).ok).toBe(false));
  it("rejects http links", () => expect(basicChecks(post({ sourceUrl: "http://nasa.gov" })).ok).toBe(false));
  it("rejects javascript: links", () => expect(basicChecks(post({ sourceUrl: "javascript:alert(1)" })).ok).toBe(false));
  it("accepts https links", () => expect(basicChecks(post({ sourceUrl: "https://nasa.gov/mars" })).ok).toBe(true));
});

describe("rateCheck", () => {
  it("allows the 10th post", () => expect(rateCheck(10).ok).toBe(true));
  it("blocks the 11th post", () => expect(rateCheck(11).ok).toBe(false));
});
