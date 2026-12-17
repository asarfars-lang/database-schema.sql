package com.alqaws.platform.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alqaws.platform.spin.SpinPeriod
import com.alqaws.platform.spin.SpinWheelRules

@Composable
fun SpinWheelCard(
    period: SpinPeriod,
    isPeriodEnabled: Boolean,
    lastSpinTimestampMillis: Long?,
    currentTimestampMillis: Long,
    onSpinClick: (SpinPeriod) -> Unit,
    modifier: Modifier = Modifier
) {
    val allowed = SpinWheelRules.canSpinNow(
        isPeriodEnabled = isPeriodEnabled,
        lastSpinTimestampMillis = lastSpinTimestampMillis,
        currentTimestampMillis = currentTimestampMillis,
        period = period
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = "عجلة الحظ — دورية ${period.labelAr}", style = MaterialTheme.typography.titleMedium)
            Text(
                text = if (allowed) {
                    "السحب متاح الآن لدورية (${period.key})"
                } else {
                    "السحب غير متاح حالياً؛ يرجى انتظار انتهاء مدة الدورية (${period.key})"
                },
                style = MaterialTheme.typography.bodyMedium
            )
            Button(
                onClick = { onSpinClick(period) },
                enabled = allowed
            ) {
                Text(text = if (allowed) "تدوير العجلة" else "مقفل حتى انتهاء المدة")
            }
        }
    }
}