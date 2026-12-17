package com.alqaws.platform.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alqaws.platform.sync.AlQawsRules
import com.alqaws.platform.sync.PaymentStatus

data class OrderSummaryUi(
    val orderNumber: String,
    val totalAmount: Double,
    val paymentStatus: PaymentStatus,
    val courierAssignedId: String?
)

@Composable
fun OrderCheckoutCard(
    order: OrderSummaryUi,
    modifier: Modifier = Modifier
) {
    val showCourier = AlQawsRules.canRevealCourierDetails(
        paymentStatus = order.paymentStatus,
        courierAssignedId = order.courierAssignedId
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = "رقم الطلب: ${order.orderNumber}", style = MaterialTheme.typography.titleMedium)
            Text(text = "الإجمالي: ${order.totalAmount}", style = MaterialTheme.typography.bodyLarge)
            Text(text = "حالة الدفع: ${order.paymentStatus.name}", style = MaterialTheme.typography.bodyMedium)
            if (showCourier) {
                Text(
                    text = "المندوب المسند: ${order.courierAssignedId}",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                Text(
                    text = "بيانات المندوب محجوبة لحين تأكيد الدفع فعلياً وإسناد الطلب",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}