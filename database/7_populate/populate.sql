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

-- ==========================================================
-- 6. RECIPE
-- ==========================================================
INSERT INTO RECIPE (id_recipe, name, description, creation_date, publication_date, views_count, photo, id_status, email, version)
VALUES (1, 'Velouté carotte et courgette', 'Une entrée douce et onctueuse aux légumes de saison.', SYSDATE - 20, SYSDATE - 18, 42, NULL, 3, 'jean@test.be', 1);
INSERT INTO RECIPE (id_recipe, name, description, creation_date, publication_date, views_count, photo, id_status, email, version)
VALUES (2, 'Crêpes classiques', 'Une pâte à crêpes simple et légère pour le dessert ou le goûter.', SYSDATE - 16, SYSDATE - 14, 128, NULL, 3, 'jean@test.be', 1);
INSERT INTO RECIPE (id_recipe, name, description, creation_date, publication_date, views_count, photo, id_status, email, version)
VALUES (3, 'Purée de courgettes au beurre', 'Un accompagnement ou plat végétarien fondant et rapide à préparer.', SYSDATE - 5, NULL, 0, NULL, 1, 'gemini@user.com', 1);
INSERT INTO RECIPE (id_recipe, name, description, creation_date, publication_date, views_count, photo, id_status, email, version)
VALUES (4, 'Pain perdu', 'La recette traditionnelle anti-gaspillage pour recycler le pain rassis.', SYSDATE - 3, NULL, 0, NULL, 2, 'chatgpt@user.com', 1);
INSERT INTO RECIPE (id_recipe, name, description, creation_date, publication_date, views_count, photo, id_status, email, version)
VALUES (5, 'Soupe rapide', 'Une soupe toute prête simplement réchauffée.', SYSDATE - 10, NULL, 5, NULL, 4, 'claude@user.com', 1);
INSERT INTO RECIPE (id_recipe, name, description, creation_date, publication_date, views_count, photo, id_status, email, version)
VALUES (6, 'Mousse au chocolat noir', 'Une mousse intense et aérienne au chocolat noir.', SYSDATE - 25, SYSDATE - 22, 87, NULL, 5, 'jean@test.be', 1);

-- ==========================================================
-- 7. STEP
-- ==========================================================
-- Recette 1 : Velouté carotte et courgette
INSERT INTO STEP (order_number, instruction, id_recipe) VALUES (1, 'Éplucher et couper les carottes, les courgettes et l''oignon en morceaux.', 1);
INSERT INTO STEP (order_number, instruction, id_recipe) VALUES (2, 'Faire revenir l''oignon dans le beurre fondu pendant 5 minutes.', 1);
INSERT INTO STEP (order_number, instruction, id_recipe) VALUES (3, 'Ajouter les carottes et les courgettes, couvrir d''eau et cuire 25 minutes.', 1);
INSERT INTO STEP (order_number, instruction, id_recipe) VALUES (4, 'Mixer finement en ajoutant le lait pour obtenir un velouté onctueux.', 1);

-- Recette 2 : Crêpes classiques
INSERT INTO STEP (order_number, instruction, id_recipe) VALUES (1, 'Verser la farine et le sucre dans un saladier, puis former un puits.', 2);
INSERT INTO STEP (order_number, instruction, id_recipe) VALUES (2, 'Ajouter les oeufs et le beurre fondu, puis mélanger en incorporant le lait progressivement.', 2);
INSERT INTO STEP (order_number, instruction, id_recipe) VALUES (3, 'Laisser reposer la pâte 30 minutes à température ambiante.', 2);
INSERT INTO STEP (order_number, instruction, id_recipe) VALUES (4, 'Cuire les crêpes une à deux minutes de chaque côté dans une poêle chaude.', 2);

-- Recette 3 : Purée de courgettes au beurre
INSERT INTO STEP (order_number, instruction, id_recipe) VALUES (1, 'Laver et couper les courgettes en rondelles.', 3);
INSERT INTO STEP (order_number, instruction, id_recipe) VALUES (2, 'Les faire cuire à la vapeur ou à l''eau bouillante pendant 15 minutes, puis bien égoutter.', 3);
INSERT INTO STEP (order_number, instruction, id_recipe) VALUES (3, 'Écraser ou mixer les courgettes avec le beurre et le lait jusqu''à obtenir une purée lisse.', 3);

-- Recette 4 : Pain perdu
INSERT INTO STEP (order_number, instruction, id_recipe) VALUES (1, 'Couper le pain rassis en tranches épaisses.', 4);
INSERT INTO STEP (order_number, instruction, id_recipe) VALUES (2, 'Battre les oeufs avec le lait et le sucre dans un plat creux.', 4);
INSERT INTO STEP (order_number, instruction, id_recipe) VALUES (3, 'Tremper rapidement chaque tranche de pain dans le mélange.', 4);
INSERT INTO STEP (order_number, instruction, id_recipe) VALUES (4, 'Faire dorer les tranches à la poêle 2 à 3 minutes de chaque côté.', 4);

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