package com.alqaws.platform

object StoreAlertsRulesTest {
    fun runChecks(): List<String> {
        val sample = listOf(
            StoreProductInsight("1", "لمبة شحن عملية", stockQuantity = 10, ordersCount = 40, searchCount = 90),
            StoreProductInsight("2", "جهاز منزلي عملي", stockQuantity = 2, ordersCount = 55, searchCount = 75),
            StoreProductInsight("3", "أداة صيانة متعددة", stockQuantity = 1, ordersCount = 20, searchCount = 130)
        )

        val lowStock = StoreAlertsRules.lowStockItems(sample)
        val topOrdered = StoreAlertsRules.topOrderedItems(sample, limit = 1)
        val topSearched = StoreAlertsRules.topSearchedItems(sample, limit = 1)
        val updateNotice = StoreAlertsRules.buildUpdateNotice(
            id = "u-1",
            title = "تحديث جديد",
            body = "توفرت منتجات جديدة في محلات القوس"
        )

        return listOf(
            "Low stock (< 3) count is 2: ${lowStock.size == 2}",
            "Top ordered first item id is 2: ${topOrdered.firstOrNull()?.id == "2"}",
            "Top searched first item id is 3: ${topSearched.firstOrNull()?.id == "3"}",
            "Customer update notice title set: ${updateNotice.title == "تحديث جديد"}"
        )
    }
}