package com.alqaws.platform

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// مكون شاشة العميل المباشر لاستقبال وعرض إشعارات التحديثات الجديدة
@Composable
fun CustomerUpdateFeedSection(
    latestUpdate: CustomerUpdateAlert?,
    modifier: Modifier = Modifier
) {
    CustomerUpdatesBanner(
        latestUpdate = latestUpdate,
        modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

// يظهر في شاشة العميل فقط لعرض إشعار التحديث الجديد
@Composable
fun CustomerUpdatesBanner(
    latestUpdate: CustomerUpdateAlert?,
    modifier: Modifier = Modifier
) {
    if (latestUpdate == null) return

    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "تحديث جديد: ${latestUpdate.title}",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = latestUpdate.body,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

// نقطة دخول آمنة تتحقق من صلاحية الإدارة قبل عرض لوحة الرصد الإدارية
@Composable
fun ProtectedAdminInsightsScreen(
    isAdmin: Boolean,
    items: List<StoreProductInsight>,
    modifier: Modifier = Modifier
) {
    if (!isAdmin) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "هذا القسم مخصص للإدارة فقط",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "يرجى الدخول بحساب الإدارة لعرض نقص الأصناف والأكثر طلباً وبحثاً.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        return
    }

    AdminInsightsDashboardScreen(
        items = items,
        modifier = modifier
    )
}

// يظهر في صفحة الإدارة فقط لعرض نقص الأصناف (< 3) والأكثر طلباً والأكثر بحثاً
@Composable
fun AdminInsightsDashboardScreen(
    items: List<StoreProductInsight>,
    modifier: Modifier = Modifier
) {
    val lowStock = StoreAlertsRules.lowStockItems(items)
    val topOrdered = StoreAlertsRules.topOrderedItems(items, limit = 3)
    val topSearched = StoreAlertsRules.topSearchedItems(items, limit = 3)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AdminSectionCard(
                heading = "تنبيه نقص الأصناف — أقل من 3 (${lowStock.size})",
                lines = if (lowStock.isEmpty()) {
                    listOf("لا توجد أصناف تقل كميتها عن 3 حالياً")
                } else {
                    lowStock.map { "${it.titleAr} — المتبقي: ${it.stockQuantity}" }
                }
            )
        }

        item {
            AdminSectionCard(
                heading = "الأصناف الأكثر طلباً (إدارة)",
                lines = topOrdered.mapIndexed { index, item ->
                    "${index + 1}. ${item.titleAr} (${item.ordersCount} طلب)"
                }
            )
        }

        item {
            AdminSectionCard(
                heading = "الأصناف الأكثر بحثاً عنها (إدارة)",
                lines = topSearched.mapIndexed { index, item ->
                    "${index + 1}. ${item.titleAr} (${item.searchCount} بحث)"
                }
            )
        }
    }
}

@Composable
private fun AdminSectionCard(
    heading: String,
    lines: List<String>
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = heading, style = MaterialTheme.typography.titleMedium)
            lines.forEach { line ->
                Text(text = line, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}