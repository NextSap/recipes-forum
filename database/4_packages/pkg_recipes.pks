CREATE OR REPLACE PACKAGE pkg_recipes AS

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
    );

    PROCEDURE get_published_recipes(
        p_page IN NUMBER,
        p_size IN NUMBER,
        p_recipes OUT SYS_REFCURSOR,
        p_total OUT NUMBER
    );

    PROCEDURE get_recipes_by_status(
        p_status_id IN NUMBER,
        p_recipes_cursor OUT SYS_REFCURSOR,
        p_tags_cursor OUT SYS_REFCURSOR,
        p_prods_cursor OUT SYS_REFCURSOR,
        p_steps_cursor OUT SYS_REFCURSOR
    );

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
    );

    PROCEDURE get_recipe_by_id(
        p_id_recipe      IN  NUMBER,
        p_recipe_cursor  OUT SYS_REFCURSOR,
        p_tags_cursor    OUT SYS_REFCURSOR,
        p_prods_cursor   OUT SYS_REFCURSOR,
        p_steps_cursor   OUT SYS_REFCURSOR
    );

END pkg_recipes;
/