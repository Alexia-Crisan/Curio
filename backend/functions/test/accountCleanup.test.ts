import { describe, it, expect } from "vitest";
import { planCleanup, ANONYMOUS } from "../src/accountCleanup";

describe("accountCleanup", () => {
  it("deletes user profile and non-approved posts, anonymizes approved posts", () => {
    const posts = [
      { path: "threads/t1", status: "approved" },
      { path: "threads/t2", status: "pending" },
      { path: "threads/t1/replies/r1", status: "approved" },
      { path: "threads/t1/replies/r2", status: "rejected" },
      { path: "threads/t3", status: "needs_review" },
    ];
    const plan = planCleanup("u123", posts);
    expect(plan.deletePaths).toEqual([
      "users/u123",
      "moderationUsage/u123",
      "threads/t2",
      "threads/t1/replies/r2",
      "threads/t3",
    ]);
    expect(plan.anonymizePaths).toEqual([
      "threads/t1",
      "threads/t1/replies/r1",
    ]);
  });

  it("deletes user profile when user has no posts", () => {
    const plan = planCleanup("u456", []);
    expect(plan.deletePaths).toEqual(["users/u456", "moderationUsage/u456"]);
    expect(plan.anonymizePaths).toEqual([]);
  });

  it("anonymize payload uses deleted values", () => {
    expect(ANONYMOUS).toEqual({
      authorUid: "deleted",
      authorName: "Utilizator șters",
    });
  });
});
