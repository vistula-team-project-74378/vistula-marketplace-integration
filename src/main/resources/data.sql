INSERT INTO products_74378 (sku, name, category, description, price, stock)
SELECT 'TECH-101', 'Keychron-Style 75% Mechanical Keyboard', 'Peripherals', 'Hot-swappable tactile switches with PBT keycaps and USB-C braided cable.', 319.00, 14
WHERE NOT EXISTS (SELECT 1 FROM products_74378 WHERE sku = 'TECH-101');

INSERT INTO products_74378 (sku, name, category, description, price, stock)
SELECT 'TECH-204', '27-inch QHD IPS Studio Monitor', 'Displays', '2560x1440 matte IPS panel, 100Hz refresh rate, USB-C 65W power delivery.', 1149.00, 6
WHERE NOT EXISTS (SELECT 1 FROM products_74378 WHERE sku = 'TECH-204');

INSERT INTO products_74378 (sku, name, category, description, price, stock)
SELECT 'TECH-309', 'NVMe M.2 Gen4 SSD 2TB', 'Storage', '7000 MB/s sequential read internal drive with copper heat spreader.', 489.00, 22
WHERE NOT EXISTS (SELECT 1 FROM products_74378 WHERE sku = 'TECH-309');

INSERT INTO products_74378 (sku, name, category, description, price, stock)
SELECT 'TECH-412', '100W 4-Port GaN Wall Charger', 'Power', 'Dual USB-C PD 3.0 + dual USB-A compact travel charger for laptops and phones.', 169.00, 31
WHERE NOT EXISTS (SELECT 1 FROM products_74378 WHERE sku = 'TECH-412');
