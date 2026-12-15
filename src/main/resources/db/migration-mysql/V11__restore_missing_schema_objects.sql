-- Additive repair for the inventory_db schema.
-- Run only after reviewing the schema report and taking a database backup.
-- No application data is deleted or replaced by this script.
-- CREATE TABLE IF NOT EXISTS does not alter an existing table definition.
USE inventory_db;

CREATE TABLE IF NOT EXISTS categories (
    code VARCHAR(30) NOT NULL,
    name VARCHAR(80) NOT NULL,
    PRIMARY KEY (code),
    UNIQUE KEY uq_categories_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO categories (code, name) VALUES
    ('RAW_MATERIAL', 'Bahan Baku'),
    ('PACKAGING', 'Kemasan'),
    ('FINISHED_GOOD', 'Barang Jadi');

CREATE TABLE IF NOT EXISTS items (
    sku VARCHAR(40) NOT NULL,
    name VARCHAR(80) NOT NULL,
    category VARCHAR(30) NOT NULL,
    base_unit VARCHAR(20) NOT NULL,
    conversion_unit VARCHAR(20) NOT NULL,
    conversion_factor DECIMAL(14,3) NOT NULL CHECK (conversion_factor > 0),
    current_stock DECIMAL(14,3) NOT NULL DEFAULT 0.000 CHECK (current_stock >= 0),
    min_stock DECIMAL(14,3) NOT NULL DEFAULT 0.000 CHECK (min_stock >= 0),
    is_perishable TINYINT(1) NOT NULL DEFAULT 0,
    active TINYINT(1) NOT NULL DEFAULT 1,
    image_path VARCHAR(255) DEFAULT NULL,
    PRIMARY KEY (sku),
    UNIQUE KEY uq_items_name (name),
    KEY fk_items_category (category),
    KEY fk_items_base_unit (base_unit)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS item_batches (
    id BIGINT NOT NULL AUTO_INCREMENT,
    item_sku VARCHAR(40) NOT NULL,
    supplier_id BIGINT DEFAULT NULL,
    batch_number VARCHAR(80) NOT NULL,
    initial_qty DECIMAL(14,3) NOT NULL CHECK (initial_qty > 0),
    remaining_qty DECIMAL(14,3) NOT NULL CHECK (remaining_qty >= 0),
    purchase_price DECIMAL(14,2) NOT NULL DEFAULT 0.00 CHECK (purchase_price >= 0),
    expired_date DATE DEFAULT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    Referensi_dokumen VARCHAR(255) DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_item_batches_expired_date (expired_date),
    KEY fk_item_batch_supplier (supplier_id),
    KEY fk_item_batches_sku (item_sku),
    KEY idx_item_batches_fefo (item_sku, expired_date, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS menu_packages (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    active TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    UNIQUE KEY name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS roles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    role_name VARCHAR(40) NOT NULL,
    description VARCHAR(160) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_roles_name (role_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(80) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    UNIQUE KEY uq_users_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Existing child tables may contain rows whose parent records were removed.
-- Add each FK only when its columns exist and all non-NULL child values have a
-- parent. Rows with missing parents are preserved and reported as skipped FKs.
DELIMITER //

DROP PROCEDURE IF EXISTS _v11_add_fk_if_clean//
CREATE PROCEDURE _v11_add_fk_if_clean(
    IN p_table VARCHAR(64),
    IN p_constraint VARCHAR(64),
    IN p_column VARCHAR(64),
    IN p_parent VARCHAR(64),
    IN p_parent_column VARCHAR(64),
    IN p_on_delete VARCHAR(10),
    IN p_on_update VARCHAR(10)
)
BEGIN
    DECLARE v_columns INT DEFAULT 0;
    DECLARE v_parent_unique INT DEFAULT 0;
    DECLARE v_existing_fk INT DEFAULT 0;
    DECLARE v_constraint_name INT DEFAULT 0;
    DECLARE v_orphans BIGINT DEFAULT 0;

    SELECT COUNT(*) INTO v_columns
      FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA = DATABASE()
       AND ((TABLE_NAME = p_table AND COLUMN_NAME = p_column)
         OR (TABLE_NAME = p_parent AND COLUMN_NAME = p_parent_column));

    IF v_columns <> 2 THEN
        SELECT CONCAT('SKIPPED ', p_constraint, ': expected columns are absent') AS migration_note;
    ELSE
        SELECT COUNT(*) INTO v_existing_fk
          FROM information_schema.KEY_COLUMN_USAGE
         WHERE CONSTRAINT_SCHEMA = DATABASE()
           AND TABLE_NAME = p_table
           AND COLUMN_NAME = p_column
           AND REFERENCED_TABLE_NAME IS NOT NULL;

        SELECT COUNT(*) INTO v_constraint_name
          FROM information_schema.TABLE_CONSTRAINTS
         WHERE CONSTRAINT_SCHEMA = DATABASE()
           AND CONSTRAINT_NAME = p_constraint;

        SELECT COUNT(*) INTO v_parent_unique
          FROM information_schema.STATISTICS
         WHERE TABLE_SCHEMA = DATABASE()
           AND TABLE_NAME = p_parent
           AND COLUMN_NAME = p_parent_column
           AND SEQ_IN_INDEX = 1
           AND NON_UNIQUE = 0;

        IF v_existing_fk > 0 THEN
            SELECT CONCAT('SKIPPED ', p_constraint, ': child column already has a foreign key') AS migration_note;
        ELSEIF v_constraint_name > 0 THEN
            SELECT CONCAT('SKIPPED ', p_constraint, ': constraint name is already in use') AS migration_note;
        ELSEIF v_parent_unique = 0 THEN
            SELECT CONCAT('SKIPPED ', p_constraint, ': referenced column is not a primary/unique key') AS migration_note;
        ELSE
            SET @v11_orphan_count = 0;
            SET @v11_fk_sql = CONCAT(
                'SELECT COUNT(*) INTO @v11_orphan_count FROM `', DATABASE(), '`.`', p_table,
                '` c LEFT JOIN `', DATABASE(), '`.`', p_parent,
                '` p ON c.`', p_column, '` = p.`', p_parent_column,
                '` WHERE c.`', p_column, '` IS NOT NULL AND p.`', p_parent_column, '` IS NULL'
            );
            PREPARE v11_stmt FROM @v11_fk_sql;
            EXECUTE v11_stmt;
            DEALLOCATE PREPARE v11_stmt;
            SET v_orphans = @v11_orphan_count;

            IF v_orphans > 0 THEN
                SELECT CONCAT('SKIPPED ', p_constraint, ': ', v_orphans,
                              ' child row(s) have no parent; restore/reconcile parent data first') AS migration_note;
            ELSE
                SET @v11_fk_sql = CONCAT(
                    'ALTER TABLE `', p_table, '` ADD CONSTRAINT `', p_constraint,
                    '` FOREIGN KEY (`', p_column, '`) REFERENCES `', p_parent,
                    '` (`', p_parent_column, '`)',
                    IF(p_on_delete IS NULL, '', CONCAT(' ON DELETE ', p_on_delete)),
                    IF(p_on_update IS NULL, '', CONCAT(' ON UPDATE ', p_on_update))
                );
                PREPARE v11_stmt FROM @v11_fk_sql;
                EXECUTE v11_stmt;
                DEALLOCATE PREPARE v11_stmt;
                SELECT CONCAT('ADDED ', p_constraint) AS migration_note;
            END IF;
        END IF;
    END IF;
END//

DELIMITER ;

CALL _v11_add_fk_if_clean('items', 'fk_items_base_unit', 'base_unit', 'units', 'code', NULL, NULL);
CALL _v11_add_fk_if_clean('items', 'fk_items_category', 'category', 'categories', 'code', NULL, NULL);
CALL _v11_add_fk_if_clean('item_batches', 'fk_item_batch_supplier', 'supplier_id', 'suppliers', 'id', NULL, NULL);
CALL _v11_add_fk_if_clean('item_batches', 'fk_item_batches_sku', 'item_sku', 'items', 'sku', NULL, 'CASCADE');
CALL _v11_add_fk_if_clean('alert_notifications', 'fk_alert_batch', 'batch_id', 'item_batches', 'id', NULL, NULL);
CALL _v11_add_fk_if_clean('alert_notifications', 'fk_alert_sku', 'item_sku', 'items', 'sku', 'CASCADE', 'CASCADE');
CALL _v11_add_fk_if_clean('package_components', 'fk_package_components_sku', 'item_sku', 'items', 'sku', NULL, 'CASCADE');
CALL _v11_add_fk_if_clean('package_components', 'fk_recipe_ingredient_recipe', 'recipe_id', 'menu_packages', 'id', 'CASCADE', 'CASCADE');
CALL _v11_add_fk_if_clean('stock_movements', 'fk_stock_movement_batch', 'batch_id', 'item_batches', 'id', NULL, NULL);
CALL _v11_add_fk_if_clean('stock_movements', 'fk_stock_movements_sku', 'item_sku', 'items', 'sku', NULL, 'CASCADE');
CALL _v11_add_fk_if_clean('stock_opnames', 'fk_stock_opnames_sku', 'item_sku', 'items', 'sku', NULL, 'CASCADE');
CALL _v11_add_fk_if_clean('user_roles', 'fk_user_role_user', 'user_id', 'users', 'id', 'CASCADE', NULL);
CALL _v11_add_fk_if_clean('user_roles', 'fk_user_role_role', 'role_id', 'roles', 'id', NULL, NULL);

DROP PROCEDURE IF EXISTS _v11_add_fk_if_clean;
