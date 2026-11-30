import type { ModerationVerdict } from "./verdict";

export type Status = "approved" | "rejected" | "needs_review";
export type Decision = { status: Status; reason: string };

export function decide(v: ModerationVerdict | null, hasSource: boolean): Decision {
  if (v === null) return { status: "needs_review", reason: "Verificarea automată nu a reușit" };
  if (v.offensive) return { status: "rejected", reason: "Limbaj ofensator" };
  if (v.spam) return { status: "rejected", reason: "Spam sau reclamă" };
  if (v.risky_advice) return { status: "needs_review", reason: "Sfat medical, juridic sau financiar" };
  if (!v.factual_claim) return { status: "approved", reason: "" };
  if (!hasSource || v.source_supports === "fara_sursa") return { status: "needs_review", reason: "Informație fără sursă" };
  if (v.source_supports === "nu") return { status: "rejected", reason: "Sursa nu susține afirmația" };
  if (v.source_supports === "partial") return { status: "needs_review", reason: "Sursa susține afirmația doar parțial" };
  return { status: "approved", reason: "" };
}
