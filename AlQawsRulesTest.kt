package com.alqaws.platform.tests

import com.alqaws.platform.spin.SpinPeriod
import com.alqaws.platform.spin.SpinWheelRules
import com.alqaws.platform.sync.AlQawsRules
import com.alqaws.platform.sync.PaymentStatus

class AlQawsRulesTest {
    fun runAllChecks(): List<String> {
        val results = mutableListOf<String>()

        val hiddenBeforePayment = !AlQawsRules.canRevealCourierDetails(PaymentStatus.PENDING, "COURIER-1")
        results.add("Courier hidden before payment: $hiddenBeforePayment")

        val shownAfterVerified = AlQawsRules.canRevealCourierDetails(PaymentStatus.VERIFIED, "COURIER-1")
        results.add("Courier shown after verified payment: $shownAfterVerified")

        val blockedEarlySpin = !SpinWheelRules.canSpinNow(
            isPeriodEnabled = true,
            lastSpinTimestampMillis = 1_000_000L,
            currentTimestampMillis = 1_000_000L + 3_600_000L,
            period = SpinPeriod.DAILY
        )
        results.add("Early daily spin blocked: $blockedEarlySpin")

        val offlineQueued = AlQawsRules.shouldQueueOfflineAction(isNetworkConnected = false)
        results.add("Offline action queued when disconnected: $offlineQueued")

        return results
    }
}