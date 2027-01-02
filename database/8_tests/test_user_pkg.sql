SET SERVEROUTPUT ON;

-- ==========================================================
-- TEST 1 : create_account (cas nominal + trim/lowercase)
-- Attendu : p_is_created = 1, email normalisé, hash salé stocké
-- ==========================================================
DECLARE
v_created   NUMBER;
    v_email     USERS.email%TYPE;
    v_firstname USERS.firstname%TYPE;
    v_lastname  USERS.lastname%TYPE;
    v_hash      USERS.password_hash%TYPE;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- TEST 1 : PKG_USER.create_account (nominal) ---');

    PKG_USER.create_account(
        p_email      => '  New.User@Test.BE  ',
        p_firstname  => '  Alice  ',
        p_lastname   => '  Martin  ',
        p_password   => 'MotDePasse123!',
        p_is_created => v_created
    );

SELECT email, firstname, lastname, password_hash
INTO v_email, v_firstname, v_lastname, v_hash
FROM USERS
WHERE email = 'new.user@test.be';

DBMS_OUTPUT.PUT_LINE('p_is_created : ' || v_created || ' (attendu : 1)');
    DBMS_OUTPUT.PUT_LINE('Email stocké : [' || v_email || ']');
    DBMS_OUTPUT.PUT_LINE('Nom stocké   : [' || v_firstname || ' ' || v_lastname || ']');
    DBMS_OUTPUT.PUT_LINE('Format salt:hash présent : ' || CASE WHEN INSTR(v_hash, ':') > 1 THEN 'OK' ELSE 'KO' END);
    DBMS_OUTPUT.PUT_LINE('Résultat TEST 1 : ' || CASE
        WHEN v_created = 1
         AND v_email = 'new.user@test.be'
         AND v_firstname = 'Alice'
         AND v_lastname = 'Martin'
         AND INSTR(v_hash, ':') > 1
        THEN 'PASS' ELSE 'FAIL' END);

ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('ERREUR TEST 1 : ' || SQLERRM);
ROLLBACK;
END;
/

-- ==========================================================
-- TEST 2 : create_account (doublon + paramètres invalides)
-- Attendu : p_is_created = 0 dans tous les cas
-- ==========================================================
DECLARE
v_dup   NUMBER;
    v_null1 NUMBER;
    v_null2 NUMBER;
    v_blank NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- TEST 2 : PKG_USER.create_account (erreurs) ---');

    -- Doublon sur un utilisateur existant (casse + espaces)
    PKG_USER.create_account('  JEAN@TEST.BE ', 'Jean', 'Dupont', 'Pass123', v_dup);

    -- Email NULL
    PKG_USER.create_account(NULL, 'Bob', 'Test', 'Pass123', v_null1);

    -- Mot de passe NULL
    PKG_USER.create_account('bob@test.be', 'Bob', 'Test', NULL, v_null2);

    -- Prénom vide (espaces uniquement)
    PKG_USER.create_account('bob@test.be', '   ', 'Test', 'Pass123', v_blank);

    DBMS_OUTPUT.PUT_LINE('Doublon      : ' || v_dup   || ' (attendu : 0)');
    DBMS_OUTPUT.PUT_LINE('Email NULL   : ' || v_null1 || ' (attendu : 0)');
    DBMS_OUTPUT.PUT_LINE('Password NULL: ' || v_null2 || ' (attendu : 0)');
    DBMS_OUTPUT.PUT_LINE('Prénom vide  : ' || v_blank || ' (attendu : 0)');
    DBMS_OUTPUT.PUT_LINE('Résultat TEST 2 : ' || CASE
        WHEN v_dup = 0 AND v_null1 = 0 AND v_null2 = 0 AND v_blank = 0
        THEN 'PASS' ELSE 'FAIL' END);

ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('ERREUR TEST 2 : ' || SQLERRM);
ROLLBACK;
END;
/

-- ==========================================================
-- TEST 3 : auth_user (cas nominaux : USER, MODO, ADMIN)
-- Attendu : p_is_valid = 1 et rôle correspondant
-- ==========================================================
DECLARE
v_created   NUMBER;
    v_valid     NUMBER;
    v_firstname USERS.firstname%TYPE;
    v_lastname  USERS.lastname%TYPE;
    v_role_user VARCHAR2(20);
    v_role_modo VARCHAR2(20);
    v_role_adm  VARCHAR2(20);
    v_ok        BOOLEAN := TRUE;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- TEST 3 : PKG_USER.auth_user (USER / MODO / ADMIN) ---');

    -- Création de 3 comptes temporaires
    PKG_USER.create_account('t_user@test.be', 'User', 'One', 'Secret1', v_created);
    PKG_USER.create_account('t_modo@test.be', 'Modo', 'Two', 'Secret2', v_created);
    PKG_USER.create_account('t_admin@test.be', 'Admin', 'Three', 'Secret3', v_created);

