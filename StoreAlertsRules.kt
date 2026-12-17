package com.alqaws.platform

data class StoreProductInsight(
    val id: String,
    val titleAr: String,
    val stockQuantity: Int,
    val ordersCount: Int,
    val searchCount: Int
)

data class CustomerUpdateAlert(
    val id: String,
    val title: String,
    val body: String
)

object StoreAlertsRules {
    const val LOW_STOCK_LIMIT = 3

    fun lowStockItems(items: List<StoreProductInsight>): List<StoreProductInsight> =
        items.filter { it.stockQuantity < LOW_STOCK_LIMIT }

    fun topOrderedItems(items: List<StoreProductInsight>, limit: Int = 5): List<StoreProductInsight> =
        items.sortedByDescending { it.ordersCount }.take(limit.coerceAtLeast(0))

    fun topSearchedItems(items: List<StoreProductInsight>, limit: Int = 5): List<StoreProductInsight> =
        items.sortedByDescending { it.searchCount }.take(limit.coerceAtLeast(0))

    fun buildUpdateNotice(id: String, title: String, body: String): CustomerUpdateAlert =
        CustomerUpdateAlert(
            id = id,
            title = title.trim().ifEmpty { "تحديث جديد من محلات القوس" },
            body = body.trim().ifEmpty { "تمت إضافة منتجات وتحديثات جديدة." }
        )
}