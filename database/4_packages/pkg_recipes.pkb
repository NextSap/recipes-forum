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
        p_page     IN  NUMBER,
        p_size     IN  NUMBER,
        p_recipes  OUT SYS_REFCURSOR,
        p_total    OUT NUMBER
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
                   u.firstname || ' ' || u.lastname AS author,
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

    PROCEDURE update_recipes_status (
        p_recipe_ids        IN  T_ID_TAB,
        p_new_status_id     IN  NUMBER,
        p_moderator_email   IN  VARCHAR2
    ) IS
    BEGIN
        IF p_recipe_ids IS NULL OR p_recipe_ids.COUNT = 0 THEN
            RAISE_APPLICATION_ERROR(-20002, 'Aucune recette à mettre à jour');
        END IF;

        FORALL i IN 1 .. p_recipe_ids.COUNT
            UPDATE recipe
            SET id_status = p_new_status_id,
                publication_date = CASE WHEN p_new_status_id = 3 THEN SYSDATE ELSE publication_date END
            WHERE id_recipe = p_recipe_ids(i)
              AND LOWER(email) <> LOWER(p_moderator_email); -- TODO raise exception if email == p_admin_email ?
    EXCEPTION
        WHEN OTHERS THEN
            -- TODO call logging system
            RAISE;
    END update_recipes_status;

END pkg_recipes;
/