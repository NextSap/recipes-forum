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

    PROCEDURE add_product (
        p_name       IN  product.name%TYPE,
        p_id_product OUT product.id_product%TYPE
    ) IS
        v_name VARCHAR2(4000) := TRIM(p_name);
    BEGIN
        IF v_name IS NULL THEN
            RAISE_APPLICATION_ERROR(-20100, 'Le nom de l''ingrédient est obligatoire.');
        END IF;

        IF LENGTH(v_name) > 150 THEN
            RAISE_APPLICATION_ERROR(-20101, 'Le nom de l''ingrédient ne peut pas dépasser 150 caractères.');
        END IF;

        -- MIN() returns NULL instead of raising NO_DATA_FOUND / TOO_MANY_ROWS
        SELECT MIN(id_product)
        INTO p_id_product
        FROM product
        WHERE UPPER(name) = UPPER(v_name);

        IF p_id_product IS NULL THEN
            INSERT INTO product (name)
            VALUES (v_name)
            RETURNING id_product INTO p_id_product;
        END IF;
    EXCEPTION
        WHEN DUP_VAL_ON_INDEX THEN
            -- Another user inserted the same name in the meantime
            SELECT MIN(id_product)
            INTO p_id_product
            FROM product
            WHERE UPPER(name) = UPPER(v_name);
        WHEN OTHERS THEN
            -- TODO: call log system
            RAISE;
    END add_product;

END PKG_CATALOG;
/