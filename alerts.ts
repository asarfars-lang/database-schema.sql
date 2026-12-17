export interface InventoryItemAlert {
  id: string;
  titleAr: string;
  stockQuantity: number;
  ordersCount: number;
  searchCount: number;
}

export interface CustomerUpdateNotification {
  id: string;
  title: string;
  message: string;
  createdAtMs: number;
}

export const LOW_STOCK_THRESHOLD = 3;

// 1. الأصناف التي تقل كميتها عن 3
export function getLowStockItems(items: InventoryItemAlert[]): InventoryItemAlert[] {
  return items.filter((item) => item.stockQuantity < LOW_STOCK_THRESHOLD);
}

// 2. الأصناف الأكثر طلباً (من الأعلى إلى الأقل)
export function getTopOrderedItems(items: InventoryItemAlert[], limit = 5): InventoryItemAlert[] {
  return [...items]
    .sort((a, b) => b.ordersCount - a.ordersCount)
    .slice(0, Math.max(0, limit));
}

// 3. الأصناف الأكثر بحثاً عنها (من الأعلى إلى الأقل)
export function getTopSearchedItems(items: InventoryItemAlert[], limit = 5): InventoryItemAlert[] {
  return [...items]
    .sort((a, b) => b.searchCount - a.searchCount)
    .slice(0, Math.max(0, limit));
}

// 4. إنشاء إشعار تحديث جديد للعملاء
export function buildCustomerUpdateNotification(
  id: string,
  title: string,
  message: string,
  createdAtMs: number = Date.now()
): CustomerUpdateNotification {
  return {
    id,
    title,
    message,
    createdAtMs
  };
}