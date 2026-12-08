import type { ModerationVerdict } from "./verdict";

export type Status = "approved" | "rejected" | "needs_review";
/**
 * `code` is stable and meant for the app (B9 turns it into a translated text); `reason` stays a short Romanian text.
 * Codes: auto_failed, offensive, spam, off_topic, partly_off_topic, risky_advice, no_source, source_unreadable,
 * source_contradicts, source_partial, invalid, unknown_theme, rate_limit, personal_data, reported, ok.
 */
export type Decision = { status: Status; reason: string; code: string };
export type DecideContext = { themeName: string; kind: "thread" | "reply"; hasSource: boolean };

const d = (status: Status, reason: string, code: string): Decision => ({ status, reason, code });

export function decide(v: ModerationVerdict | null, ctx: DecideContext): Decision {
  if (v === null) return d("needs_review", "Verificarea automată nu a reușit", "auto_failed");
  if (v.offensive) return d("rejected", "Limbaj ofensator", "offensive");
  if (v.spam) return d("rejected", "Spam sau reclamă", "spam");
  if (v.on_topic === "nu") {
    const reason = ctx.kind === "reply"
      ? `Nu ține de discuție sau de tema ${ctx.themeName}`
      : `Nu ține de tema ${ctx.themeName}`;
    return d("rejected", reason, "off_topic");
  }
  if (v.risky_advice) return d("needs_review", "Sfat medical, juridic sau financiar", "risky_advice");
  if (v.on_topic === "partial") return d("needs_review", `Ține doar în parte de tema ${ctx.themeName}`, "partly_off_topic");
  if (!v.factual_claim) return d("approved", "", "ok");
  if (!ctx.hasSource || v.source_supports === "fara_sursa") return d("needs_review", "Informație fără sursă", "no_source");
  if (v.source_supports === "nu") return d("rejected", "Sursa nu susține afirmația", "source_contradicts");
  if (v.source_supports === "partial") return d("needs_review", "Sursa susține afirmația doar parțial", "source_partial");
  return d("approved", "", "ok");
}