INSERT INTO MODERATOR (email) VALUES ('t_modo@test.be');
INSERT INTO ADMINISTRATOR (email) VALUES ('t_admin@test.be');

-- Auth USER (avec casse/espaces sur email)
PKG_USER.auth_user('  T_USER@TEST.BE ', 'Secret1', v_valid, v_firstname, v_lastname, v_role_user);
    IF v_valid <> 1 OR v_role_user <> 'USER' OR v_firstname <> 'User' THEN v_ok := FALSE; END IF;
    DBMS_OUTPUT.PUT_LINE('USER  -> valid=' || v_valid || ', role=' || v_role_user);

    -- Auth MODO
    PKG_USER.auth_user('t_modo@test.be', 'Secret2', v_valid, v_firstname, v_lastname, v_role_modo);
    IF v_valid <> 1 OR v_role_modo <> 'MODO' THEN v_ok := FALSE; END IF;
    DBMS_OUTPUT.PUT_LINE('MODO  -> valid=' || v_valid || ', role=' || v_role_modo);

    -- Auth ADMIN
    PKG_USER.auth_user('t_admin@test.be', 'Secret3', v_valid, v_firstname, v_lastname, v_role_adm);
    IF v_valid <> 1 OR v_role_adm <> 'ADMIN' THEN v_ok := FALSE; END IF;
    DBMS_OUTPUT.PUT_LINE('ADMIN -> valid=' || v_valid || ', role=' || v_role_adm);

    DBMS_OUTPUT.PUT_LINE('Résultat TEST 3 : ' || CASE WHEN v_ok THEN 'PASS' ELSE 'FAIL' END);

ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('ERREUR TEST 3 : ' || SQLERRM);
ROLLBACK;
END;
/

