CREATE TABLE stock_opnames (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    item_id BIGINT NOT NULL,
    book_qty DECIMAL(14,3) NOT NULL,
    physical_qty DECIMAL(14,3) NOT NULL,
    variance DECIMAL(14,3) NOT NULL,
    reason VARCHAR(40) NOT NULL,
    reference_note VARCHAR(200),
    status VARCHAR(20) NOT NULL DEFAULT 'pending',
    submitted_by VARCHAR(80) NOT NULL,
    approved_by VARCHAR(80),
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    approved_at TIMESTAMP(6) NULL DEFAULT NULL,
    CONSTRAINT fk_stock_opnames_item FOREIGN KEY (item_id) REFERENCES items(id),
    INDEX idx_stock_opnames_status_created (status, created_at),
    INDEX idx_stock_opnames_item (item_id)
);
