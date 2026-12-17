-- مخطط قاعدة البيانات لمتجر محلات القوس لتسويق وترويج المنتجات
-- الموقع: سيئون — حضرموت، شارع الجزائر — مقابل الاستاد الرياضي

CREATE TABLE IF NOT EXISTS products (
  id VARCHAR(64) PRIMARY KEY,
  title_ar VARCHAR(200) NOT NULL,
  description_ar TEXT,
  condition VARCHAR(16) NOT NULL CHECK (condition IN ('new', 'used')),
  price DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
  stock_quantity INTEGER NOT NULL DEFAULT 0,
  orders_count INTEGER NOT NULL DEFAULT 0,
  search_count INTEGER NOT NULL DEFAULT 0,
  is_active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS orders (
  id VARCHAR(64) PRIMARY KEY,
  product_id VARCHAR(64) NOT NULL REFERENCES products(id),
  customer_name VARCHAR(150) NOT NULL,
  customer_phone VARCHAR(40) NOT NULL,
  quantity INTEGER NOT NULL DEFAULT 1 CHECK (quantity > 0),
  total_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
  payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
    CHECK (payment_status IN ('PENDING', 'VERIFIED', 'FAILED', 'REFUNDED')),
  courier_assigned_id VARCHAR(64),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS spin_wheel_logs (
  id SERIAL PRIMARY KEY,
  customer_phone VARCHAR(40) NOT NULL,
  period_key VARCHAR(16) NOT NULL CHECK (period_key IN ('daily', 'weekly', 'monthly', 'yearly')),
  reward_label VARCHAR(200) NOT NULL,
  spun_at BIGINT NOT NULL
);

-- جدول سجل عمليات البحث عن المنتجات
CREATE TABLE IF NOT EXISTS product_search_logs (
  id SERIAL PRIMARY KEY,
  search_query VARCHAR(255) NOT NULL,
  matched_product_id VARCHAR(64) REFERENCES products(id),
  searched_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- جدول سجل إشعارات التحديثات للعملاء
CREATE TABLE IF NOT EXISTS customer_updates (
  id SERIAL PRIMARY KEY,
  title VARCHAR(200) NOT NULL,
  message TEXT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);