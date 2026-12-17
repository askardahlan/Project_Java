-- Adds an optional one-to-one link between a Supplier portal account and its supplier.
-- Existing users remain unchanged; apply once after taking the normal database backup.
ALTER TABLE users
    ADD COLUMN supplier_id BIGINT NULL,
    ADD UNIQUE KEY uq_users_supplier (supplier_id),
    ADD CONSTRAINT fk_users_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers (id);
