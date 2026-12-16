-- Additive migration: keeps the master selling/default price separate from
-- each supplier's purchase price for an item SKU.
ALTER TABLE items
    ADD COLUMN IF NOT EXISTS unit_price DECIMAL(14,2) NOT NULL DEFAULT 0.00;

CREATE TABLE IF NOT EXISTS supplier_item_prices (
    id BIGINT NOT NULL AUTO_INCREMENT,
    supplier_id BIGINT NOT NULL,
    item_sku VARCHAR(40) NOT NULL,
    unit_price DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    PRIMARY KEY (id),
    CONSTRAINT uq_supplier_item_price UNIQUE (supplier_id, item_sku),
    CONSTRAINT fk_supplier_item_price_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id),
    CONSTRAINT fk_supplier_item_price_item FOREIGN KEY (item_sku) REFERENCES items(sku)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
