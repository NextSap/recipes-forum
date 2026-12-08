CREATE OR REPLACE PACKAGE BODY pkg_recipes AS

    PROCEDURE add_recipe(
        p_name IN recipe.name%TYPE,
        p_description IN recipe.description%TYPE,
        p_publication_date IN recipe.publication_date%TYPE DEFAULT NULL,
        p_photo IN recipe.photo%TYPE DEFAULT NULL,
        p_id_status IN recipe.id_status%TYPE DEFAULT 1,
        p_email IN recipe.email%TYPE,
        p_steps IN t_step_tab,
        p_recipe_products IN t_recipe_product_tab,
        p_tags IN t_id_tab,
        p_id_recipe OUT recipe.id_recipe%TYPE
    ) IS
    BEGIN
        INSERT INTO recipe (name, description, publication_date, photo, id_status, email)
        VALUES (p_name, p_description, p_publication_date, p_photo, p_id_status, p_email)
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

END pkg_recipes;
/