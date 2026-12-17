package com.alqaws.platform.spin

enum class SpinPeriod(val key: String, val labelAr: String, val cooldownMillis: Long) {
    DAILY("daily", "يومية", 24L * 60L * 60L * 1000L),
    WEEKLY("weekly", "أسبوعية", 7L * 24L * 60L * 60L * 1000L),
    MONTHLY("monthly", "شهرية", 30L * 24L * 60L * 60L * 1000L),
    YEARLY("yearly", "سنوية", 365L * 24L * 60L * 60L * 1000L)
}

object SpinWheelRules {
    fun canSpinNow(
        isPeriodEnabled: Boolean,
        lastSpinTimestampMillis: Long?,
        currentTimestampMillis: Long,
        period: SpinPeriod
    ): Boolean {
        if (!isPeriodEnabled) return false
        if (lastSpinTimestampMillis == null) return true
        val elapsed = currentTimestampMillis - lastSpinTimestampMillis
        return elapsed >= period.cooldownMillis
    }
}