package com.alqaws.platform.sync

enum class PaymentStatus {
    PENDING,
    VERIFIED,
    FAILED,
    REFUNDED
}

object AlQawsRules {
    const val STORE_NAME = "محلات القوس لتسويق وترويج المنتجات"
    const val STORE_ADDRESS = "سيئون — حضرموت، شارع الجزائر — مقابل الاستاد الرياضي"

    // لا تُظهر بيانات المندوب إلا بعد تأكيد الدفع فعلياً وإسناد المندوب
    fun canRevealCourierDetails(paymentStatus: PaymentStatus, courierAssignedId: String?): Boolean {
        return paymentStatus == PaymentStatus.VERIFIED && !courierAssignedId.isNullOrBlank()
    }

    // تحديد ما إذا كان يجب حفظ العملية محلياً للمزامنة عند ضعف أو انقطاع الشبكة
    fun shouldQueueOfflineAction(isNetworkConnected: Boolean): Boolean {
        return !isNetworkConnected
    }
}