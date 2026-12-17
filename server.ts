import express, { Request, Response } from "express";
import apiRouter from "./routes";

const app = express();
app.use(express.json());

const PORT = Number(process.env.PORT || 3000);

// فحص صحة وسلامة الخادم
app.get("/health", (_req: Request, res: Response) => {
  res.status(200).json({
    status: "ok",
    store: "محلات القوس لتسويق وترويج المنتجات",
    location: "سيئون — حضرموت، شارع الجزائر — مقابل الاستاد الرياضي"
  });
});

// ربط مسارات المنتجات وعجلة الحظ والطلبات
app.use("/api/v1", apiRouter);

// التحقق من إظهار أو حجب بيانات المندوب قبل تأكيد الدفع فعلياً
export function canRevealCourierDetails(paymentStatus: string, courierAssignedId: string | null): boolean {
  return paymentStatus === "VERIFIED" && Boolean(courierAssignedId);
}

app.get("/api/v1/orders/:orderId/courier-visibility", (req: Request, res: Response) => {
  const paymentStatus = String(req.query.paymentStatus || "PENDING").toUpperCase();
  const courierAssignedId = req.query.courierId ? String(req.query.courierId) : null;
  const visible = canRevealCourierDetails(paymentStatus, courierAssignedId);

  res.status(200).json({
    orderId: req.params.orderId,
    paymentStatus,
    courierLocked: !visible,
    courier: visible
      ? {
          id: courierAssignedId,
          status: "REVEALED_AFTER_VERIFIED_PAYMENT"
        }
      : null
  });
});

if (require.main === module) {
  app.listen(PORT, () => {
    console.log(`Al-Qaws backend running on port ${PORT}`);
  });
}

export default app;