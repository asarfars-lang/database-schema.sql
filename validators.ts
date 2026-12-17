import { SpinPeriodKey } from "./routes";

export type ProductConditionCode = "new" | "used";
export type ValidPaymentStatus = "PENDING" | "VERIFIED" | "FAILED" | "REFUNDED";

const VALID_PERIODS: SpinPeriodKey[] = ["daily", "weekly", "monthly", "yearly"];
const VALID_CONDITIONS: ProductConditionCode[] = ["new", "used"];
const VALID_PAYMENT_STATUSES: ValidPaymentStatus[] = [
  "PENDING",
  "VERIFIED",
  "FAILED",
  "REFUNDED"
];

export function isValidSpinPeriod(value: unknown): value is SpinPeriodKey {
  return typeof value === "string" && VALID_PERIODS.includes(value.toLowerCase() as SpinPeriodKey);
}

export function isValidProductCondition(value: unknown): value is ProductConditionCode {
  return (
    typeof value === "string" &&
    VALID_CONDITIONS.includes(value.toLowerCase() as ProductConditionCode)
  );
}

export function normalizePaymentStatus(value: unknown): ValidPaymentStatus {
  const upper = String(value || "PENDING").toUpperCase() as ValidPaymentStatus;
  return VALID_PAYMENT_STATUSES.includes(upper) ? upper : "PENDING";
}