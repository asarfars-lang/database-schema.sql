import {
  buildCustomerUpdateNotification,
  CustomerUpdateNotification,
  getLowStockItems,
  getTopOrderedItems,
  getTopSearchedItems,
  InventoryItemAlert
} from "./alerts";

export interface SqlQueryExecutor {
  query<TRow = Record<string, unknown>>(
    sql: string,
    params?: unknown[]
  ): Promise<{ rows: TRow[] }>;
}

interface ProductMetricRow {
  id: string;
  title_ar: string;
  stock_quantity: number;
  orders_count: number;
  search_count: number;
}

interface CustomerUpdateRow {
  id: number;
  title: string;
  message: string;
  created_at: string | Date;
}

export async function fetchStoreProductMetrics(
  db: SqlQueryExecutor
): Promise<InventoryItemAlert[]> {
  const result = await db.query<ProductMetricRow>(
    `SELECT id, title_ar, stock_quantity, orders_count, search_count
     FROM products
     WHERE is_active = TRUE`
  );

  return result.rows.map((row) => ({
    id: String(row.id),
    titleAr: String(row.title_ar),
    stockQuantity: Number(row.stock_quantity ?? 0),
    ordersCount: Number(row.orders_count ?? 0),
    searchCount: Number(row.search_count ?? 0)
  }));
}

export async function getLiveStoreInsights(db: SqlQueryExecutor, limit = 3) {
  const items = await fetchStoreProductMetrics(db);
  return {
    threshold: 3,
    lowStockItems: getLowStockItems(items),
    topOrderedItems: getTopOrderedItems(items, limit),
    topSearchedItems: getTopSearchedItems(items, limit)
  };
}

export async function saveAndGetCustomerUpdate(
  db: SqlQueryExecutor,
  title: string,
  message: string
): Promise<CustomerUpdateNotification> {
  const cleanTitle = title.trim() || "تحديث جديد من محلات القوس";
  const cleanMessage =
    message.trim() || "تم إضافة منتجات وتحديثات جديدة في المتجر.";

  const inserted = await db.query<CustomerUpdateRow>(
    `INSERT INTO customer_updates (title, message)
     VALUES ($1, $2)
     RETURNING id, title, message, created_at`,
    [cleanTitle, cleanMessage]
  );

  const row = inserted.rows[0];
  if (!row) {
    return buildCustomerUpdateNotification(
      `UPD-${Date.now()}`,
      cleanTitle,
      cleanMessage
    );
  }

  const createdMs = new Date(row.created_at).getTime();
  return buildCustomerUpdateNotification(
    `UPD-${row.id}`,
    String(row.title),
    String(row.message),
    Number.isFinite(createdMs) ? createdMs : Date.now()
  );
}