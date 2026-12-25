-- Generates the full benchmark dataset directly in PostgreSQL.
-- 2000 categories and 100000 items (50 per category on average).
TRUNCATE item, category RESTART IDENTITY CASCADE;

INSERT INTO category (code, name)
SELECT 'CAT-' || lpad(g::text, 5, '0'),
       'Category ' || g
FROM generate_series(1, 2000) AS g;

INSERT INTO item (sku, name, price, stock, description, category_id)
SELECT 'SKU-' || lpad(g::text, 7, '0'),
       'Item ' || g,
       round((random() * 990 + 10)::numeric, 2),
       (random() * 500)::int,
       repeat('Lorem ipsum dolor sit amet. ', 60),
       ((g - 1) % 2000) + 1
FROM generate_series(1, 100000) AS g;

ANALYZE category;
ANALYZE item;

SELECT 'categories' AS table_name, count(*) FROM category
UNION ALL
SELECT 'items', count(*) FROM item;