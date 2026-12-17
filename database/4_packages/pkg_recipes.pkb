CREATE OR REPLACE PACKAGE BODY pkg_recipes AS

    PROCEDURE add_recipe(
        p_name IN recipe.name%TYPE,
        p_description IN recipe.description%TYPE,
        p_publication_date IN recipe.publication_date%TYPE DEFAULT NULL,
        p_photo IN recipe.photo%TYPE DEFAULT NULL,
        p_email IN recipe.email%TYPE,
        p_steps IN t_step_tab,
        p_recipe_products IN t_recipe_product_tab,
        p_tags IN t_id_tab,
        p_id_recipe OUT recipe.id_recipe%TYPE
    ) IS
    BEGIN
        INSERT INTO recipe (name, description, publication_date, photo, email)
        VALUES (p_name, p_description, p_publication_date, p_photo, p_email)
        RETURNING id_recipe INTO p_id_recipe;

        IF p_steps IS NOT NULL AND p_steps.COUNT > 0 THEN
            INSERT INTO step (id_recipe, order_number, instruction)
            SELECT p_id_recipe, order_number, instruction
            FROM TABLE (p_steps);
        END IF;

        IF p_recipe_products IS NOT NULL AND p_recipe_products.COUNT > 0 THEN
            INSERT INTO recipe_product (id_recipe, id_product, quantity, id_unit)
            SELECT p_id_recipe, id_product, quantity, id_unit
            FROM TABLE (p_recipe_products);
        END IF;

        IF p_tags IS NOT NULL AND p_tags.COUNT > 0 THEN
            INSERT INTO recipe_tag (id_recipe, id_tag)
            SELECT DISTINCT p_id_recipe, COLUMN_VALUE
            FROM TABLE (p_tags);
        END IF;

        INSERT INTO audit_log (email, operation_type, target_table, business_key, new_value)
        VALUES (p_email,
                'CREATE',
                'RECIPE',
                TO_CHAR(p_id_recipe),
                'Recipe created: ' || SUBSTR(p_name, 1, 150));

    EXCEPTION
        WHEN OTHERS THEN
            -- TODO call logging system
            RAISE;
    END add_recipe;


    PROCEDURE get_published_recipes(
        p_page IN NUMBER,
        p_size IN NUMBER,
        p_recipes OUT SYS_REFCURSOR,
        p_total OUT NUMBER
    ) IS
    BEGIN
        IF p_page < 1 OR p_size < 1 THEN
            RAISE_APPLICATION_ERROR(-20001, 'Pagination invalide');
        END IF;

        SELECT COUNT(r.id_recipe)
        INTO p_total
        FROM recipe r
                 JOIN status s ON s.id_status = r.id_status
        WHERE s.name = 'PUBLISHED';

        OPEN p_recipes FOR
            SELECT r.id_recipe,
                   r.name,
                   u.firstname || ' ' || u.lastname                    AS author,
                   r.views_count,
                   r.publication_date,
                   LISTAGG(t.name, ',') WITHIN GROUP (ORDER BY t.name) AS tags
            FROM recipe r
                     JOIN status s ON s.id_status = r.id_status
                     JOIN users u ON u.email = r.email
                     LEFT JOIN recipe_tag rt ON rt.id_recipe = r.id_recipe
                     LEFT JOIN tag t ON t.id_tag = rt.id_tag
            WHERE s.name = 'PUBLISHED'
            GROUP BY r.id_recipe, r.name, u.firstname, u.lastname, r.views_count, r.publication_date
            ORDER BY r.publication_date DESC, r.id_recipe DESC
            OFFSET (p_page - 1) * p_size ROWS FETCH NEXT p_size ROWS ONLY;
    END get_published_recipes;
    PROCEDURE get_recipes_by_status(
        p_status_id IN NUMBER,
        p_recipes_cursor OUT SYS_REFCURSOR,
        p_tags_cursor OUT SYS_REFCURSOR,
        p_prods_cursor OUT SYS_REFCURSOR,
        p_steps_cursor OUT SYS_REFCURSOR
    ) IS
    BEGIN
        -- Recipes
        OPEN p_recipes_cursor FOR
            SELECT r.id_recipe,
                   r.name,
                   r.description,
                   r.creation_date,
                   r.publication_date,
                   r.views_count,
                   r.photo,
                   r.version,
                   s.id_status AS status_id,
                   s.name      AS status_name,
                   u.email     AS user_email,
                   u.firstname AS user_firstname,
                   u.lastname  AS user_lastname
            FROM recipe r
                     JOIN status s ON r.id_status = s.id_status
                     JOIN users u ON r.email = u.email
            WHERE p_status_id IS NULL
               OR r.id_status = p_status_id
            ORDER BY r.creation_date ASC;

        -- Tags
        OPEN p_tags_cursor FOR
            SELECT rt.id_recipe, t.id_tag AS tag_id, t.name AS tag_name
            FROM recipe_tag rt
                     JOIN tag t ON rt.id_tag = t.id_tag
                     JOIN recipe r ON rt.id_recipe = r.id_recipe
            WHERE p_status_id IS NULL
               OR r.id_status = p_status_id;

        -- RecipeProducts
        OPEN p_prods_cursor FOR
            SELECT rp.id_recipe,
                   rp.quantity,
                   p.id_product AS product_id,
                   p.name       AS product_name,
                   su.id_unit   AS unit_id,
                   su.unit_reference
            FROM recipe_product rp
                     JOIN product p ON rp.id_product = p.id_product
                     JOIN stock_unit su ON rp.id_unit = su.id_unit
                     JOIN recipe r ON rp.id_recipe = r.id_recipe
            WHERE p_status_id IS NULL
               OR r.id_status = p_status_id;

        -- Steps
        OPEN p_steps_cursor FOR
            SELECT st.id_recipe, st.order_number, st.instruction
            FROM step st
                     JOIN recipe r ON st.id_recipe = r.id_recipe
            WHERE p_status_id IS NULL
               OR r.id_status = p_status_id
            ORDER BY st.id_recipe, st.order_number;
    EXCEPTION
        WHEN OTHERS THEN
            -- TODO call logging system
            RAISE;
    END get_recipes_by_status;

    PROCEDURE update_recipe(
        p_id_recipe IN NUMBER,
        p_name IN VARCHAR2,
        p_description IN VARCHAR2,
        p_photo IN BLOB,
        p_status_id IN NUMBER,
        p_user_email IN VARCHAR2,
        p_steps IN T_STEP_TAB,
        p_products IN T_RECIPE_PRODUCT_TAB,
        p_tags IN T_ID_TAB,
        p_updated_count OUT NUMBER
    ) IS
    BEGIN
        -- Update recipe
        UPDATE recipe
        SET name        = p_name,
            description = p_description,
            photo       = COALESCE(p_photo, photo),
            id_status   = LEAST(2, p_status_id), -- 1 (DRAFT) is OK but not more than 2 (TO_VALIDATE) when updating --> moderator should validate once again
            version     = version + 1
        WHERE id_recipe = p_id_recipe
          AND LOWER(email) = LOWER(p_user_email);

        p_updated_count := SQL%ROWCOUNT;

        IF p_updated_count = 0 THEN
            RETURN;
        END IF;

        -- Steps
        DELETE FROM step WHERE id_recipe = p_id_recipe;
        IF p_steps IS NOT NULL AND p_steps.COUNT > 0 THEN
            FORALL i IN 1 .. p_steps.COUNT
                INSERT INTO step (id_recipe, order_number, instruction)
                VALUES (p_id_recipe, p_steps(i).order_number, p_steps(i).instruction);
        END IF;

        -- RecipeProducts
        DELETE FROM recipe_product WHERE id_recipe = p_id_recipe;
        IF p_products IS NOT NULL AND p_products.COUNT > 0 THEN
            FORALL i IN 1 .. p_products.COUNT
                INSERT INTO recipe_product (id_recipe, id_product, quantity, id_unit)
                VALUES (p_id_recipe, p_products(i).id_product, p_products(i).quantity, p_products(i).id_unit);
        END IF;

        -- Tags
        DELETE FROM recipe_tag WHERE id_recipe = p_id_recipe;
        IF p_tags IS NOT NULL AND p_tags.COUNT > 0 THEN
            FORALL i IN 1 .. p_tags.COUNT
                INSERT INTO recipe_tag (id_recipe, id_tag)
                VALUES (p_id_recipe, p_tags(i));
        END IF;

        INSERT INTO audit_log (email, operation_type, target_table, business_key, new_value)
        VALUES (p_user_email,
                'UPDATE',
                'RECIPE',
                TO_CHAR(p_id_recipe),
                'Recipe updated: ' || p_name);
    EXCEPTION
        WHEN OTHERS THEN
            -- TODO call logging system
            RAISE;
    END update_recipe;

    PROCEDURE get_recipe_by_id (
        p_id_recipe      IN  NUMBER,
        p_recipe_cursor  OUT SYS_REFCURSOR,
        p_tags_cursor    OUT SYS_REFCURSOR,
        p_prods_cursor   OUT SYS_REFCURSOR,
        p_steps_cursor   OUT SYS_REFCURSOR
    ) IS
    BEGIN
        -- Recipe
        OPEN p_recipe_cursor FOR
            SELECT
                r.id_recipe, r.name, r.description, r.creation_date,
                r.publication_date, r.views_count, r.photo, r.version,
                s.id_status AS status_id, s.name AS status_name,
                u.email AS user_email
            FROM recipe r
                     JOIN status s ON r.id_status = s.id_status
                     JOIN users u ON r.email = u.email
            WHERE r.id_recipe = p_id_recipe;

        -- Tags
        OPEN p_tags_cursor FOR
            SELECT t.id_tag AS tag_id, t.name AS tag_name
            FROM recipe_tag rt
                     JOIN tag t ON rt.id_tag = t.id_tag
            WHERE rt.id_recipe = p_id_recipe;

        -- RecipeProducts
        OPEN p_prods_cursor FOR
            SELECT
                rp.quantity,
                p.id_product AS product_id, p.name AS product_name,
                su.id_unit AS unit_id, su.unit_reference
            FROM recipe_product rp
                     JOIN product p ON rp.id_product = p.id_product
                     JOIN stock_unit su ON rp.id_unit = su.id_unit
            WHERE rp.id_recipe = p_id_recipe;

        -- Steps
        OPEN p_steps_cursor FOR
            SELECT st.order_number, st.instruction
            FROM step st
            WHERE st.id_recipe = p_id_recipe
            ORDER BY st.order_number ASC;
    EXCEPTION
        WHEN OTHERS THEN
            -- TODO call logging system
            RAISE;
    END get_recipe_by_id;
END pkg_recipes;
/