create or replace PACKAGE PKG_CATALOG AUTHID DEFINER AS
    PROCEDURE get_all_products (p_cursor OUT SYS_REFCURSOR);
    PROCEDURE get_all_tags (p_cursor OUT SYS_REFCURSOR);
    PROCEDURE get_all_units (p_cursor OUT SYS_REFCURSOR);

    -- Adds a product if it does not exist yet (case-insensitive) and returns its id.
    -- If a product with the same name already exists, its id is returned instead.
    PROCEDURE add_product (
        p_name       IN  product.name%TYPE,
        p_id_product OUT product.id_product%TYPE
    );
END PKG_CATALOG;
/