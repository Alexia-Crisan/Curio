export const MAX_CHECKS_PER_DAY = 30;

export type Usage = { day: string; checks: number };

/** The counter after one more check. It starts again every day (UTC). */
export function nextUsage(before: Partial<Usage> | undefined, now: Date): Usage {
  const day = now.toISOString().slice(0, 10);
  const used = before?.day === day && typeof before.checks === "number" ? before.checks : 0;
  return { day, checks: used + 1 };
}
