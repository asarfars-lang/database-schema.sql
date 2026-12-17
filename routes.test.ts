import { isSpinEligible } from "./routes";
import { canRevealCourierDetails } from "./server";

export function runBackendChecks(): string[] {
  const checks: string[] = [];

  const courierHiddenWhenPending = !canRevealCourierDetails("PENDING", "COURIER-7");
  checks.push(`Courier hidden when pending: ${courierHiddenWhenPending}`);

  const courierShownWhenVerified = canRevealCourierDetails("VERIFIED", "COURIER-7");
  checks.push(`Courier shown when verified: ${courierShownWhenVerified}`);

  const baseTime = 1_700_000_000_000;
  const spinBlockedTooEarly = !isSpinEligible("daily", baseTime, baseTime + 2 * 60 * 60 * 1000);
  checks.push(`Daily spin blocked before 24h: ${spinBlockedTooEarly}`);

  const spinAllowedAfterPeriod = isSpinEligible("daily", baseTime, baseTime + 25 * 60 * 60 * 1000);
  checks.push(`Daily spin allowed after 24h: ${spinAllowedAfterPeriod}`);

  return checks;
}