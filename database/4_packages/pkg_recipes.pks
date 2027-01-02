create or replace PACKAGE pkg_recipes AUTHID DEFINER AS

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
        p_steps_cursor OUT SYS_REFCURSOR,
        p_email IN users.email%type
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

    PROCEDURE update_recipes_status(
        p_recipe_ids        IN  T_ID_TAB,
        p_new_status_id     IN  NUMBER,
        p_moderator_email   IN  VARCHAR2,
        p_motif             IN  VARCHAR2
    );

    FUNCTION get_recipe_tags (
        p_id_recipe IN recipe.id_recipe%TYPE
    ) RETURN VARCHAR2;

    PROCEDURE find_recipes (
        p_keyword IN VARCHAR2 DEFAULT NULL,
        p_ingredients IN t_varchar_tab DEFAULT NULL,
        p_tag_ids IN t_id_tab DEFAULT NULL,
        p_author IN VARCHAR2 DEFAULT NULL,
        p_full_text IN VARCHAR2 DEFAULT NULL,
        p_published_from IN DATE DEFAULT NULL,
        p_status IN VARCHAR2 DEFAULT NULL,
        p_scope IN VARCHAR2 DEFAULT 'PUBLIC',
        p_requester_email IN VARCHAR2 DEFAULT NULL,
        p_sort_by IN VARCHAR2 DEFAULT 'PUBLICATION_DATE',
        p_sort_dir IN VARCHAR2 DEFAULT 'DESC',
        p_page IN NUMBER DEFAULT 1,
        p_recipes OUT SYS_REFCURSOR,
        p_total OUT NUMBER
    );

    PROCEDURE increment_views(
        p_id_recipe IN  recipe.id_recipe%TYPE,
        p_views OUT recipe.views_count%TYPE
    );

    FUNCTION delete_recipe(
        p_id_recipe IN  recipe.id_recipe%TYPE,
        p_email     IN  recipe.email%TYPE
    ) RETURN BOOLEAN;

    PROCEDURE reject_recipes_partial_bulk (
        p_recipe_ids      IN  t_num_tab,
        p_moderator_email IN  VARCHAR2,
        p_motifs          IN  t_varchar_tab,
        p_invalid_prods   IN  t_rejected_item_tab,
        p_invalid_steps   IN  t_rejected_item_tab,
        p_rejected_count  OUT NUMBER
    );
END pkg_recipes;
/