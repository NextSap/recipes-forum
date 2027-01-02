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
INSERT INTO TAG (name) VALUES ('Végétarien');
INSERT INTO TAG (name) VALUES ('Vegan');
INSERT INTO TAG (name) VALUES ('Sans gluten');
INSERT INTO TAG (name) VALUES ('Sans lactose');
INSERT INTO TAG (name) VALUES ('Rapide');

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
-- 5. USERS, MODERATORS, ADMINISTRATORS
-- ==========================================================
INSERT INTO USERS (email, firstname, lastname, password_hash, auth_token)
VALUES (
           'jean@test.be',
           'Jean',
           'Dupont',
           '323B9B92BAB441089245A17859C09394:DE55D1743F1CF54B3EB9D349A01CF30AA40E8F3CE132B3800ACFF42B1C37CEF5',
           NULL
       );

INSERT INTO USERS (firstname, lastname, email, password_hash, auth_token)
VALUES (
           'Admin',
           'Admin',
           'admin@admin.com',
           'password',
           NULL
       );

INSERT INTO USERS (firstname, lastname, email, password_hash, auth_token)
VALUES (
           'Modo',
           'Modo',
           'modo@modo.com',
           'password',
           NULL
       );

INSERT INTO USERS (firstname, lastname, email, password_hash, auth_token)
VALUES (
           'Gemini',
           'User',
           'gemini@user.com',
           'password',
           NULL
       );

INSERT INTO USERS (firstname, lastname, email, password_hash, auth_token)
VALUES (
           'ChatGPT',
           'User',
           'chatgpt@user.com',
           'password',
           NULL
       );

INSERT INTO USERS (firstname, lastname, email, password_hash, auth_token)
VALUES (
           'Claude',
           'User',
           'claude@user.com',
           'password',
           NULL
       );

INSERT INTO ADMINISTRATOR (email) VALUES ('admin@admin.com');
INSERT INTO MODERATOR (email) VALUES ('modo@modo.com');

INSERT INTO AUDIT_LOG (email, operation_type, target_table, business_key, old_value, new_value)
VALUES ('admin@admin.com', 'ROLE_CHANGE', 'ADMINISTRATOR', 'admin@admin.com', 'USER', 'ADMINISTRATOR');

INSERT INTO AUDIT_LOG (email, operation_type, target_table, business_key, old_value, new_value)
VALUES ('admin@admin.com', 'ROLE_CHANGE', 'MODERATOR', 'modo@modo.com', 'USER', 'MODERATOR');

COMMIT;