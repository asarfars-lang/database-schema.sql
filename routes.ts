import { Router, Request, Response } from "express";
import { canRevealCourierDetails } from "./server";
import {
  isValidProductCondition,
  isValidSpinPeriod,
  normalizePaymentStatus
} from "./validators";
import {
  buildCustomerUpdateNotification,
  getLowStockItems,
  getTopOrderedItems,
  getTopSearchedItems,
  InventoryItemAlert
} from "./alerts";
import {
  getLiveStoreInsights,
  saveAndGetCustomerUpdate,
  SqlQueryExecutor
} from "./dbInsights";

const router = Router();

export type SpinPeriodKey = "daily" | "weekly" | "monthly" | "yearly";

const PERIOD_COOLDOWN_MS: Record<SpinPeriodKey, number> = {
  daily: 24 * 60 * 60 * 1000,
  weekly: 7 * 24 * 60 * 60 * 1000,
  monthly: 30 * 24 * 60 * 60 * 1000,
  yearly: 365 * 24 * 60 * 60 * 1000
};

const INVENTORY_INSIGHTS_SAMPLE: InventoryItemAlert[] = [
  {
    id: "p-1",
    titleAr: "لمبة شحن عملية",
    stockQuantity: 12,
    ordersCount: 45,
    searchCount: 120
  },
  {
    id: "p-2",
    titleAr: "جهاز منزلي عملي",
    stockQuantity: 2,
    ordersCount: 31,
    searchCount: 95
  },
  {
    id: "p-3",
    titleAr: "أداة صيانة متعددة",
    stockQuantity: 1,
    ordersCount: 19,
    searchCount: 140
  }
];

function getAttachedDb(req: Request): SqlQueryExecutor | null {
  const candidate = (req as Request & { db?: unknown }).db;
  if (
    candidate &&
    typeof (candidate as SqlQueryExecutor).query === "function"
  ) {
    return candidate as SqlQueryExecutor;
  }
  return null;
}

export function isSpinEligible(
  period: SpinPeriodKey,
  lastSpinMs: number | null,
  nowMs: number
): boolean {
  if (lastSpinMs === null) return true;
  return nowMs - lastSpinMs >= PERIOD_COOLDOWN_MS[period];
}

// عرض قائمة المنتجات مع تصفية اختيارية حسب الحالة (new أو used)
router.get("/products", (req: Request, res: Response) => {
  const conditionParam = req.query.condition;
  const sampleProducts = [
    { id: "p-1", titleAr: "لمبة شحن عملية", condition: "new", price: 1500, stockQuantity: 12 },
    { id: "p-2", titleAr: "جهاز منزلي عملي", condition: "used", price: 8500, stockQuantity: 2 }
  ];

  const items = isValidProductCondition(conditionParam)
    ? sampleProducts.filter((item) => item.condition === conditionParam.toLowerCase())
    : sampleProducts;

  res.status(200).json({ count: items.length, items });
});

// فحص أهلية السحب في عجلة الحظ
router.post("/spin/check", (req: Request, res: Response) => {
  const rawPeriod = req.body?.period;
  const period: SpinPeriodKey = isValidSpinPeriod(rawPeriod)
    ? (rawPeriod.toLowerCase() as SpinPeriodKey)
    : "daily";
  const lastSpinMs =
    typeof req.body?.lastSpinMs === "number" ? req.body.lastSpinMs : null;
  const nowMs = typeof req.body?.nowMs === "number" ? req.body.nowMs : Date.now();

  const eligible = isSpinEligible(period, lastSpinMs, nowMs);
  res.status(200).json({ period, eligible });
});

// تسجيل طلب جديد مع حجب بيانات المندوب قبل اعتماد الدفع
router.post("/orders", (req: Request, res: Response) => {
  const paymentStatus = normalizePaymentStatus(req.body?.paymentStatus);
  const courierAssignedId = req.body?.courierAssignedId
    ? String(req.body.courierAssignedId)
    : null;
  const courierVisible = canRevealCourierDetails(paymentStatus, courierAssignedId);

  res.status(201).json({
    orderId: `ORD-${Date.now()}`,
    paymentStatus,
    courierLocked: !courierVisible,
    courier: courierVisible ? { id: courierAssignedId } : null
  });
});

// تنبيهات الأصناف التي تقل عن 3 والأكثر طلباً والأكثر بحثاً عنها
router.get("/alerts/insights", async (req: Request, res: Response) => {
  const db = getAttachedDb(req);
  if (db) {
    const liveData = await getLiveStoreInsights(db, 3);
    res.status(200).json({
      source: "database",
      lowStockCount: liveData.lowStockItems.length,
      ...liveData
    });
    return;
  }

  const lowStockItems = getLowStockItems(INVENTORY_INSIGHTS_SAMPLE);
  const topOrderedItems = getTopOrderedItems(INVENTORY_INSIGHTS_SAMPLE, 3);
  const topSearchedItems = getTopSearchedItems(INVENTORY_INSIGHTS_SAMPLE, 3);

  res.status(200).json({
    source: "fallback",
    threshold: 3,
    lowStockCount: lowStockItems.length,
    lowStockItems,
    topOrderedItems,
    topSearchedItems
  });
});

// إرسال وحفظ إشعار تحديث جديد للعملاء
router.post("/notifications/updates", async (req: Request, res: Response) => {
  const title = String(req.body?.title || "تحديث جديد في محلات القوس").trim();
  const message = String(
    req.body?.message || "تم إضافة منتجات وتحديثات جديدة في المتجر."
  ).trim();

  const db = getAttachedDb(req);
  if (db) {
    const savedNotification = await saveAndGetCustomerUpdate(db, title, message);
    res.status(201).json({
      source: "database",
      delivered: true,
      notification: savedNotification
    });
    return;
  }

  const notification = buildCustomerUpdateNotification(
    `UPD-${Date.now()}`,
    title,
    message
  );

  res.status(201).json({
    source: "fallback",
    delivered: true,
    notification
  });
});

export default router;