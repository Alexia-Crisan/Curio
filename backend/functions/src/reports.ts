export const REPORTS_TO_HOLD = 3;

/** Every third report holds the post again, so one more report after a moderator's approval is not enough. */
export function shouldHold(reportCount: number, status: unknown): boolean {
  return status === "approved" && reportCount > 0 && reportCount % REPORTS_TO_HOLD === 0;
}
