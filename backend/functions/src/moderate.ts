import { basicChecks, rateCheck, type Post } from "./checks";
import { decide, type Decision } from "./decide";
import type { ClassifyInput } from "./llm";
import type { ModerationVerdict } from "./verdict";

export type Deps = {
  countRecent(uid: string): Promise<number>;
  fetchSourceText(url: string): Promise<string>;
  classify(input: ClassifyInput): Promise<ModerationVerdict | null>;
};

export type Outcome = Decision & { sourceSupports: string | null };

export async function moderatePost(p: Post, deps: Deps): Promise<Outcome> {
  const basic = basicChecks(p);
  if (!basic.ok) return { status: "rejected", reason: basic.reason, sourceSupports: null };

  const rate = rateCheck(await deps.countRecent(p.authorUid));
  if (!rate.ok) return { status: "rejected", reason: rate.reason, sourceSupports: null };

  let pageText = "";
  if (p.sourceUrl) {
    try { pageText = await deps.fetchSourceText(p.sourceUrl); } catch { pageText = ""; }
  }

  const verdict = await deps.classify({ themeId: p.themeId, title: p.title, body: p.body, pageText });
  const d = decide(verdict, pageText.length > 0);
  const reason = d.reason === "Informație fără sursă" && p.sourceUrl ? "Sursa nu a putut fi citită" : d.reason;
  return { status: d.status, reason, sourceSupports: verdict?.source_supports ?? null };
}
