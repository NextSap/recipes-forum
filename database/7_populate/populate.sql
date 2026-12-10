-- ==========================================================
-- 1. STATUTS
-- ==========================================================
INSERT INTO STATUS (id_status, name) VALUES (1, 'DRAFT');
INSERT INTO STATUS (id_status, name) VALUES (2, 'TO_VALIDATE');
INSERT INTO STATUS (id_status, name) VALUES (3, 'PUBLISHED');
/*INSERT INTO STATUS (id_status, name) VALUES (4, 'REJECTED');*/
INSERT INTO STATUS (id_status, name) VALUES (5, 'ARCHIVED');

-- ==========================================================
-- 2. USERS, MODERATORS, ADMINISTRATORS
-- ==========================================================
INSERT INTO users (email, firstname, lastname, password_hash)
VALUES (
           'jean@test.be', 'Jean', 'Dupont',
           '323B9B92BAB441089245A17859C09394:DE55D1743F1CF54B3EB9D349A01CF30AA40E8F3CE132B3800ACFF42B1C37CEF5'
       );
INSERT INTO USERS (firstname, lastname, email, password_hash)
VALUES ('Admin', 'Admin', 'admin@admin.com', 'password');

INSERT INTO USERS (firstname, lastname, email, password_hash)
VALUES ('Modo', 'Modo', 'modo@modo.com', 'password');

INSERT INTO USERS (firstname, lastname, email, password_hash)
VALUES ('Gemini', 'User', 'gemini@user.com', 'password');

INSERT INTO USERS (firstname, lastname, email, password_hash)
VALUES ('ChatGPT', 'User', 'chatgpt@user.com', 'password');

INSERT INTO USERS (firstname, lastname, email, password_hash)
VALUES ('Claude', 'User', 'claude@user.com', 'password');

INSERT INTO ADMINISTRATOR (email) VALUES ('admin@admin.com');
INSERT INTO MODERATOR (email) VALUES ('modo@modo.com');

INSERT INTO AUDIT_LOG (email, operation_type, target_table, business_key, old_value, new_value)
VALUES ('admin@admin.com', 'ROLE_CHANGE', 'ADMINISTRATOR', '?', 'USER', 'ADMINISTRATOR');

INSERT INTO AUDIT_LOG (email, operation_type, target_table, business_key, old_value, new_value)
VALUES ('modo@modo.com', 'ROLE_CHANGE', 'MODERATOR', '?', 'USER', 'MODERATOR');