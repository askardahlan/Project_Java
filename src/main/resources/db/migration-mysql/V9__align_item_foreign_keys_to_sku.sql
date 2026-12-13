-- The Java entities use items.sku as the item key. Earlier migrations use the
-- numeric items.id, so preserve the existing relationships while changing
-- their foreign-key columns to SKU values.

DROP VIEW IF EXISTS inventory_logs;

ALTER TABLE stock_movements ADD COLUMN item_sku VARCHAR(40) NULL;
UPDATE stock_movements sm
JOIN items i ON i.id = sm.item_id
SET sm.item_sku = i.sku;
ALTER TABLE stock_movements
    DROP FOREIGN KEY fk_stock_movement_ingredient,
    DROP INDEX idx_stock_movements_ingredient_created,
    DROP COLUMN item_id,
    MODIFY COLUMN item_sku VARCHAR(40) NOT NULL,
    ADD INDEX idx_stock_movements_ingredient_created (item_sku, created_at),
    ADD CONSTRAINT fk_stock_movement_item_sku FOREIGN KEY (item_sku) REFERENCES items(sku);

ALTER TABLE item_batches ADD COLUMN item_sku VARCHAR(40) NULL;
UPDATE item_batches b
JOIN items i ON i.id = b.item_id
SET b.item_sku = i.sku;
ALTER TABLE item_batches
    DROP FOREIGN KEY fk_item_batch_ingredient,
    DROP INDEX uq_item_batch_ingredient_number,
    DROP INDEX idx_item_batches_fefo,
    DROP COLUMN item_id,
    MODIFY COLUMN item_sku VARCHAR(40) NOT NULL,
    ADD INDEX idx_item_batches_fefo (item_sku, expired_date, id),
    ADD CONSTRAINT uq_item_batch_ingredient_number UNIQUE (item_sku, batch_number),
    ADD CONSTRAINT fk_item_batch_item_sku FOREIGN KEY (item_sku) REFERENCES items(sku),
    ADD COLUMN Referensi_dokumen VARCHAR(255) NULL;

ALTER TABLE package_components ADD COLUMN item_sku VARCHAR(40) NULL;
UPDATE package_components pc
JOIN items i ON i.id = pc.item_id
SET pc.item_sku = i.sku;
ALTER TABLE package_components
    DROP FOREIGN KEY fk_recipe_ingredient_ingredient,
    DROP INDEX uq_package_component,
    DROP COLUMN item_id,
    MODIFY COLUMN item_sku VARCHAR(40) NOT NULL,
    ADD CONSTRAINT uq_package_component_sku UNIQUE (recipe_id, item_sku),
    ADD CONSTRAINT fk_package_component_item_sku FOREIGN KEY (item_sku) REFERENCES items(sku);

ALTER TABLE stock_opnames ADD COLUMN item_sku VARCHAR(40) NULL;
UPDATE stock_opnames op
JOIN items i ON i.id = op.item_id
SET op.item_sku = i.sku;
ALTER TABLE stock_opnames
    DROP FOREIGN KEY fk_stock_opnames_item,
    DROP INDEX idx_stock_opnames_item,
    DROP COLUMN item_id,
    MODIFY COLUMN item_sku VARCHAR(40) NOT NULL,
    ADD INDEX idx_stock_opnames_item (item_sku),
    ADD CONSTRAINT fk_stock_opname_item_sku FOREIGN KEY (item_sku) REFERENCES items(sku);

ALTER TABLE alert_notifications ADD COLUMN item_sku VARCHAR(40) NULL;
UPDATE alert_notifications an
JOIN items i ON i.id = an.item_id
SET an.item_sku = i.sku;
ALTER TABLE alert_notifications
    DROP FOREIGN KEY fk_alert_ingredient,
    DROP COLUMN item_id,
    ADD CONSTRAINT fk_alert_notification_item_sku FOREIGN KEY (item_sku) REFERENCES items(sku);

CREATE VIEW inventory_logs AS
SELECT id, item_sku, batch_id, type, quantity, reference_note, reason, created_at
FROM stock_movements;
