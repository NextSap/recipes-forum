-- ==========================================================
-- 1. STATUTS
-- ==========================================================
INSERT INTO STATUS (id_status, name) VALUES (1, 'draft');
INSERT INTO STATUS (id_status, name) VALUES (2, 'to_validate');
INSERT INTO STATUS (id_status, name) VALUES (3, 'published');
INSERT INTO STATUS (id_status, name) VALUES (4, 'rejected');
INSERT INTO STATUS (id_status, name) VALUES (5, 'archived');

-- ==========================================================
-- 2. USERS, MODERATORS, ADMINISTRATORS
-- ==========================================================
INSERT INTO USERS (firstname, lastname, email, password_hash, salt)
VALUES ('Admin', 'Admin', 'admin@admin.com', 'password', 'U2tw657mRnW3sN');

INSERT INTO USERS (firstname, lastname, email, password_hash, salt)
VALUES ('Modo', 'Modo', 'modo@modo.com', 'password', 'kYKt78Zis22n2C');

INSERT INTO USERS (firstname, lastname, email, password_hash, salt)
VALUES ('Gemini', 'User', 'gemini@user.com', 'password', '29QxENfg87kJa9');

INSERT INTO USERS (firstname, lastname, email, password_hash, salt)
VALUES ('ChatGPT', 'User', 'chatgpt@user.com', 'password', 'pP3Ae57CzhZg45');

INSERT INTO USERS (firstname, lastname, email, password_hash, salt)
VALUES ('Claude', 'User', 'claude@user.com', 'password', 'rX89Z43xqJwBr3');

INSERT INTO ADMINISTRATOR (email) VALUES ('admin@admin.com');
INSERT INTO MODERATOR (email) VALUES ('modo@modo.com');

INSERT INTO AUDIT_LOG (email, operation_type, target_table, business_key, old_value, new_value)
VALUES ('admin@admin.com', 'ROLE_CHANGE', 'ADMINISTRATOR', '?', 'USER', 'ADMINISTRATOR');

INSERT INTO AUDIT_LOG (email, operation_type, target_table, business_key, old_value, new_value)
VALUES ('modo@modo.com', 'ROLE_CHANGE', 'MODERATOR', '?', 'USER', 'MODERATOR');