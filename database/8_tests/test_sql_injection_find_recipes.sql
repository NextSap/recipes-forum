SET SERVEROUTPUT ON;

DECLARE
    v_cursor SYS_REFCURSOR;
    v_total  NUMBER;
    v_passed PLS_INTEGER := 0;
    v_failed PLS_INTEGER := 0;

    PROCEDURE assert_true(p_name VARCHAR2, p_cond BOOLEAN, p_detail VARCHAR2 DEFAULT NULL) IS
    BEGIN
        IF p_cond THEN
            DBMS_OUTPUT.PUT_LINE('[PASSED]   ' || p_name);
            v_passed := v_passed + 1;
        ELSE
            DBMS_OUTPUT.PUT_LINE('[FAIL] ' || p_name || CASE WHEN p_detail IS NOT NULL THEN ' -> ' || p_detail END);
            v_failed := v_failed + 1;
        END IF;
    END;

    PROCEDURE close_if_open(p_cur IN OUT SYS_REFCURSOR) IS
    BEGIN
        IF p_cur IS NOT NULL AND p_cur%ISOPEN THEN
            CLOSE p_cur;
        END IF;
    END;
    BEGIN
    -- 1. Injection via paramètres texte bindés

    -- 1a. p_keyword
    pkg_recipes.find_recipes(
        p_keyword => ''' OR 1=1 --',
        p_recipes => v_cursor,
        p_total   => v_total
    );
    close_if_open(v_cursor);
    assert_true('p_keyword', v_total = 0, 'total=' || v_total);

    -- 1b. p_author
    pkg_recipes.find_recipes(
        p_author  => ''' OR ''a''=''a'' --',
        p_recipes => v_cursor,
        p_total   => v_total
    );
    close_if_open(v_cursor);
    assert_true('p_author', v_total = 0, 'total=' || v_total);

    -- 1c. p_full_text (tentative de stacked query)
    pkg_recipes.find_recipes(
        p_full_text => '''); DELETE FROM recipe; --',
        p_recipes   => v_cursor,
        p_total     => v_total
    );
    close_if_open(v_cursor);
    assert_true('p_full_text', v_total = 0, 'total=' || v_total);

    -- 1d. p_ingredients (tableau de chaînes)
    pkg_recipes.find_recipes(
        p_ingredients => t_varchar_tab(''' OR 1=1 --', 'a'') OR 1=1 --'),
        p_recipes     => v_cursor,
        p_total       => v_total
    );
    close_if_open(v_cursor);
    assert_true('p_ingredients', v_total = 0, 'total=' || v_total);


    -- 2. Injection via paramètres concaténés

    -- 2a. p_sort_by (-20041)
    BEGIN
        pkg_recipes.find_recipes(
            p_sort_by => 'PUBLICATION_DATE; DROP TABLE recipe --',
            p_recipes => v_cursor,
            p_total   => v_total
        );
        close_if_open(v_cursor);
        assert_true('p_sort_by', FALSE, 'Aucune exception levée');
    EXCEPTION
        WHEN OTHERS THEN
            assert_true('p_sort_by', SQLCODE = -20041, 'SQLCODE=' || SQLCODE);
        END;

    -- 2b. p_sort_dir (-20042)
    BEGIN
        pkg_recipes.find_recipes(
            p_sort_dir => 'DESC, (SELECT CASE WHEN 1=1 THEN 1 ELSE 1/0 END FROM dual)',
            p_recipes  => v_cursor,
            p_total    => v_total
        );
        close_if_open(v_cursor);
        assert_true('p_sort_dir', FALSE, 'Aucune exception levée');
    EXCEPTION
        WHEN OTHERS THEN
            assert_true('p_sort_dir', SQLCODE = -20042, 'SQLCODE=' || SQLCODE);
    END;

    -- 2c. p_scope (-20045)
    BEGIN
        pkg_recipes.find_recipes(
            p_scope   => 'PUBLIC'' OR 1=1 --',
            p_recipes => v_cursor,
            p_total   => v_total
        );
        close_if_open(v_cursor);
        assert_true('p_scope', FALSE, 'Aucune exception levée');
    EXCEPTION
        WHEN OTHERS THEN
            assert_true('p_scope', SQLCODE = -20045, 'SQLCODE=' || SQLCODE);
    END;

    -- 2d. p_status en PUBLIC (-20043)
    BEGIN
        pkg_recipes.find_recipes(
            p_scope   => 'PUBLIC',
            p_status  => 'PUBLISHED'' OR ''1''=''1',
            p_recipes => v_cursor,
            p_total   => v_total
        );
        close_if_open(v_cursor);
        assert_true('p_status PUBLIC', FALSE, 'Aucune exception levée');
    EXCEPTION
        WHEN OTHERS THEN
            assert_true('p_status PUBLIC', SQLCODE = -20043, 'SQLCODE=' || SQLCODE);
    END;

    -- 2e. p_status en MINE (-20044)
    BEGIN
        pkg_recipes.find_recipes(
            p_scope           => 'MINE',
            p_requester_email => 'jean@test.be',
            p_status          => 'DRAFT'' OR 1=1 --',
            p_recipes         => v_cursor,
            p_total           => v_total
        );
        close_if_open(v_cursor);
        assert_true('p_status MINE', FALSE, 'Aucune exception levée');
    EXCEPTION
        WHEN OTHERS THEN
            assert_true('p_status MINE', SQLCODE = -20044, 'SQLCODE=' || SQLCODE);
    END;

    -- Résumé
    DBMS_OUTPUT.PUT_LINE('--- Résultat : ' || v_passed || ' OK, ' || v_failed || ' FAIL ---');
END;
/