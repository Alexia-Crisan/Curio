import { basicChecks, personalDataCheck, rateCheck, type Post } from "./checks";
import { decide, type Decision } from "./decide";
import type { ClassifyInput } from "./llm";
import { themeInfo } from "./themes";
import { MAX_CHECKS_PER_DAY } from "./usage";
import type { ModerationVerdict } from "./verdict";

export type Deps = {
  countRecent(uid: string): Promise<number>;
  /** Counts this check and returns how many the author has used today. */
  countCheck(uid: string): Promise<number>;
  fetchSourceText(url: string): Promise<string>;
  classify(input: ClassifyInput): Promise<ModerationVerdict | null>;
};

export type Outcome = Decision & { sourceSupports: string | null };

const stop = (status: Decision["status"], reason: string, code: string): Outcome => ({ status, reason, code, sourceSupports: null });

export async function moderatePost(p: Post, deps: Deps): Promise<Outcome> {
  const basic = basicChecks(p);
  if (!basic.ok) return stop("rejected", basic.reason, basic.code);

  const theme = themeInfo(p.themeId);
  if (!theme) return stop("rejected", "Tema nu există", "unknown_theme");

  const rate = rateCheck(await deps.countRecent(p.authorUid));
  if (!rate.ok) return stop("rejected", rate.reason, rate.code);

  // Checked before the LLM on purpose: personal data is never sent to the external model.
  const personal = personalDataCheck(p);
  if (!personal.ok) return stop("needs_review", personal.reason, personal.code);

  // Edits are not new posts, so the limit above does not stop them. This one limits what the model can cost.
  if (await deps.countCheck(p.authorUid) > MAX_CHECKS_PER_DAY) {
    return stop("needs_review", "Prea multe verificări automate azi", "rate_limit");
  }

  let pageText = "";
  if (p.sourceUrl) {
    try { pageText = await deps.fetchSourceText(p.sourceUrl); } catch { pageText = ""; }
  }

  const verdict = await deps.classify({
    theme, kind: p.kind, title: p.title, body: p.body, pageText,
    thread: p.kind === "reply" ? p.thread : undefined,
  });
  let decision = decide(verdict, { themeName: theme.name, kind: p.kind, hasSource: pageText.length > 0 });
  if (decision.code === "no_source" && p.sourceUrl) {
    decision = { status: "needs_review", reason: "Sursa nu a putut fi citită", code: "source_unreadable" };
  }
  return { ...decision, sourceSupports: verdict?.source_supports ?? null };
}
