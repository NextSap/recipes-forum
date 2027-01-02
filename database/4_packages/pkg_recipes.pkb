create or replace PACKAGE BODY pkg_recipes AS

    c_page_size CONSTANT PLS_INTEGER := 12;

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
        p_page IN NUMBER,
        p_size IN NUMBER,
        p_recipes OUT SYS_REFCURSOR,
        p_total OUT NUMBER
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
                   u.firstname || ' ' || u.lastname                    AS author,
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

        -- TODO check whether p_moderator_email is a modo/admin or not using a User package procedure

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

    PROCEDURE update_recipe(
        p_id_recipe IN NUMBER,
        p_name IN VARCHAR2,
        p_description IN VARCHAR2,
        p_photo IN BLOB,
        p_status_id IN NUMBER,
        p_user_email IN VARCHAR2,
        p_version IN NUMBER,
        p_steps IN T_STEP_TAB,
        p_products IN T_RECIPE_PRODUCT_TAB,
        p_tags IN T_ID_TAB,
        p_updated_count OUT NUMBER
    ) IS
        l_owner_email recipe.email%TYPE;
        l_status_name status.name%TYPE;
        l_db_version  recipe.version%TYPE;
    BEGIN
        IF p_version IS NULL OR p_version < 1 THEN
            RAISE_APPLICATION_ERROR(-20054, 'Version de la recette manquante ou invalide.');
        END IF;

        -- Update recipe
        UPDATE recipe
        SET name        = p_name,
            description = p_description,
            photo       = COALESCE(p_photo, photo),
            id_status   = LEAST(2, p_status_id), -- 1 (DRAFT) is OK but not more than 2 (TO_VALIDATE) when updating --> moderator should validate once again
            version     = version + 1
        WHERE id_recipe = p_id_recipe
          AND LOWER(email) = LOWER(p_user_email)
          AND id_status <> (SELECT id_status FROM status WHERE name = 'ARCHIVED')
          AND version = p_version;

        p_updated_count := SQL%ROWCOUNT;

        IF p_updated_count = 0 THEN
            BEGIN
                SELECT r.email, s.name, r.version
                INTO l_owner_email, l_status_name, l_db_version
                FROM recipe r
                         JOIN status s ON s.id_status = r.id_status
                WHERE r.id_recipe = p_id_recipe;
            EXCEPTION
                WHEN NO_DATA_FOUND THEN
                    RAISE_APPLICATION_ERROR(-20050, 'Recette introuvable.');
            END;

            IF LOWER(l_owner_email) <> LOWER(p_user_email) THEN
                RAISE_APPLICATION_ERROR(-20051, 'Vous n''êtes pas autorisé à modifier cette recette.');
            ELSIF l_status_name = 'ARCHIVED' THEN
                RAISE_APPLICATION_ERROR(-20052, 'Une recette archivée ne peut pas être modifiée.');
            ELSIF l_db_version <> p_version THEN
                RAISE_APPLICATION_ERROR(-20053, 'Cette recette a été modifiée par un autre utilisateur. Rechargez la page avant de réessayer.');
            ELSE
                RAISE_APPLICATION_ERROR(-20053, 'Conflit lors de la modification de la recette. Rechargez la page.');
            END IF;
        END IF;

        -- Steps
        DELETE FROM step WHERE id_recipe = p_id_recipe;
        IF p_steps IS NOT NULL AND p_steps.COUNT > 0 THEN
            FORALL i IN 1 .. p_steps.COUNT
                INSERT INTO step (id_recipe, order_number, instruction)
                VALUES (p_id_recipe, p_steps(i).order_number, p_steps(i).instruction);
        END IF;

        -- RecipeProducts
        DELETE FROM recipe_product WHERE id_recipe = p_id_recipe;
        IF p_products IS NOT NULL AND p_products.COUNT > 0 THEN
            FORALL i IN 1 .. p_products.COUNT
                INSERT INTO recipe_product (id_recipe, id_product, quantity, id_unit)
                VALUES (p_id_recipe, p_products(i).id_product, p_products(i).quantity, p_products(i).id_unit);
        END IF;

        -- Tags
        DELETE FROM recipe_tag WHERE id_recipe = p_id_recipe;
        IF p_tags IS NOT NULL AND p_tags.COUNT > 0 THEN
            FORALL i IN 1 .. p_tags.COUNT
                INSERT INTO recipe_tag (id_recipe, id_tag)
                VALUES (p_id_recipe, p_tags(i));
        END IF;

        INSERT INTO audit_log (email, operation_type, target_table, business_key, new_value)
        VALUES (p_user_email,
                'UPDATE',
                'RECIPE',
                TO_CHAR(p_id_recipe),
                'Recipe updated: ' || p_name);
    EXCEPTION
        WHEN OTHERS THEN
            -- TODO call logging system
            RAISE;
    END update_recipe;

    PROCEDURE get_recipe_by_id (
        p_id_recipe      IN  NUMBER,
        p_recipe_cursor  OUT SYS_REFCURSOR,
        p_tags_cursor    OUT SYS_REFCURSOR,
        p_prods_cursor   OUT SYS_REFCURSOR,
        p_steps_cursor   OUT SYS_REFCURSOR
    ) IS
    BEGIN
        -- Recipe
        OPEN p_recipe_cursor FOR
            SELECT
                r.id_recipe, r.name, r.description, r.creation_date,
                r.publication_date, r.views_count, r.photo, r.version,
                u.FIRSTNAME AS user_firstname, u.LASTNAME AS user_lastname,
                s.id_status AS status_id, s.name AS status_name,
                u.email AS user_email
            FROM recipe r
                     JOIN status s ON r.id_status = s.id_status
                     JOIN users u ON r.email = u.email
            WHERE r.id_recipe = p_id_recipe;

        -- Tags
        OPEN p_tags_cursor FOR
            SELECT t.id_tag AS tag_id, t.name AS tag_name
            FROM recipe_tag rt
                     JOIN tag t ON rt.id_tag = t.id_tag
            WHERE rt.id_recipe = p_id_recipe;

        -- RecipeProducts
        OPEN p_prods_cursor FOR
            SELECT
                rp.quantity,
                p.id_product AS product_id, p.name AS product_name,
                su.id_unit AS unit_id, su.unit_reference
            FROM recipe_product rp
                     JOIN product p ON rp.id_product = p.id_product
                     JOIN stock_unit su ON rp.id_unit = su.id_unit
            WHERE rp.id_recipe = p_id_recipe;

        -- Steps
        OPEN p_steps_cursor FOR
            SELECT st.order_number, st.instruction
            FROM step st
            WHERE st.id_recipe = p_id_recipe
            ORDER BY st.order_number ASC;
    EXCEPTION
        WHEN OTHERS THEN
            -- TODO call logging system
            RAISE;
    END get_recipe_by_id;

    PROCEDURE bind_search_params (
        p_cur IN INTEGER,
        p_keyword IN VARCHAR2,
        p_ingredients IN t_varchar_tab,
        p_tag_ids IN t_id_tab,
        p_author IN VARCHAR2,
        p_full_text IN VARCHAR2,
        p_published_from IN DATE,
        p_status IN VARCHAR2,
        p_scope IN VARCHAR2,
        p_requester_email IN VARCHAR2
    ) IS
    BEGIN
        IF p_scope = 'MINE' THEN
            DBMS_SQL.BIND_VARIABLE(p_cur, ':b_owner_email', UPPER(TRIM(p_requester_email)));
        END IF;

        IF p_scope IN ('MINE', 'STAFF') AND p_status IS NOT NULL THEN
            DBMS_SQL.BIND_VARIABLE(p_cur, ':b_status', p_status);
        END IF;

        IF p_scope = 'STAFF' AND p_status = 'TO_VALIDATE' THEN
            DBMS_SQL.BIND_VARIABLE(p_cur, ':b_staff_email', UPPER(TRIM(p_requester_email)));
        END IF;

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

        IF p_scope <> 'MINE' AND TRIM(p_author) IS NOT NULL THEN
            DBMS_SQL.BIND_VARIABLE(p_cur, ':b_author', '%' || TRIM(p_author) || '%');
        END IF;

        IF TRIM(p_full_text) IS NOT NULL THEN
            DBMS_SQL.BIND_VARIABLE(p_cur, ':b_full_text', '%' || TRIM(p_full_text) || '%');
        END IF;

        IF p_published_from IS NOT NULL THEN
            DBMS_SQL.BIND_VARIABLE(p_cur, ':b_pub_from', TRUNC(p_published_from));
        END IF;
    END bind_search_params;

    FUNCTION get_recipe_tags (
        p_id_recipe IN recipe.id_recipe%TYPE
    ) RETURN VARCHAR2 IS
        l_tags VARCHAR2(4000);
    BEGIN
        SELECT LISTAGG(t.name, ',') WITHIN GROUP (ORDER BY t.name)
        INTO l_tags
        FROM recipe_tag rt
                 JOIN tag t ON t.id_tag = rt.id_tag
        WHERE rt.id_recipe = p_id_recipe;

        RETURN l_tags;
    END get_recipe_tags;

    PROCEDURE find_recipes (
        p_keyword IN  VARCHAR2 DEFAULT NULL,
        p_ingredients IN t_varchar_tab DEFAULT NULL,
        p_tag_ids IN t_id_tab DEFAULT NULL,
        p_author IN  VARCHAR2 DEFAULT NULL,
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
    ) IS
        l_from_where VARCHAR2(6000);
        l_count_query VARCHAR2(6000);
        l_data_query VARCHAR2(6000);
        l_tag_in VARCHAR2(1000);

        l_order_col VARCHAR2(80);
        l_order_dir VARCHAR2(20);

        l_scope VARCHAR2(20) := NVL(UPPER(TRIM(p_scope)), 'PUBLIC');
        l_status VARCHAR2(30) := UPPER(TRIM(p_status));

        l_page PLS_INTEGER;
        l_offset PLS_INTEGER;
        l_total NUMBER := 0;

        l_count_cur INTEGER;
        l_data_cur INTEGER;
        l_useless INTEGER;
    BEGIN
        -- Vérifier si page est pas négatif, null ou à virgule
        IF p_page IS NOT NULL AND (p_page < 1 OR p_page != TRUNC(p_page)) THEN
            RAISE_APPLICATION_ERROR(-20001, 'Numéro de page invalide.');
        END IF;
        l_page := NVL(p_page, 1);
        -- De combien de record, la requête peut sauter (pagination)
        l_offset := (l_page - 1) * c_page_size;

        IF l_scope NOT IN ('PUBLIC', 'MINE', 'STAFF') THEN
            RAISE_APPLICATION_ERROR(-20045, 'Portée de recherche non autorisée.');
        END IF;

        CASE NVL(UPPER(TRIM(p_sort_by)), 'PUBLICATION_DATE')
            WHEN 'PUBLICATION_DATE' THEN l_order_col := 'r.publication_date';
            WHEN 'CREATION_DATE' THEN l_order_col := 'r.creation_date';
            WHEN 'TITLE' THEN l_order_col := 'r.name';
            WHEN 'AUTHOR' THEN l_order_col := 'u.lastname';
            WHEN 'VIEWS' THEN l_order_col := 'r.views_count';
            ELSE
                RAISE_APPLICATION_ERROR(-20041, 'Colonne de tri non autorisée.');
            END CASE;

        l_order_col := DBMS_ASSERT.QUALIFIED_SQL_NAME(l_order_col);

        CASE NVL(UPPER(TRIM(p_sort_dir)), 'DESC')
            WHEN 'ASC'  THEN l_order_dir := ' ASC NULLS LAST';
            WHEN 'DESC' THEN l_order_dir := ' DESC NULLS LAST';
            ELSE
                RAISE_APPLICATION_ERROR(-20042, 'Sens de tri non autorisé.');
            END CASE;

        l_from_where := ' FROM RECIPE r'
            || ' JOIN STATUS s ON s.id_status = r.id_status'
            || ' JOIN USERS u  ON u.email = r.email';

        CASE l_scope
            WHEN 'PUBLIC' THEN
                IF l_status IS NOT NULL AND l_status <> 'PUBLISHED' THEN
                    RAISE_APPLICATION_ERROR(-20043, 'Accès refusé aux recettes non publiées.');
                END IF;
                -- Si c'est un utilisateur connecté ou un visiteur, il ne voit que les publiées
                l_from_where := l_from_where || ' WHERE s.name = ''PUBLISHED''';

            WHEN 'MINE' THEN
                pkg_user.assert_user_exists(p_requester_email);
                -- Si c'est un utilisateur connecté, il peut ne voit que ses propres recettes avec un statut précisé
                l_from_where := l_from_where || ' WHERE UPPER(r.email) = UPPER(:b_owner_email)';

                IF l_status IS NOT NULL THEN
                    IF l_status NOT IN ('DRAFT', 'TO_VALIDATE', 'PUBLISHED', 'REJECTED', 'ARCHIVED') THEN
                        RAISE_APPLICATION_ERROR(-20044, 'Statut de filtre non autorisé.');
                    END IF;
                    l_from_where := l_from_where || ' AND s.name = :b_status';
                END IF;

            WHEN 'STAFF' THEN
                pkg_user.assert_staff(p_requester_email);

                IF l_status IS NOT NULL THEN
                    IF l_status NOT IN ('TO_VALIDATE', 'PUBLISHED', 'REJECTED', 'ARCHIVED') THEN
                        RAISE_APPLICATION_ERROR(-20044, 'Statut de filtre non autorisé pour le staff.');
                    END IF;
                    -- Si c'est un modo ou un admin, il peut voir tous les statut sauf les brouillons
                    l_from_where := l_from_where || ' WHERE s.name = :b_status';

                    -- Si c'est un modo ou un admin, et qu'il veut voir les recettes à valider, il ne voit pas les siennes
                    IF l_status = 'TO_VALIDATE' THEN
                        l_from_where := l_from_where || ' AND UPPER(r.email) <> UPPER(:b_staff_email)';
                    END IF;
                ELSE
                    -- Si c'est un modo ou un admin mais qu'aucun statut particulier n'est précisé, il peut voir tout sauf les brouillons
                    l_from_where := l_from_where || ' WHERE s.name <> ''DRAFT''';
                END IF;
            END CASE;

        -- Pour le nom de la recette
        IF TRIM(p_keyword) IS NOT NULL THEN
            l_from_where := l_from_where || ' AND UPPER(r.name) LIKE UPPER(:b_keyword)';
        END IF;

        IF p_ingredients IS NOT NULL AND p_ingredients.COUNT > 0 THEN
            FOR i IN 1 .. p_ingredients.COUNT LOOP
                    IF TRIM(p_ingredients(i)) IS NOT NULL THEN
                        l_from_where := l_from_where
                            || ' AND EXISTS (SELECT 1 FROM RECIPE_PRODUCT rp'
                            || ' JOIN PRODUCT p ON p.id_product = rp.id_product'
                            || ' WHERE rp.id_recipe = r.id_recipe'
                            || ' AND UPPER(p.name) LIKE UPPER(:b_ing_' || i || '))';
                    END IF;
                END LOOP;
        END IF;

        IF p_tag_ids IS NOT NULL AND p_tag_ids.COUNT > 0 THEN
            l_tag_in := NULL;
            FOR i IN 1 .. p_tag_ids.COUNT LOOP
                    IF p_tag_ids(i) IS NOT NULL THEN
                        IF l_tag_in IS NOT NULL THEN
                            l_tag_in := l_tag_in || ', ';
                        END IF;
                        l_tag_in := l_tag_in || ':b_tag_' || i;
                    END IF;
                END LOOP;

            IF l_tag_in IS NOT NULL THEN
                l_from_where := l_from_where
                    || ' AND EXISTS (SELECT 1 FROM RECIPE_TAG rt'
                    || ' WHERE rt.id_recipe = r.id_recipe'
                    || ' AND rt.id_tag IN (' || l_tag_in || '))';
            END IF;
        END IF;

        -- Si l'utilisateur connecté est sur un autre onglet que 'Mes recettes', on peut rechercher l'auteur (email ou nom)
        IF l_scope <> 'MINE' AND TRIM(p_author) IS NOT NULL THEN
            l_from_where := l_from_where
                || ' AND (UPPER(u.firstname || '' '' || u.lastname) LIKE UPPER(:b_author)'
                || ' OR UPPER(u.email) LIKE UPPER(:b_author))';
        END IF;

        IF TRIM(p_full_text) IS NOT NULL THEN
            l_from_where := l_from_where
                || ' AND (UPPER(r.description) LIKE UPPER(:b_full_text)'
                || ' OR EXISTS (SELECT 1 FROM STEP st'
                || ' WHERE st.id_recipe = r.id_recipe'
                || ' AND UPPER(st.instruction) LIKE UPPER(:b_full_text)))';
        END IF;

        IF p_published_from IS NOT NULL THEN
            l_from_where := l_from_where || ' AND r.publication_date >= :b_pub_from';
        END IF;

        -- 'Combien de recettes répondent au filtres avant la recipePage ?'
        l_count_query := 'SELECT COUNT(r.id_recipe)' || l_from_where;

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
                p_published_from => p_published_from,
                p_status => l_status,
                p_scope => l_scope,
                p_requester_email => p_requester_email
        );

        -- Associe le type de retour du SELECT (colonne 1) à la variable p_total
        DBMS_SQL.DEFINE_COLUMN(l_count_cur, 1, l_total);
        -- Variable qu'on utilisera pas, c'est juste pour exécuter la fonction
        l_useless := DBMS_SQL.EXECUTE(l_count_cur);
        IF DBMS_SQL.FETCH_ROWS(l_count_cur) > 0 THEN
            -- Récupère la valeur du retour et le stocke dans p_total
            DBMS_SQL.COLUMN_VALUE(l_count_cur, 1, l_total);
        ELSE
            l_total := 0;
        END IF;
        DBMS_SQL.CLOSE_CURSOR(l_count_cur);
        l_count_cur := NULL;

        -- Requête pour récupérer toutes les recettes et afficher certaines de leurs infos dans des 'cards'
        l_data_query := 'SELECT r.id_recipe,'
            || ' r.name,'
            || ' r.version,'
            || ' r.photo,'
            || ' u.email as author_email,'
            || ' u.firstname,'
            || ' u.lastname,'
            || ' s.name AS status,'
            || ' r.views_count,'
            || ' r.creation_date,'
            || ' r.publication_date,'
            || ' pkg_recipes.get_recipe_tags(r.id_recipe) AS tags'
            || l_from_where
            || ' ORDER BY ' || l_order_col || l_order_dir || ', r.id_recipe DESC'
            || ' OFFSET :b_offset ROWS FETCH NEXT :b_limit ROWS ONLY';

        l_data_cur := DBMS_SQL.OPEN_CURSOR;
        DBMS_SQL.PARSE(l_data_cur, l_data_query, DBMS_SQL.NATIVE);

        bind_search_params(
                p_cur => l_data_cur,
                p_keyword => p_keyword,
                p_ingredients => p_ingredients,
                p_tag_ids => p_tag_ids,
                p_author => p_author,
                p_full_text => p_full_text,
                p_published_from => p_published_from,
                p_status => l_status,
                p_scope => l_scope,
                p_requester_email => p_requester_email
        );

        DBMS_SQL.BIND_VARIABLE(l_data_cur, ':b_offset', l_offset);
        DBMS_SQL.BIND_VARIABLE(l_data_cur, ':b_limit', c_page_size);

        l_useless := DBMS_SQL.EXECUTE(l_data_cur);
        p_recipes := DBMS_SQL.TO_REFCURSOR(l_data_cur);
        l_data_cur := NULL;

        p_total := l_total;

    EXCEPTION
        -- Le système d'excption sera implémenté plus tard
        WHEN OTHERS THEN
            IF l_count_cur IS NOT NULL AND DBMS_SQL.IS_OPEN(l_count_cur) THEN
                DBMS_SQL.CLOSE_CURSOR(l_count_cur);
                l_count_cur := NULL;
            END IF;
            IF l_data_cur IS NOT NULL AND DBMS_SQL.IS_OPEN(l_data_cur) THEN
                DBMS_SQL.CLOSE_CURSOR(l_data_cur);
                l_data_cur := NULL;
            END IF;
            RAISE;
    END find_recipes;

    PROCEDURE increment_views(
        p_id_recipe IN  recipe.id_recipe%TYPE,
        p_views     OUT recipe.views_count%TYPE
    ) IS
    BEGIN
        UPDATE recipe r
        SET r.views_count = r.views_count + 1,
            r.last_viewed_date = SYSDATE
        WHERE r.id_recipe = p_id_recipe
          AND r.id_status = (SELECT s.id_status FROM status s WHERE s.name = 'PUBLISHED')
        RETURNING r.views_count INTO p_views;

        IF SQL%ROWCOUNT = 0 THEN
            p_views := NULL;
        END IF;
    EXCEPTION
        WHEN OTHERS THEN
            -- TODO call logging system
            RAISE;
    END increment_views;

    FUNCTION delete_recipe(
        p_id_recipe IN recipe.id_recipe%TYPE,
        p_email     IN recipe.email%TYPE,
        p_version   IN recipe.version%TYPE
    ) RETURN BOOLEAN IS
        l_recipe_name recipe.name%TYPE;
        l_owner_email recipe.email%TYPE;
        l_status_name status.name%TYPE;
        l_db_version recipe.version%TYPE;
    BEGIN
        IF p_version IS NULL OR p_version < 1 THEN
            RAISE_APPLICATION_ERROR(-20054, 'Version de la recette manquante ou invalide.');
        END IF;

        DELETE FROM recipe
        WHERE id_recipe = p_id_recipe
          AND LOWER(email) = LOWER(p_email)
          AND id_status <> (SELECT id_status FROM status WHERE name = 'ARCHIVED')
          AND version = p_version
        RETURNING name INTO l_recipe_name;

        IF SQL%ROWCOUNT = 0 THEN
            BEGIN
                SELECT r.email, s.name, r.version
                INTO l_owner_email, l_status_name, l_db_version
                FROM recipe r
                         JOIN status s ON s.id_status = r.id_status
                WHERE r.id_recipe = p_id_recipe;
            EXCEPTION
                WHEN NO_DATA_FOUND THEN
                    RAISE_APPLICATION_ERROR(-20050, 'Recette introuvable.');
            END;

            IF LOWER(l_owner_email) <> LOWER(p_email) THEN
                RAISE_APPLICATION_ERROR(-20051, 'Vous n''êtes pas autorisé à supprimer cette recette.');
            ELSIF l_status_name = 'ARCHIVED' THEN
                RAISE_APPLICATION_ERROR(-20052, 'Une recette archivée ne peut pas être supprimée.');
            ELSIF l_db_version <> p_version THEN
                RAISE_APPLICATION_ERROR(-20053, 'Cette recette a été modifiée par un autre utilisateur. Rechargez la page avant de la supprimer.');
            ELSE
                RAISE_APPLICATION_ERROR(-20053, 'Conflit lors de la suppression de la recette. Rechargez la page.');
            END IF;
        END IF;

        INSERT INTO audit_log (email, operation_type, target_table, business_key, new_value)
        VALUES (p_email,
                'DELETE',
                'RECIPE',
                TO_CHAR(p_id_recipe),
                'Recipe deleted: ' || SUBSTR(l_recipe_name, 1, 150));

        RETURN TRUE;
    EXCEPTION
        WHEN OTHERS THEN
            -- TODO call logging system
            RAISE;
    END delete_recipe;

END pkg_recipes;
/