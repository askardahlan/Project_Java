-- Remove dependent operational/demo rows before their parent records.
DELETE FROM package_components;
DELETE FROM stock_movements;
DELETE FROM alert_notifications;
DELETE FROM stock_opnames;
DELETE FROM item_batches;
DELETE FROM menu_packages;
DELETE FROM items;
DELETE FROM suppliers;

INSERT INTO units (code, name)
VALUES ('Porsi', 'Porsi')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO items (id, sku, name, category, base_unit, conversion_unit, conversion_factor,
                   current_stock, min_stock, is_perishable, active) VALUES
 (1, 'RM-KUAH-UNGKEP', 'Kuah Ungkep', 'RAW_MATERIAL', 'Liter', 'Batch', 100.000, 0.000, 0.000, TRUE, TRUE),
 (2, 'RM-AYAM', 'Ayam', 'RAW_MATERIAL', 'Pcs', 'Batch', 1.000, 0.000, 0.000, TRUE, TRUE),
 (3, 'RM-KEPALA-AYAM', 'Kepala Ayam', 'RAW_MATERIAL', 'Pcs', 'Batch', 1.000, 0.000, 0.000, TRUE, TRUE),
 (4, 'RM-JUKUT', 'Jukut', 'RAW_MATERIAL', 'Porsi', 'Batch', 50.000, 0.000, 0.000, TRUE, TRUE),
 (5, 'RM-SAMBEL-MERAH-GOANG', 'Sambel Merah Goang', 'RAW_MATERIAL', 'Porsi', 'Batch', 30.000, 0.000, 0.000, TRUE, TRUE),
 (6, 'RM-SAMBEL-IJO-TERASI', 'Sambel Ijo Terasi', 'RAW_MATERIAL', 'Porsi', 'Batch', 30.000, 0.000, 0.000, TRUE, TRUE),
 (7, 'RM-ATI-AMPELA', 'Ati Ampela', 'RAW_MATERIAL', 'KG', 'Batch', 100.000, 0.000, 0.000, TRUE, TRUE),
 (8, 'RM-TAHU-GORENG', 'Tahu Goreng', 'RAW_MATERIAL', 'Pcs', 'Batch', 6.000, 0.000, 0.000, TRUE, TRUE);

INSERT INTO menu_packages (id, name, active) VALUES
 (1, 'Ati Ampela', TRUE),
 (2, 'Ayam Goreng Basah 1 Ekor', TRUE),
 (3, 'Ayam Goreng Basah 1 Potong', TRUE),
 (4, 'Ayam Goreng Basah 1/2 Ekor', TRUE),
 (5, 'Extra Sambal', TRUE),
 (6, 'Jukut Goreng', TRUE),
 (7, 'Kerupuk Coklat', TRUE),
 (8, 'Kerupuk Putih', TRUE),
 (9, 'Nasi Ayam Tumbuk Basah', TRUE),
 (10, 'Nasi Jeruk', TRUE),
 (11, 'Nasi Putih', TRUE),
 (12, 'Nasi Uduk', TRUE),
 (13, 'Paket Lengkap', TRUE),
 (14, 'Sambal Hijau', TRUE),
 (15, 'Sambal Merah', TRUE),
 (16, 'Tahu Goreng', TRUE),
 (17, 'Air Mineral', TRUE),
 (18, 'Coffee Beer', TRUE),
 (19, 'Es batu', TRUE),
 (20, 'Es Jeruk', TRUE),
 (21, 'Fanta Susu', TRUE),
 (22, 'Sarsaparilla', TRUE),
 (23, 'Teh Manis', TRUE),
 (24, 'Teh Tawar', TRUE),
 (25, 'Packaging Take Away', TRUE),
 (26, 'TEST FOOD SM', TRUE),
 (27, 'Kulit balacan kecil', TRUE),
 (28, 'kulit balacan basar', TRUE),
 (29, 'kulit krispy kecil', TRUE),
 (30, 'kulit krispy besar', TRUE);

INSERT INTO package_components (recipe_id, item_id, quantity) VALUES
 (1, 7, 1.000),
 (2, 2, 4.000), (2, 3, 1.000), (2, 5, 2.000), (2, 6, 2.000),
 (3, 2, 1.000), (3, 5, 1.000), (3, 6, 1.000),
 (4, 2, 2.000), (4, 5, 1.000), (4, 6, 1.000),
 (9, 2, 1.000), (9, 4, 1.000), (9, 5, 1.000),
 (13, 2, 1.000), (13, 4, 1.000), (13, 5, 1.000), (13, 6, 1.000),
 (14, 6, 1.000),
 (15, 5, 1.000),
 (16, 8, 1.000),
 (26, 2, 1.000), (26, 3, 1.000), (26, 4, 1.000), (26, 5, 1.000),
 (26, 6, 1.000), (26, 7, 0.300), (26, 8, 1.000);