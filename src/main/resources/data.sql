INSERT INTO permissions (name) VALUES ('READ_PROFILE'), ('MANAGE_USERS') ON CONFLICT (name) DO NOTHING;
INSERT INTO roles (name) VALUES ('ADMIN'), ('USER') ON CONFLICT (name) DO NOTHING;

INSERT INTO users (username, password_hash, email) VALUES
                                                       ('admin', '$2a$10$l/WlqLpmmeWXo8q6MTq0auKiHbWUO1Ykb4mghSIg84DorgS.ZiVCG', 'admin@example.com'),
                                                       ('user', '$2a$10$l/WlqLpmmeWXo8q6MTq0auKiHbWUO1Ykb4mghSIg84DorgS.ZiVCG', 'user@example.com')
    ON CONFLICT (username) DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p WHERE r.name = 'ADMIN'
    ON CONFLICT DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p WHERE r.name = 'USER' AND p.name = 'READ_PROFILE'
    ON CONFLICT DO NOTHING;

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'admin' AND r.name = 'ADMIN'
    ON CONFLICT DO NOTHING;

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'user' AND r.name = 'USER'
    ON CONFLICT DO NOTHING;