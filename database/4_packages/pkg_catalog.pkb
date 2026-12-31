create or replace PACKAGE BODY PKG_CATALOG AS

    PROCEDURE get_all_products (p_cursor OUT SYS_REFCURSOR) IS
    BEGIN
        OPEN p_cursor FOR
            SELECT id_product, name
            FROM product
            ORDER BY UPPER(name) ASC;
    EXCEPTION
        WHEN OTHERS THEN
            -- TODO: call log system
            RAISE;
    END get_all_products;

    PROCEDURE get_all_tags (p_cursor OUT SYS_REFCURSOR) IS
    BEGIN
        OPEN p_cursor FOR
            SELECT id_tag, name
            FROM tag
            ORDER BY UPPER(name) ASC;
    EXCEPTION
        WHEN OTHERS THEN
            RAISE;
    END get_all_tags;

    PROCEDURE get_all_units (p_cursor OUT SYS_REFCURSOR) IS
    BEGIN
        OPEN p_cursor FOR
            SELECT id_unit, unit_reference
            FROM stock_unit
            ORDER BY UPPER(unit_reference) ASC;
    EXCEPTION
        WHEN OTHERS THEN
            RAISE;
    END get_all_units;

END PKG_CATALOG;
/