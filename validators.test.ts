import {
  isValidProductCondition,
  isValidSpinPeriod,
  normalizePaymentStatus
} from "./validators";

export function runValidatorChecks(): string[] {
  const checks: string[] = [];

  checks.push(`Valid new condition: ${isValidProductCondition("new")}`);
  checks.push(`Valid used condition: ${isValidProductCondition("used")}`);
  checks.push(`Invalid condition rejected: ${!isValidProductCondition("damaged_fake")}`);

  checks.push(`Valid spin period monthly: ${isValidSpinPeriod("monthly")}`);
  checks.push(`Invalid spin period rejected: ${!isValidSpinPeriod("hourly")}`);

  checks.push(
    `Unknown payment status defaults to PENDING: ${
      normalizePaymentStatus("UNKNOWN_STATUS") === "PENDING"
    }`
  );
  checks.push(
    `Verified payment status normalized: ${
      normalizePaymentStatus("verified") === "VERIFIED"
    }`
  );

  return checks;
}