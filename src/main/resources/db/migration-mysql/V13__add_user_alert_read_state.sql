-- Additive migration: stores each user's read state without modifying alerts or users.
-- Safe for existing alert history; apply once to a backup-verified MariaDB database.
CREATE TABLE IF NOT EXISTS alert_notification_reads (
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
