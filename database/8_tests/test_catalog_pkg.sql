SET SERVEROUTPUT ON;

-- ==========================================================
-- TEST 1 : get_all_products (cas nominal + tri alphabétique)
-- Attendu : 12 produits triés par UPPER(name) ASC
-- ==========================================================
DECLARE
v_cursor     SYS_REFCURSOR;
    v_id         PRODUCT.id_product%TYPE;
    v_name       PRODUCT.name%TYPE;
    v_prev_name  VARCHAR2(150) := NULL;
    v_count      NUMBER := 0;
    v_sort_ok    BOOLEAN := TRUE;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- TEST 1 : PKG_CATALOG.get_all_products ---');

    PKG_CATALOG.get_all_products(p_cursor => v_cursor);

    LOOP
FETCH v_cursor INTO v_id, v_name;
        EXIT WHEN v_cursor%NOTFOUND;

        v_count := v_count + 1;
        IF v_prev_name IS NOT NULL AND UPPER(v_name) < UPPER(v_prev_name) THEN
            v_sort_ok := FALSE;
END IF;
        v_prev_name := v_name;

        DBMS_OUTPUT.PUT_LINE('  [' || v_id || '] ' || v_name);
END LOOP;

    IF v_cursor%ISOPEN THEN
        CLOSE v_cursor;
END IF;

    DBMS_OUTPUT.PUT_LINE('Nombre retourné : ' || v_count || ' (attendu : 12)');
    DBMS_OUTPUT.PUT_LINE('Tri insensible à la casse : ' || CASE WHEN v_sort_ok THEN 'OK' ELSE 'KO' END);
    DBMS_OUTPUT.PUT_LINE('Résultat TEST 1 : ' || CASE WHEN v_count = 12 AND v_sort_ok THEN 'PASS' ELSE 'FAIL' END);

ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        IF v_cursor%ISOPEN THEN CLOSE v_cursor; END IF;
        DBMS_OUTPUT.PUT_LINE('ERREUR TEST 1 : ' || SQLERRM);
ROLLBACK;
END;
/

-- ==========================================================
-- TEST 2 : get_all_tags (cas nominal + tri alphabétique)
-- Attendu : 8 tags triés par UPPER(name) ASC
-- ==========================================================
DECLARE
v_cursor     SYS_REFCURSOR;
    v_id         TAG.id_tag%TYPE;
    v_name       TAG.name%TYPE;
    v_prev_name  VARCHAR2(100) := NULL;
    v_count      NUMBER := 0;
    v_sort_ok    BOOLEAN := TRUE;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- TEST 2 : PKG_CATALOG.get_all_tags ---');

    PKG_CATALOG.get_all_tags(p_cursor => v_cursor);

    LOOP
FETCH v_cursor INTO v_id, v_name;
        EXIT WHEN v_cursor%NOTFOUND;

        v_count := v_count + 1;
        IF v_prev_name IS NOT NULL AND UPPER(v_name) < UPPER(v_prev_name) THEN
            v_sort_ok := FALSE;
END IF;
        v_prev_name := v_name;

        DBMS_OUTPUT.PUT_LINE('  [' || v_id || '] ' || v_name);
END LOOP;

    IF v_cursor%ISOPEN THEN
        CLOSE v_cursor;
END IF;

    DBMS_OUTPUT.PUT_LINE('Nombre retourné : ' || v_count || ' (attendu : 8)');
    DBMS_OUTPUT.PUT_LINE('Tri insensible à la casse : ' || CASE WHEN v_sort_ok THEN 'OK' ELSE 'KO' END);
    DBMS_OUTPUT.PUT_LINE('Résultat TEST 2 : ' || CASE WHEN v_count = 8 AND v_sort_ok THEN 'PASS' ELSE 'FAIL' END);

ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        IF v_cursor%ISOPEN THEN CLOSE v_cursor; END IF;
        DBMS_OUTPUT.PUT_LINE('ERREUR TEST 2 : ' || SQLERRM);
ROLLBACK;
END;
/

-- ==========================================================
-- TEST 3 : get_all_units (cas nominal + tri alphabétique)
-- Attendu : 6 unités triées par UPPER(unit_reference) ASC
-- ==========================================================
DECLARE
v_cursor    SYS_REFCURSOR;
    v_id        STOCK_UNIT.id_unit%TYPE;
    v_ref       STOCK_UNIT.unit_reference%TYPE;
    v_prev_ref  VARCHAR2(50) := NULL;
    v_count     NUMBER := 0;
    v_sort_ok   BOOLEAN := TRUE;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- TEST 3 : PKG_CATALOG.get_all_units ---');

    PKG_CATALOG.get_all_units(p_cursor => v_cursor);

    LOOP
FETCH v_cursor INTO v_id, v_ref;
        EXIT WHEN v_cursor%NOTFOUND;

        v_count := v_count + 1;
        IF v_prev_ref IS NOT NULL AND UPPER(v_ref) < UPPER(v_prev_ref) THEN
            v_sort_ok := FALSE;
END IF;
        v_prev_ref := v_ref;

        DBMS_OUTPUT.PUT_LINE('  [' || v_id || '] ' || v_ref);
END LOOP;

    IF v_cursor%ISOPEN THEN
        CLOSE v_cursor;
END IF;

    DBMS_OUTPUT.PUT_LINE('Nombre retourné : ' || v_count || ' (attendu : 6)');
    DBMS_OUTPUT.PUT_LINE('Tri insensible à la casse : ' || CASE WHEN v_sort_ok THEN 'OK' ELSE 'KO' END);
    DBMS_OUTPUT.PUT_LINE('Résultat TEST 3 : ' || CASE WHEN v_count = 6 AND v_sort_ok THEN 'PASS' ELSE 'FAIL' END);

ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        IF v_cursor%ISOPEN THEN CLOSE v_cursor; END IF;
        DBMS_OUTPUT.PUT_LINE('ERREUR TEST 3 : ' || SQLERRM);
ROLLBACK;
END;
/

-- ==========================================================
-- TEST 4 : Tri insensible à la casse avec donnée en minuscule
-- Attendu : 'abricot' apparaît en 1re position, puis annulé par ROLLBACK
-- ==========================================================
DECLARE
v_cursor  SYS_REFCURSOR;
    v_id      PRODUCT.id_product%TYPE;
    v_name    PRODUCT.name%TYPE;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- TEST 4 : Tri UPPER(name) avec minuscule ---');

INSERT INTO PRODUCT (name) VALUES ('abricot');

PKG_CATALOG.get_all_products(p_cursor => v_cursor);
FETCH v_cursor INTO v_id, v_name;

IF v_cursor%ISOPEN THEN
        CLOSE v_cursor;
END IF;

    DBMS_OUTPUT.PUT_LINE('Premier produit retourné : ' || v_name || ' (attendu : abricot)');
    DBMS_OUTPUT.PUT_LINE('Résultat TEST 4 : ' || CASE WHEN v_name = 'abricot' THEN 'PASS' ELSE 'FAIL' END);

ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        IF v_cursor%ISOPEN THEN CLOSE v_cursor; END IF;
        DBMS_OUTPUT.PUT_LINE('ERREUR TEST 4 : ' || SQLERRM);
ROLLBACK;
END;
/