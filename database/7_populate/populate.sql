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
INSERT INTO STOCK_UNIT (unit_reference) VALUES ('pièce');

-- ==========================================================
-- 4. PRODUCT
-- ==========================================================
INSERT INTO PRODUCT (name) VALUES ('Pain');
INSERT INTO PRODUCT (name) VALUES ('Soupe');
INSERT INTO PRODUCT (name) VALUES ('Lait');
INSERT INTO PRODUCT (name) VALUES ('Carotte');
INSERT INTO PRODUCT (name) VALUES ('Courgette');
INSERT INTO PRODUCT (name) VALUES ('Pomme de terre');
INSERT INTO PRODUCT (name) VALUES ('Oignon');
INSERT INTO PRODUCT (name) VALUES ('Beurre');
INSERT INTO PRODUCT (name) VALUES ('Sucre');
INSERT INTO PRODUCT (name) VALUES ('Farine');
INSERT INTO PRODUCT (name) VALUES ('Oeuf');
INSERT INTO PRODUCT (name) VALUES ('Chocolat noir');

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

INSERT INTO STEP (order_number, instruction, id_recipe) VALUES (1, 'Chauffer la soupe et servir.', 5);

INSERT INTO STEP (order_number, instruction, id_recipe) VALUES (1, 'Faire fondre le chocolat noir avec le beurre au bain-marie.', 6);
INSERT INTO STEP (order_number, instruction, id_recipe) VALUES (2, 'Incorporer les jaunes puis les blancs montés en neige avec le sucre.', 6);

-- ==========================================================
-- 8. RECIPE_PRODUCT
-- ==========================================================
INSERT INTO RECIPE_PRODUCT (id_recipe, order_number, id_product, quantity, id_unit)
SELECT 1, 1, p.id_product, 500, u.id_unit FROM PRODUCT p, STOCK_UNIT u WHERE p.name = 'Carotte' AND u.unit_reference = 'g';
INSERT INTO RECIPE_PRODUCT (id_recipe, order_number, id_product, quantity, id_unit)
SELECT 1, 2, p.id_product, 400, u.id_unit FROM PRODUCT p, STOCK_UNIT u WHERE p.name = 'Courgette' AND u.unit_reference = 'g';
INSERT INTO RECIPE_PRODUCT (id_recipe, order_number, id_product, quantity, id_unit)
SELECT 1, 3, p.id_product, 1, u.id_unit FROM PRODUCT p, STOCK_UNIT u WHERE p.name = 'Oignon' AND u.unit_reference = 'pièce';
INSERT INTO RECIPE_PRODUCT (id_recipe, order_number, id_product, quantity, id_unit)
SELECT 1, 4, p.id_product, 20, u.id_unit FROM PRODUCT p, STOCK_UNIT u WHERE p.name = 'Beurre' AND u.unit_reference = 'g';
INSERT INTO RECIPE_PRODUCT (id_recipe, order_number, id_product, quantity, id_unit)
SELECT 1, 5, p.id_product, 10, u.id_unit FROM PRODUCT p, STOCK_UNIT u WHERE p.name = 'Lait' AND u.unit_reference = 'cl';

INSERT INTO RECIPE_PRODUCT (id_recipe, order_number, id_product, quantity, id_unit)
SELECT 2, 1, p.id_product, 250, u.id_unit FROM PRODUCT p, STOCK_UNIT u WHERE p.name = 'Farine' AND u.unit_reference = 'g';
INSERT INTO RECIPE_PRODUCT (id_recipe, order_number, id_product, quantity, id_unit)
SELECT 2, 2, p.id_product, 500, u.id_unit FROM PRODUCT p, STOCK_UNIT u WHERE p.name = 'Lait' AND u.unit_reference = 'ml';
INSERT INTO RECIPE_PRODUCT (id_recipe, order_number, id_product, quantity, id_unit)
SELECT 2, 3, p.id_product, 3, u.id_unit FROM PRODUCT p, STOCK_UNIT u WHERE p.name = 'Oeuf' AND u.unit_reference = 'pièce';
INSERT INTO RECIPE_PRODUCT (id_recipe, order_number, id_product, quantity, id_unit)
SELECT 2, 4, p.id_product, 50, u.id_unit FROM PRODUCT p, STOCK_UNIT u WHERE p.name = 'Sucre' AND u.unit_reference = 'g';
INSERT INTO RECIPE_PRODUCT (id_recipe, order_number, id_product, quantity, id_unit)
SELECT 2, 5, p.id_product, 30, u.id_unit FROM PRODUCT p, STOCK_UNIT u WHERE p.name = 'Beurre' AND u.unit_reference = 'g';

INSERT INTO RECIPE_PRODUCT (id_recipe, order_number, id_product, quantity, id_unit)
SELECT 3, 1, p.id_product, 600, u.id_unit FROM PRODUCT p, STOCK_UNIT u WHERE p.name = 'Courgette' AND u.unit_reference = 'g';
INSERT INTO RECIPE_PRODUCT (id_recipe, order_number, id_product, quantity, id_unit)
SELECT 3, 2, p.id_product, 20, u.id_unit FROM PRODUCT p, STOCK_UNIT u WHERE p.name = 'Lait' AND u.unit_reference = 'cl';
INSERT INTO RECIPE_PRODUCT (id_recipe, order_number, id_product, quantity, id_unit)
SELECT 3, 3, p.id_product, 25, u.id_unit FROM PRODUCT p, STOCK_UNIT u WHERE p.name = 'Beurre' AND u.unit_reference = 'g';

