package com.alqaws.platform.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

enum class ProductCondition(val code: String, val labelAr: String) {
    NEW("new", "جديد"),
    USED("used", "مستعمل")
}

data class StoreProduct(
    val id: String,
    val titleAr: String,
    val condition: ProductCondition,
    val price: Double,
    val stockQuantity: Int,
    val imageUrl: String
)

@Composable
fun ProductCardItem(
    product: StoreProduct,
    onAddToCart: (StoreProduct) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = product.titleAr, style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "الحالة: ${product.condition.labelAr}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "المتوفر: ${product.stockQuantity}", style = MaterialTheme.typography.bodyMedium)
            }
            Text(text = "السعر: ${product.price}", style = MaterialTheme.typography.titleSmall)
            Button(
                onClick = { onAddToCart(product) },
                enabled = product.stockQuantity > 0
            ) {
                Text(text = if (product.stockQuantity > 0) "إضافة إلى السلة" else "نفدت الكمية")
            }
        }
    }
}