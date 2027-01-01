import { describe, it, expect } from "vitest";
import { needsModeration, writeOutcome, type PostData } from "../src/outcome";
import { shouldHold } from "../src/reports";
import { nextUsage } from "../src/usage";
import type { Outcome } from "../src/moderate";

const ok: Outcome = { status: "approved", reason: "", code: "ok", sourceSupports: "da" };
const pending = { status: "pending", title: "Marte", body: "Text", reportCount: 0 };

/** A small document that refuses a write made on an old version, like Firestore does. */
function fakeDoc(data: PostData, version = 1) {
  const doc = {
    data, version, writes: 0,
    update: async (o: Outcome, readAt: number) => {
      if (!doc.data) throw Object.assign(new Error("gone"), { code: 5 });
      if (readAt !== doc.version) throw Object.assign(new Error("changed"), { code: 9 });
      doc.data = { ...doc.data, status: o.status }; doc.version++; doc.writes++;
    },
    read: async () => ({ data: doc.data, readAt: doc.data ? doc.version : undefined }),
  };
  return doc;
}

describe("needsModeration", () => {
  it("checks new and changed text, not counter changes", () => {
    expect(needsModeration(undefined, pending)).toBe(true);
    expect(needsModeration({ ...pending, status: "approved" }, pending)).toBe(true);
    expect(needsModeration(pending, { ...pending, body: "Alt text" })).toBe(true);
    expect(needsModeration(pending, { ...pending, reportCount: 1 })).toBe(false);
    expect(needsModeration(pending, { ...pending, status: "approved" })).toBe(false);
  });
});

describe("writeOutcome", () => {
  it("writes on the version that was checked", async () => {
    const doc = fakeDoc(pending);
    expect(await writeOutcome(doc, pending, 1, ok)).toBe(true);
    expect(doc.data?.status).toBe("approved");
  });
  it("still writes when only a counter changed during the check", async () => {
    const doc = fakeDoc({ ...pending, reportCount: 1 }, 2);
    expect(await writeOutcome(doc, pending, 1, ok)).toBe(true);
    expect(doc.data).toMatchObject({ status: "approved", reportCount: 1 });
  });
  it("does not approve a text that changed during the check", async () => {
    const doc = fakeDoc({ ...pending, body: "Alt text" }, 2);
    expect(await writeOutcome(doc, pending, 1, ok)).toBe(false);
    expect(doc.data?.status).toBe("pending");
  });
  it("does not overwrite a moderator's decision", async () => {
    const doc = fakeDoc({ ...pending, status: "rejected" }, 2);
    expect(await writeOutcome(doc, pending, 1, ok)).toBe(false);
    expect(doc.data?.status).toBe("rejected");
  });
  it("a deleted post is left alone", async () => {
    expect(await writeOutcome(fakeDoc(undefined), pending, 1, ok)).toBe(false);
  });
  it("other errors are not hidden", async () => {
    const doc = { ...fakeDoc(pending), update: async () => { throw new Error("network"); } };
    await expect(writeOutcome(doc, pending, 1, ok)).rejects.toThrow("network");
  });
});

describe("shouldHold", () => {
  it("holds at every third report, only while the post is public", () => {
    expect([1, 2, 3, 4, 5, 6].map((n) => shouldHold(n, "approved"))).toEqual([false, false, true, false, false, true]);
    expect(shouldHold(3, "pending")).toBe(false);
  });
});

describe("nextUsage", () => {
  const day = new Date("2027-01-05T10:00:00Z");
  it("counts within a day and starts again the next day", () => {
    expect(nextUsage(undefined, day)).toEqual({ day: "2027-01-05", checks: 1 });
    expect(nextUsage({ day: "2027-01-05", checks: 4 }, day)).toEqual({ day: "2027-01-05", checks: 5 });
    expect(nextUsage({ day: "2027-01-04", checks: 30 }, day)).toEqual({ day: "2027-01-05", checks: 1 });
  });
});
