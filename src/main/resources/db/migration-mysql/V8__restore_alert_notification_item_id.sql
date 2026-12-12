ALTER TABLE alert_notifications
    ADD COLUMN IF NOT EXISTS item_id BIGINT NULL;
