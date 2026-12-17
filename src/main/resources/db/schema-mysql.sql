-- Fresh-install schema for MariaDB/MySQL, aligned with the current JPA entities.
-- Create inventory_db first, then run this file once against an EMPTY database.
-- This is not an upgrade script. It contains no seed or operational data.

USE inventory_db;

CREATE TABLE categories (
    code VARCHAR(30) NOT NULL,
    name VARCHAR(80) NOT NULL,
    PRIMARY KEY (code),
    UNIQUE KEY uq_categories_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE units (
    code VARCHAR(20) NOT NULL,
    name VARCHAR(40) NOT NULL,
    PRIMARY KEY (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE suppliers (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(80) NOT NULL,
    contact_name VARCHAR(100) NULL,
    phone VARCHAR(40) NULL,
    email VARCHAR(160) NULL,
    lead_time_days INT NOT NULL,
    active TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    UNIQUE KEY uq_suppliers_name (name),
    CONSTRAINT chk_suppliers_lead_time CHECK (lead_time_days >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE items (
    sku VARCHAR(40) NOT NULL,
    name VARCHAR(80) NOT NULL,
    category VARCHAR(30) NOT NULL,
    base_unit VARCHAR(20) NOT NULL,
    conversion_unit VARCHAR(20) NOT NULL,
    conversion_factor DECIMAL(14,3) NOT NULL DEFAULT 1.000,
    unit_price DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    current_stock DECIMAL(14,3) NOT NULL DEFAULT 0.000,
    min_stock DECIMAL(14,3) NOT NULL DEFAULT 0.000,
    is_perishable TINYINT(1) NOT NULL DEFAULT 0,
    active TINYINT(1) NOT NULL DEFAULT 1,
    image_path VARCHAR(255) NULL,
    default_expired_date DATE NULL,
    PRIMARY KEY (sku),
    UNIQUE KEY uq_items_name (name),
    KEY fk_items_category (category),
    KEY fk_items_base_unit (base_unit),
    CONSTRAINT fk_items_category FOREIGN KEY (category) REFERENCES categories (code),
    CONSTRAINT fk_items_base_unit FOREIGN KEY (base_unit) REFERENCES units (code),
    CONSTRAINT chk_items_conversion_factor CHECK (conversion_factor > 0),
    CONSTRAINT chk_items_unit_price CHECK (unit_price >= 0),
    CONSTRAINT chk_items_current_stock CHECK (current_stock >= 0),
    CONSTRAINT chk_items_min_stock CHECK (min_stock >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE roles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    role_name VARCHAR(40) NOT NULL,
    description VARCHAR(160) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_roles_name (role_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(80) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    email VARCHAR(160) NULL,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    supplier_id BIGINT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_users_username (username),
    UNIQUE KEY uq_users_email (email),
    UNIQUE KEY uq_users_supplier (supplier_id),
    CONSTRAINT fk_users_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE password_reset_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    expires_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    used_at TIMESTAMP(6) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_password_reset_user (user_id),
    UNIQUE KEY uq_password_reset_hash (token_hash),
    CONSTRAINT fk_password_reset_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_role_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_role_role FOREIGN KEY (role_id) REFERENCES roles (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE menu_packages (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    active TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    UNIQUE KEY uq_menu_packages_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE cashier_transactions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    menu_paket_id BIGINT NOT NULL,
    menu_name VARCHAR(100) NOT NULL,
    nomor_struk VARCHAR(80) NOT NULL,
    no_meja VARCHAR(40) NOT NULL,
    portions DECIMAL(14,3) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_cashier_transactions_created_at (created_at),
    CONSTRAINT fk_cashier_transactions_menu FOREIGN KEY (menu_paket_id) REFERENCES menu_packages (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE item_batches (
    id BIGINT NOT NULL AUTO_INCREMENT,
    item_sku VARCHAR(40) NOT NULL,
    supplier_id BIGINT NULL,
    batch_number VARCHAR(80) NOT NULL,
    initial_qty DECIMAL(14,3) NOT NULL,
    remaining_qty DECIMAL(14,3) NOT NULL,
    purchase_price DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    expired_date DATE NULL,
    `Referensi_dokumen` VARCHAR(255) NULL,
    version BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uq_item_batch_ingredient_number (item_sku, batch_number),
    KEY idx_item_batches_fefo (item_sku, expired_date, id),
    KEY idx_item_batches_expired_date (expired_date),
    KEY fk_item_batch_supplier (supplier_id),
    CONSTRAINT fk_item_batches_item_sku FOREIGN KEY (item_sku) REFERENCES items (sku) ON UPDATE CASCADE,
    CONSTRAINT fk_item_batch_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers (id),
    CONSTRAINT chk_item_batches_initial_qty CHECK (initial_qty > 0),
    CONSTRAINT chk_item_batches_remaining_qty CHECK (remaining_qty >= 0),
    CONSTRAINT chk_item_batches_purchase_price CHECK (purchase_price >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE package_components (
    id BIGINT NOT NULL AUTO_INCREMENT,
    recipe_id BIGINT NOT NULL,
    item_sku VARCHAR(40) NOT NULL,
    quantity DECIMAL(14,3) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_package_component (recipe_id, item_sku),
    CONSTRAINT fk_recipe_ingredient_recipe FOREIGN KEY (recipe_id) REFERENCES menu_packages (id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_package_component_item_sku FOREIGN KEY (item_sku) REFERENCES items (sku) ON UPDATE CASCADE,
    CONSTRAINT chk_package_components_quantity CHECK (quantity > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE stock_movements (
    id BIGINT NOT NULL AUTO_INCREMENT,
    item_sku VARCHAR(40) NOT NULL,
    batch_id BIGINT NULL,
    type VARCHAR(30) NOT NULL,
    quantity DECIMAL(14,3) NOT NULL,
    reference_note VARCHAR(200) NULL,
    reason VARCHAR(40) NULL,
    nomor_struk VARCHAR(80) NULL,
    no_meja VARCHAR(40) NULL,
    cashier_transaction_id BIGINT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_stock_movements_ingredient_created (item_sku, created_at),
    KEY idx_stock_movements_batch_created (batch_id, created_at),
    KEY fk_stock_movements_cashier_transaction (cashier_transaction_id),
    CONSTRAINT fk_stock_movements_item_sku FOREIGN KEY (item_sku) REFERENCES items (sku) ON UPDATE CASCADE,
    CONSTRAINT fk_stock_movement_batch FOREIGN KEY (batch_id) REFERENCES item_batches (id),
    CONSTRAINT fk_stock_movements_cashier_transaction FOREIGN KEY (cashier_transaction_id) REFERENCES cashier_transactions (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE stock_opnames (
    id BIGINT NOT NULL AUTO_INCREMENT,
    item_sku VARCHAR(40) NOT NULL,
    book_qty DECIMAL(14,3) NOT NULL,
    physical_qty DECIMAL(14,3) NOT NULL,
    variance DECIMAL(14,3) NOT NULL,
    reason VARCHAR(40) NOT NULL,
    reference_note VARCHAR(200) NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'pending',
    submitted_by VARCHAR(80) NOT NULL,
    approved_by VARCHAR(80) NULL,
    created_at TIMESTAMP(6) NOT NULL,
    approved_at TIMESTAMP(6) NULL,
    PRIMARY KEY (id),
    KEY idx_stock_opnames_status_created (status, created_at),
    KEY idx_stock_opnames_item (item_sku),
    CONSTRAINT fk_stock_opname_item_sku FOREIGN KEY (item_sku) REFERENCES items (sku) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE alert_notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    alert_key VARCHAR(180) NOT NULL,
    kind VARCHAR(20) NOT NULL,
    item_sku VARCHAR(40) NULL,
    batch_id BIGINT NULL,
    message VARCHAR(300) NOT NULL,
    active TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP(6) NOT NULL,
    resolved_at TIMESTAMP(6) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_alert_notifications_key (alert_key),
    KEY idx_alert_active (active, kind),
    CONSTRAINT fk_alert_notification_item_sku FOREIGN KEY (item_sku) REFERENCES items (sku) ON UPDATE CASCADE,
    CONSTRAINT fk_alert_batch FOREIGN KEY (batch_id) REFERENCES item_batches (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE alert_notification_reads (
    id BIGINT NOT NULL AUTO_INCREMENT,
    alert_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    read_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uq_alert_read_user (alert_id, user_id),
    KEY idx_alert_read_user (user_id),
    CONSTRAINT fk_alert_read_alert FOREIGN KEY (alert_id) REFERENCES alert_notifications (id),
    CONSTRAINT fk_alert_read_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE supplier_item_prices (
    id BIGINT NOT NULL AUTO_INCREMENT,
    supplier_id BIGINT NOT NULL,
    item_sku VARCHAR(40) NOT NULL,
    unit_price DECIMAL(14,2) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_supplier_item_price (supplier_id, item_sku),
    CONSTRAINT fk_supplier_item_price_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers (id),
    CONSTRAINT fk_supplier_item_price_item FOREIGN KEY (item_sku) REFERENCES items (sku) ON UPDATE CASCADE,
    CONSTRAINT chk_supplier_item_price CHECK (unit_price >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
