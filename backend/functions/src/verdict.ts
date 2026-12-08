import { z } from "zod";

export const VerdictSchema = z.object({
  offensive: z.boolean(),
  spam: z.boolean(),
  risky_advice: z.boolean(),
  on_topic: z.enum(["da", "partial", "nu"]),
  factual_claim: z.boolean(),
  source_supports: z.enum(["da", "partial", "nu", "fara_sursa"]),
  reason: z.string().transform((s) => s.slice(0, 200)),
});

export type ModerationVerdict = z.infer<typeof VerdictSchema>;