-- ==========================================================
-- TEST 4 : auth_user (cas d'erreur : mauvais mdp, inconnu, NULL)
-- Attendu : mauvais mdp -> 2, inconnu -> 0, NULL -> 0
-- ==========================================================
DECLARE
v_created   NUMBER;
    v_v_wrong   NUMBER;
    v_v_unknown NUMBER;
    v_v_null    NUMBER;
    v_fn        USERS.firstname%TYPE;
    v_ln        USERS.lastname%TYPE;
    v_role      VARCHAR2(20);
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- TEST 4 : PKG_USER.auth_user (erreurs) ---');

    PKG_USER.create_account('t_err@test.be', 'Err', 'User', 'BonMdp', v_created);

    -- Mauvais mot de passe (retourne 2 selon le code)
    PKG_USER.auth_user('t_err@test.be', 'MauvaisMdp', v_v_wrong, v_fn, v_ln, v_role);

    -- Utilisateur inconnu
    PKG_USER.auth_user('inconnu@test.be', 'BonMdp', v_v_unknown, v_fn, v_ln, v_role);

    -- Email / mot de passe NULL
    PKG_USER.auth_user(NULL, 'BonMdp', v_v_null, v_fn, v_ln, v_role);

    DBMS_OUTPUT.PUT_LINE('Mauvais mdp  : ' || v_v_wrong   || ' (attendu : 2)');
    DBMS_OUTPUT.PUT_LINE('Inconnu      : ' || v_v_unknown || ' (attendu : 0)');
    DBMS_OUTPUT.PUT_LINE('Email NULL   : ' || v_v_null    || ' (attendu : 0)');
    DBMS_OUTPUT.PUT_LINE('Résultat TEST 4 : ' || CASE
        WHEN v_v_wrong = 2 AND v_v_unknown = 0 AND v_v_null = 0
         AND v_fn IS NULL AND v_ln IS NULL AND v_role IS NULL
        THEN 'PASS' ELSE 'FAIL' END);

ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('ERREUR TEST 4 : ' || SQLERRM);
ROLLBACK;
END;
/

-- ==========================================================
-- TEST 5 : is_staff (USER, MODO, ADMIN, casse/espaces, inconnu, NULL)
-- ==========================================================
DECLARE
v_user    BOOLEAN;
    v_modo    BOOLEAN;
    v_admin   BOOLEAN;
    v_case    BOOLEAN;
    v_unknown BOOLEAN;
    v_null    BOOLEAN;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- TEST 5 : PKG_USER.is_staff ---');

    v_user    := PKG_USER.is_staff('jean@test.be');
    v_modo    := PKG_USER.is_staff('julien@modo.be');
    v_admin   := PKG_USER.is_staff('jeremy@admin.be');
    v_case    := PKG_USER.is_staff('  JULIEN@MODO.BE  ');
    v_unknown := PKG_USER.is_staff('nobody@test.be');
    v_null    := PKG_USER.is_staff(NULL);

    DBMS_OUTPUT.PUT_LINE('jean@test.be     : ' || CASE WHEN v_user    THEN 'TRUE' ELSE 'FALSE' END || ' (attendu : FALSE)');
    DBMS_OUTPUT.PUT_LINE('julien@modo.be   : ' || CASE WHEN v_modo    THEN 'TRUE' ELSE 'FALSE' END || ' (attendu : TRUE)');
    DBMS_OUTPUT.PUT_LINE('jeremy@admin.be  : ' || CASE WHEN v_admin   THEN 'TRUE' ELSE 'FALSE' END || ' (attendu : TRUE)');
    DBMS_OUTPUT.PUT_LINE('JULIEN (espaces) : ' || CASE WHEN v_case    THEN 'TRUE' ELSE 'FALSE' END || ' (attendu : TRUE)');
    DBMS_OUTPUT.PUT_LINE('nobody@test.be   : ' || CASE WHEN v_unknown THEN 'TRUE' ELSE 'FALSE' END || ' (attendu : FALSE)');
    DBMS_OUTPUT.PUT_LINE('NULL             : ' || CASE WHEN v_null    THEN 'TRUE' ELSE 'FALSE' END || ' (attendu : FALSE)');

    DBMS_OUTPUT.PUT_LINE('Résultat TEST 5 : ' || CASE
        WHEN (NOT v_user) AND v_modo AND v_admin AND v_case AND (NOT v_unknown) AND (NOT v_null)
        THEN 'PASS' ELSE 'FAIL' END);

ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('ERREUR TEST 5 : ' || SQLERRM);
ROLLBACK;
END;
/

-- ==========================================================
-- TEST 6 : assert_user_exists (nominal + erreurs -20043)
-- ==========================================================
DECLARE
v_ok_nominal BOOLEAN := FALSE;
    v_ok_unknown BOOLEAN := FALSE;
    v_ok_null    BOOLEAN := FALSE;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- TEST 6 : PKG_USER.assert_user_exists ---');

    -- Nominal (insensible à la casse et aux espaces)
    PKG_USER.assert_user_exists('  JEAN@TEST.BE ');
    v_ok_nominal := TRUE;

    -- Utilisateur inconnu -> attendu -20043
BEGIN
        PKG_USER.assert_user_exists('inconnu@test.be');
EXCEPTION
        WHEN OTHERS THEN
            v_ok_unknown := (SQLCODE = -20043);
            DBMS_OUTPUT.PUT_LINE('Exception inconnu : ' || SQLCODE || ' - ' || SQLERRM);
END;

    -- NULL -> attendu -20043
BEGIN
        PKG_USER.assert_user_exists(NULL);
EXCEPTION
        WHEN OTHERS THEN
            v_ok_null := (SQLCODE = -20043);
            DBMS_OUTPUT.PUT_LINE('Exception NULL    : ' || SQLCODE || ' - ' || SQLERRM);
END;

    DBMS_OUTPUT.PUT_LINE('Résultat TEST 6 : ' || CASE
        WHEN v_ok_nominal AND v_ok_unknown AND v_ok_null
        THEN 'PASS' ELSE 'FAIL' END);

ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('ERREUR TEST 6 : ' || SQLERRM);
ROLLBACK;
END;
/

-- ==========================================================
-- TEST 7 : assert_staff (MODO/ADMIN OK, USER/inconnu/NULL -> -20043)
-- ==========================================================
DECLARE
v_ok_modo    BOOLEAN := FALSE;
    v_ok_admin   BOOLEAN := FALSE;
    v_ok_user    BOOLEAN := FALSE;
    v_ok_unknown BOOLEAN := FALSE;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- TEST 7 : PKG_USER.assert_staff ---');

    -- Nominaux
    PKG_USER.assert_staff('julien@modo.be');
    v_ok_modo := TRUE;

    PKG_USER.assert_staff('jeremy@admin.be');
    v_ok_admin := TRUE;

    -- USER standard -> attendu -20043
BEGIN
        PKG_USER.assert_staff('jean@test.be');
EXCEPTION
        WHEN OTHERS THEN
            v_ok_user := (SQLCODE = -20043);
            DBMS_OUTPUT.PUT_LINE('Exception USER    : ' || SQLCODE || ' - ' || SQLERRM);
END;

    -- Inconnu -> attendu -20043
BEGIN
        PKG_USER.assert_staff('inconnu@test.be');
EXCEPTION
        WHEN OTHERS THEN
            v_ok_unknown := (SQLCODE = -20043);
            DBMS_OUTPUT.PUT_LINE('Exception inconnu : ' || SQLCODE || ' - ' || SQLERRM);
END;

    DBMS_OUTPUT.PUT_LINE('Résultat TEST 7 : ' || CASE
        WHEN v_ok_modo AND v_ok_admin AND v_ok_user AND v_ok_unknown
        THEN 'PASS' ELSE 'FAIL' END);

ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('ERREUR TEST 7 : ' || SQLERRM);
ROLLBACK;
END;
/