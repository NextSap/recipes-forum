create or replace PACKAGE BODY pkg_recipes AS

    c_page_size CONSTANT PLS_INTEGER := 10;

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

    PROCEDURE bind_search_params (
        p_cur IN INTEGER,
        p_keyword IN VARCHAR2,
        p_ingredients IN t_varchar_tab,
        p_tag_ids IN t_id_tab,
        p_author IN VARCHAR2,
        p_full_text IN VARCHAR2,
        p_published_from IN DATE) IS
    BEGIN
        IF TRIM(p_keyword) IS NOT NULL THEN
            DBMS_SQL.BIND_VARIABLE(p_cur, ':b_keyword', '%' || TRIM(p_keyword) || '%');
        END IF;

        IF p_ingredients IS NOT NULL AND p_ingredients.COUNT > 0 THEN
            FOR i IN 1 .. p_ingredients.COUNT LOOP
                    IF TRIM(p_ingredients(i)) IS NOT NULL THEN
                        DBMS_SQL.BIND_VARIABLE(p_cur, ':b_ing_' || i, '%' || TRIM(p_ingredients(i)) || '%');
                    END IF;
                END LOOP;
        END IF;

        IF p_tag_ids IS NOT NULL AND p_tag_ids.COUNT > 0 THEN
            FOR i IN 1 .. p_tag_ids.COUNT LOOP
                    IF p_tag_ids(i) IS NOT NULL THEN
                        DBMS_SQL.BIND_VARIABLE(p_cur, ':b_tag_' || i, p_tag_ids(i));
                    END IF;
                END LOOP;
        END IF;

        IF TRIM(p_author) IS NOT NULL THEN
            DBMS_SQL.BIND_VARIABLE(p_cur, ':b_author', '%' || TRIM(p_author) || '%');
        END IF;

        IF TRIM(p_full_text) IS NOT NULL THEN
            DBMS_SQL.BIND_VARIABLE(p_cur, ':b_full_text', '%' || TRIM(p_full_text) || '%');
            DBMS_SQL.BIND_VARIABLE(p_cur, ':b_full_text2', '%' || TRIM(p_full_text) || '%');
        END IF;

        IF p_published_from IS NOT NULL THEN
            DBMS_SQL.BIND_VARIABLE(p_cur, ':b_pub_from', TRUNC(p_published_from));
        END IF;
    END bind_search_params;


    PROCEDURE search_recipes (
        p_keyword IN  VARCHAR2 DEFAULT NULL,
        p_ingredients IN t_varchar_tab DEFAULT NULL,
        p_tag_ids IN t_id_tab DEFAULT NULL,
        p_author IN  VARCHAR2 DEFAULT NULL,
        p_full_text IN VARCHAR2 DEFAULT NULL,
        p_published_from IN DATE DEFAULT NULL,
        p_sort_by IN VARCHAR2 DEFAULT 'DATE',
        p_sort_dir IN VARCHAR2 DEFAULT 'DESC',
        p_page IN NUMBER DEFAULT 1,
        p_recipes OUT SYS_REFCURSOR,
        p_total OUT NUMBER
    ) IS
        l_from_clause  VARCHAR2(1000);
        l_where_clause VARCHAR2(16000);
        l_count_query VARCHAR2(32767);
        l_data_query VARCHAR2(32767);
        l_order_col VARCHAR2(80);
        l_order_dir VARCHAR2(20);

        l_page            PLS_INTEGER := NVL(p_page, 1);
        l_offset          PLS_INTEGER;

        l_count_cur         INTEGER;
        l_data_cur        INTEGER;
        l_dummy      INTEGER;
    BEGIN
        IF l_page < 1 THEN
            RAISE_APPLICATION_ERROR(-20001, 'Numéro de page invalide.');
        END IF;
        l_offset := (l_page - 1) * c_page_size;

        CASE UPPER(TRIM(NVL(p_sort_by, 'DATE')))
            WHEN 'DATE' THEN l_order_col := 'r.publication_date';
            WHEN 'TITLE' THEN l_order_col := 'r.name';
            WHEN 'AUTHOR' THEN l_order_col := 'u.lastname';
            WHEN 'VIEWS' THEN l_order_col := 'r.views_count';
            ELSE
                RAISE_APPLICATION_ERROR(-20041, 'Colonne de tri non autorisée.');
            END CASE;

        l_order_col := DBMS_ASSERT.QUALIFIED_SQL_NAME(l_order_col);

        CASE UPPER(TRIM(NVL(p_sort_dir, 'DESC')))
            WHEN 'ASC'  THEN l_order_dir := ' ASC NULLS LAST';
            WHEN 'DESC' THEN l_order_dir := ' DESC NULLS LAST';
            ELSE
                RAISE_APPLICATION_ERROR(-20042, 'Sens de tri non autorisé.');
            END CASE;

        l_from_clause := ' FROM RECIPE r'
            || ' JOIN STATUS s ON s.id_status = r.id_status'
            || ' JOIN USERS u  ON u.email = r.email';

        l_where_clause := ' WHERE s.name = ''PUBLISHED''';

        -- Pour le nom de la recette
        IF TRIM(p_keyword) IS NOT NULL THEN
            l_where_clause := l_where_clause || ' AND UPPER(r.name) LIKE UPPER(:b_keyword)';
        END IF;

        IF p_ingredients IS NOT NULL AND p_ingredients.COUNT > 0 THEN
            FOR i IN 1 .. p_ingredients.COUNT LOOP
                    IF TRIM(p_ingredients(i)) IS NOT NULL THEN
                        l_where_clause := l_where_clause
                            || ' AND EXISTS (SELECT 1 FROM RECIPE_PRODUCT rp'
                            || ' JOIN PRODUCT p ON p.id_product = rp.id_product'
                            || ' WHERE rp.id_recipe = r.id_recipe'
                            || ' AND UPPER(p.name) LIKE UPPER(:b_ing_' || i || '))';
                    END IF;
                END LOOP;
        END IF;

        IF p_tag_ids IS NOT NULL AND p_tag_ids.COUNT > 0 THEN
            FOR i IN 1 .. p_tag_ids.COUNT LOOP
                    IF p_tag_ids(i) IS NOT NULL THEN
                        l_where_clause := l_where_clause
                            || ' AND EXISTS (SELECT 1 FROM RECIPE_TAG rt2'
                            || ' WHERE rt2.id_recipe = r.id_recipe'
                            || ' AND rt2.id_tag = :b_tag_' || i || ')';
                    END IF;
                END LOOP;
        END IF;

        IF TRIM(p_author) IS NOT NULL THEN
            l_where_clause := l_where_clause
                || ' AND (UPPER(u.firstname || '' '' || u.lastname) LIKE UPPER(:b_author)'
                || ' OR UPPER(u.email) LIKE UPPER(:b_author))';
        END IF;

        IF TRIM(p_full_text) IS NOT NULL THEN
            l_where_clause := l_where_clause
                || ' AND (UPPER(r.description) LIKE UPPER(:b_full_text)'
                || ' OR EXISTS (SELECT 1 FROM STEP st'
                || ' WHERE st.id_recipe = r.id_recipe'
                || ' AND UPPER(st.instruction) LIKE UPPER(:b_full_text2)))';
        END IF;

        IF p_published_from IS NOT NULL THEN
            l_where_clause := l_where_clause || ' AND r.publication_date >= :b_pub_from';
        END IF;

        -- 'Combien de recettes répondent au filtres avant la pagination ?'
        l_count_query := 'SELECT COUNT(DISTINCT r.id_recipe)' || l_from_clause || l_where_clause;

        -- Création du curseur qui va s'associer à la requête dynamique construite
        l_count_cur := DBMS_SQL.OPEN_CURSOR;
        DBMS_SQL.PARSE(l_count_cur, l_count_query, DBMS_SQL.NATIVE);

        bind_search_params(
                p_cur => l_count_cur,
                p_keyword => p_keyword,
                p_ingredients => p_ingredients,
                p_tag_ids => p_tag_ids,
                p_author => p_author,
                p_full_text => p_full_text,
                p_published_from => p_published_from
        );

        -- Associe le type de retour du SELECT (colonne 1) à la variable p_total
        DBMS_SQL.DEFINE_COLUMN(l_count_cur, 1, p_total);
        -- Retourne normalement un entier mais pas besoin donc appelé comme ça
        l_dummy := DBMS_SQL.EXECUTE(l_count_cur);
        IF DBMS_SQL.FETCH_ROWS(l_count_cur) > 0 THEN
            -- Récupère la valeur du retour et le stocke dans p_total
            DBMS_SQL.COLUMN_VALUE(l_count_cur, 1, p_total);
        ELSE
            p_total := 0;
        END IF;
        DBMS_SQL.CLOSE_CURSOR(l_count_cur);

        -- Requête pour récupérer toutes les recettes et afficher certaines de leurs infos dans des 'cards'
        l_data_query := 'SELECT r.id_recipe,'
            || ' r.name,'
            || ' u.firstname || '' '' || u.lastname AS author,'
            || ' r.views_count,'
            || ' r.publication_date,'
            || ' LISTAGG(t.name, '','') WITHIN GROUP (ORDER BY t.name) AS tags'
            || l_from_clause
            || ' LEFT JOIN RECIPE_TAG rt ON rt.id_recipe = r.id_recipe'
            || ' LEFT JOIN TAG t ON t.id_tag = rt.id_tag'
            || l_where_clause
            || ' GROUP BY r.id_recipe, r.name, u.firstname, u.lastname,'
            || ' r.views_count, r.publication_date'
            || ' ORDER BY ' || l_order_col || l_order_dir || ', r.id_recipe DESC'
            || ' OFFSET :b_offset ROWS FETCH NEXT :b_limit ROWS ONLY';

        l_data_cur := DBMS_SQL.OPEN_CURSOR;
        DBMS_SQL.PARSE(l_data_cur, l_data_query, DBMS_SQL.NATIVE);

        bind_search_params(
                p_cur             => l_data_cur,
                p_keyword         => p_keyword,
                p_ingredients     => p_ingredients,
                p_tag_ids         => p_tag_ids,
                p_author          => p_author,
                p_full_text       => p_full_text,
                p_published_from  => p_published_from
        );

        DBMS_SQL.BIND_VARIABLE(l_data_cur, ':b_offset', l_offset);
        DBMS_SQL.BIND_VARIABLE(l_data_cur, ':b_limit', c_page_size);

        l_dummy := DBMS_SQL.EXECUTE(l_data_cur);
        p_recipes := DBMS_SQL.TO_REFCURSOR(l_data_cur);

    EXCEPTION
        -- Le système d'excption sera implémenté plus tard
        WHEN OTHERS THEN
            IF DBMS_SQL.IS_OPEN(l_count_cur) THEN
                DBMS_SQL.CLOSE_CURSOR(l_count_cur);
            END IF;
            IF DBMS_SQL.IS_OPEN(l_data_cur) THEN
                DBMS_SQL.CLOSE_CURSOR(l_data_cur);
            END IF;
            RAISE;
    END search_recipes;

END pkg_recipes;
/