INSERT INTO RECIPE_PRODUCT (id_recipe, order_number, id_product, quantity, id_unit)
SELECT 4, 1, p.id_product, 200, u.id_unit FROM PRODUCT p, STOCK_UNIT u WHERE p.name = 'Pain' AND u.unit_reference = 'g';
INSERT INTO RECIPE_PRODUCT (id_recipe, order_number, id_product, quantity, id_unit)
SELECT 4, 2, p.id_product, 25, u.id_unit FROM PRODUCT p, STOCK_UNIT u WHERE p.name = 'Lait' AND u.unit_reference = 'cl';
INSERT INTO RECIPE_PRODUCT (id_recipe, order_number, id_product, quantity, id_unit)
SELECT 4, 3, p.id_product, 2, u.id_unit FROM PRODUCT p, STOCK_UNIT u WHERE p.name = 'Oeuf' AND u.unit_reference = 'pièce';
INSERT INTO RECIPE_PRODUCT (id_recipe, order_number, id_product, quantity, id_unit)
SELECT 4, 4, p.id_product, 40, u.id_unit FROM PRODUCT p, STOCK_UNIT u WHERE p.name = 'Sucre' AND u.unit_reference = 'g';

INSERT INTO RECIPE_PRODUCT (id_recipe, order_number, id_product, quantity, id_unit)
SELECT 5, 1, p.id_product, 1, u.id_unit FROM PRODUCT p, STOCK_UNIT u WHERE p.name = 'Soupe' AND u.unit_reference = 'l';

INSERT INTO RECIPE_PRODUCT (id_recipe, order_number, id_product, quantity, id_unit)
SELECT 6, 1, p.id_product, 200, u.id_unit FROM PRODUCT p, STOCK_UNIT u WHERE p.name = 'Chocolat noir' AND u.unit_reference = 'g';
INSERT INTO RECIPE_PRODUCT (id_recipe, order_number, id_product, quantity, id_unit)
SELECT 6, 2, p.id_product, 4, u.id_unit FROM PRODUCT p, STOCK_UNIT u WHERE p.name = 'Oeuf' AND u.unit_reference = 'pièce';
INSERT INTO RECIPE_PRODUCT (id_recipe, order_number, id_product, quantity, id_unit)
SELECT 6, 3, p.id_product, 30, u.id_unit FROM PRODUCT p, STOCK_UNIT u WHERE p.name = 'Sucre' AND u.unit_reference = 'g';
INSERT INTO RECIPE_PRODUCT (id_recipe, order_number, id_product, quantity, id_unit)
SELECT 6, 4, p.id_product, 50, u.id_unit FROM PRODUCT p, STOCK_UNIT u WHERE p.name = 'Beurre' AND u.unit_reference = 'g';

-- ==========================================================
-- 9. RECIPE_TAG
-- ==========================================================
INSERT INTO RECIPE_TAG (id_recipe, id_tag) SELECT 1, id_tag FROM TAG WHERE name = 'Entrée';
INSERT INTO RECIPE_TAG (id_recipe, id_tag) SELECT 2, id_tag FROM TAG WHERE name = 'Dessert';
INSERT INTO RECIPE_TAG (id_recipe, id_tag) SELECT 3, id_tag FROM TAG WHERE name = 'Plat';
INSERT INTO RECIPE_TAG (id_recipe, id_tag) SELECT 4, id_tag FROM TAG WHERE name = 'Dessert';
INSERT INTO RECIPE_TAG (id_recipe, id_tag) SELECT 5, id_tag FROM TAG WHERE name = 'Entrée';
INSERT INTO RECIPE_TAG (id_recipe, id_tag) SELECT 6, id_tag FROM TAG WHERE name = 'Dessert';

-- ==========================================================
-- 10. MODERATION_HISTORY & AUDIT_LOG (pour les recettes)
-- ==========================================================
INSERT INTO MODERATION_HISTORY (id_recipe, email, old_status, new_status, event_date, motif)
VALUES (1, 'julien@modo.be', 2, 3, SYSDATE - 18, 'Recette claire et complète, validée.');

INSERT INTO MODERATION_HISTORY (id_recipe, email, old_status, new_status, event_date, motif)
VALUES (2, 'julien@modo.be', 2, 3, SYSDATE - 14, 'Excellente recette, publiée.');

INSERT INTO MODERATION_HISTORY (id_recipe, email, old_status, new_status, event_date, motif)
VALUES (5, 'julien@modo.be', 2, 4, SYSDATE - 8, 'Instructions trop vagues, merci de détailler la préparation.');

INSERT INTO MODERATION_HISTORY (id_recipe, email, old_status, new_status, event_date, motif)
VALUES (6, 'julien@modo.be', 3, 5, SYSDATE - 10, 'Archivée suite à une nouvelle version.');

INSERT INTO AUDIT_LOG (email, operation_type, target_table, business_key, old_value, new_value)
VALUES ('julien@modo.be', 'PUBLISH', 'RECIPE', '1', 'TO_VALIDATE', 'PUBLISHED');

INSERT INTO AUDIT_LOG (email, operation_type, target_table, business_key, old_value, new_value)
VALUES ('julien@modo.be', 'PUBLISH', 'RECIPE', '2', 'TO_VALIDATE', 'PUBLISHED');

INSERT INTO AUDIT_LOG (email, operation_type, target_table, business_key, old_value, new_value)
VALUES ('julien@modo.be', 'REJECT', 'RECIPE', '5', 'TO_VALIDATE', 'REJECTED');

INSERT INTO AUDIT_LOG (email, operation_type, target_table, business_key, old_value, new_value)
VALUES ('julien@modo.be', 'ARCHIVE', 'RECIPE', '6', 'PUBLISHED', 'ARCHIVED');

COMMIT;