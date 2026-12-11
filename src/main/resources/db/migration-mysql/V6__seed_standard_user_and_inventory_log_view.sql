INSERT INTO roles (role_name, description)
VALUES ('ROLE_USER', 'Pengguna standar');

INSERT INTO users (username, password_hash, enabled)
VALUES ('user', '$2a$10$DlVBH1lzfSWNqiAyeRJmXeC29qfxE2cdsz3j4wXjJB6pP61PhZjTu', TRUE);

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u
CROSS JOIN roles r
WHERE u.username = 'user' AND r.role_name = 'ROLE_USER';

CREATE VIEW inventory_logs AS
SELECT id, item_id, batch_id, type, quantity, reference_note, reason, created_at
FROM stock_movements;