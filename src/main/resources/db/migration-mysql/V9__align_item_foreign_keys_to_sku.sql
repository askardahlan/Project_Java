-- The live database uses items.sku as its primary key. Remove numeric item_id
-- remnants that otherwise prevent inserts into package_components.
ALTER TABLE package_components
    DROP INDEX uq_package_component,
    DROP INDEX fk_recipe_ingredient_ingredient,
    DROP COLUMN item_id,
    MODIFY COLUMN item_sku VARCHAR(40) NOT NULL,
    ADD CONSTRAINT uq_package_component_sku UNIQUE (recipe_id, item_sku);

ALTER TABLE alert_notifications
    DROP COLUMN item_id;
