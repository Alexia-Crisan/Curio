import type { Outcome } from "./moderate";

const FAILED_PRECONDITION = 9;
const NOT_FOUND = 5;
const MAX_TRIES = 5;

export type PostData = Record<string, unknown> | undefined;

/** The parts of a post that the check has read. Counters are left out on purpose. */
export function sameContent(a: PostData, b: PostData): boolean {
  return a?.title === b?.title && a?.body === b?.body && a?.sourceUrl === b?.sourceUrl;
}

export function needsModeration(before: PostData, after: PostData): boolean {
  if (!after || after.status !== "pending") return false;
  if (!before) return true;
  return before.status !== "pending" || !sameContent(before, after);
}

export type PostDoc<T> = {
  update(outcome: Outcome, readAt: T): Promise<unknown>;
  read(): Promise<{ data: PostData; readAt: T | undefined }>;
};

/**
 * Writes the result only on the text that was checked.
 * A counter can change while the check runs (a report, an approved reply). That write does not start a new check,
 * so the result is written again; otherwise the post would stay "pending" for ever.
 * Returns false when the text changed or the post is gone: a new check handles the new text.
 */
export async function writeOutcome<T>(doc: PostDoc<T>, checked: PostData, readAt: T, outcome: Outcome): Promise<boolean> {
  let version = readAt;
  for (let i = 0; i < MAX_TRIES; i++) {
    try {
      await doc.update(outcome, version);
      return true;
    } catch (e: unknown) {
      const code = (e as { code?: number }).code;
      if (code === NOT_FOUND) return false;
      if (code !== FAILED_PRECONDITION) throw e;
    }
    const now = await doc.read();
    if (!now.data || now.readAt === undefined) return false;
    if (now.data.status !== "pending" || !sameContent(checked, now.data)) return false;
    version = now.readAt;
  }
  throw new Error("the post kept changing while the result was written");
}
