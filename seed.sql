-- البيانات التأسيسية لمتجر محلات القوس (سيئون - حضرموت)
INSERT INTO stores (id, name, address_text, is_primary_encyclopedia, whatsapp_url, facebook_url, telegram_url, instagram_url)
VALUES (
  '11111111-1111-1111-1111-111111111111',
  'محلات القوس لتسويق وترويج المنتجات',
  'سيئون — حضرموت، شارع الجزائر — مقابل الاستاد الرياضي',
  TRUE,
  'https://wa.me/967000000000',
  'https://facebook.com/algoos77',
  'https://t.me/alggoos2',
  'https://instagram.com/mahallat_alqaws'
)
ON CONFLICT (id) DO NOTHING;

-- دوريات عجلة الحظ الأربع
INSERT INTO spin_cycles (period_key, label_ar, is_enabled)
VALUES
  ('daily', 'يومية', TRUE),
  ('weekly', 'أسبوعية', TRUE),
  ('monthly', 'شهرية', TRUE),
  ('yearly', 'سنوية', TRUE)
ON CONFLICT (period_key) DO NOTHING;