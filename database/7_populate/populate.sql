-- ==========================================================
-- 1. STATUSES
-- ==========================================================
INSERT INTO STATUS (id_status, name) VALUES (1, 'DRAFT');
INSERT INTO STATUS (id_status, name) VALUES (2, 'TO_VALIDATE');
INSERT INTO STATUS (id_status, name) VALUES (3, 'PUBLISHED');
INSERT INTO STATUS (id_status, name) VALUES (4, 'REJECTED');
INSERT INTO STATUS (id_status, name) VALUES (5, 'ARCHIVED');

-- ==========================================================
-- 2. TAGS
-- ==========================================================
INSERT INTO TAG (name) VALUES ('Entrée');
INSERT INTO TAG (name) VALUES ('Plat');
INSERT INTO TAG (name) VALUES ('Dessert');

-- ==========================================================
-- 3. STOCK_UNIT
-- ==========================================================
INSERT INTO STOCK_UNIT (unit_reference) VALUES ('g');
INSERT INTO STOCK_UNIT (unit_reference) VALUES ('kg');
INSERT INTO STOCK_UNIT (unit_reference) VALUES ('cl');
INSERT INTO STOCK_UNIT (unit_reference) VALUES ('ml');
INSERT INTO STOCK_UNIT (unit_reference) VALUES ('l');

-- ==========================================================
-- 4. PRODUCT
-- ==========================================================
INSERT INTO PRODUCT (name) VALUES ('Pain');
INSERT INTO PRODUCT (name) VALUES ('Soupe');
INSERT INTO PRODUCT (name) VALUES ('Lait');
INSERT INTO PRODUCT (name) VALUES ('Carotte');
INSERT INTO PRODUCT (name) VALUES ('Courgette');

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
VALUES ('admin@admin.com', 'ROLE_CHANGE', 'ADMINISTRATOR', 'admin@admin.com', 'USER', 'ADMINISTRATOR');

INSERT INTO AUDIT_LOG (email, operation_type, target_table, business_key, old_value, new_value)
VALUES ('admin@admin.com', 'ROLE_CHANGE', 'MODERATOR', 'modo@modo.com', 'USER', 'MODERATOR');

COMMIT;