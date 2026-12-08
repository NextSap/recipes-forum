CREATE OR REPLACE PACKAGE pkg_recipes AS

    PROCEDURE add_recipe(
        p_name              IN recipe.name%TYPE,
        p_description       IN recipe.description%TYPE,
        p_publication_date  IN recipe.publication_date%TYPE DEFAULT NULL,
        p_photo             IN recipe.photo%TYPE DEFAULT NULL,
        p_id_status         IN recipe.id_status%TYPE DEFAULT 1,
        p_email             IN recipe.email%TYPE,
        p_steps             IN t_step_tab,
        p_recipe_products   IN t_recipe_product_tab,
        p_tags              IN t_id_tab,
        p_id_recipe         OUT recipe.id_recipe%TYPE
    );

END pkg_recipes;
/