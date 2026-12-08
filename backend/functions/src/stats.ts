export type PostData = { status?: unknown; authorUid?: unknown } | undefined;

export const STATS_FIELD = { thread: "threadsApproved", reply: "repliesApproved" } as const;

const realUid = (v: unknown): v is string => typeof v === "string" && v.length > 0 && v !== "deleted";

/**
 * Which authors need their approved-posts counter recounted after a write.
 * Only a change in "is this post approved?" matters; edits that keep the status do not.
 */
export function authorsToRecount(before: PostData, after: PostData): string[] {
  const was = before?.status === "approved";
  const now = after?.status === "approved";
  if (was === now && before?.authorUid === after?.authorUid) return [];
  if (!was && !now) return [];
  return [...new Set([before?.authorUid, after?.authorUid].filter(realUid))];
}
