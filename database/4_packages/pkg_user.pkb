CREATE OR REPLACE PACKAGE BODY pkg_user AS

    /*separator for the salt*/
    c_sep CONSTANT VARCHAR2(1) := ':';

    /*function that give the salt */
    FUNCTION extract_salt(
        p_stored IN users.password_hash%TYPE
    ) RETURN RAW IS /* natif data for the crypto function */
        v_pos PLS_INTEGER;
    BEGIN
        v_pos := INSTR(p_stored, c_sep);
        IF p_stored IS NULL OR v_pos <= 1 THEN
            RETURN NULL;
        END IF;
        RETURN HEXTORAW(SUBSTR(p_stored, 1, v_pos - 1));
    END extract_salt;

    /*function that give the hash*/
    FUNCTION extract_hash(
        p_stored IN users.password_hash%TYPE
    ) RETURN RAW IS
        v_pos PLS_INTEGER;
    BEGIN
        v_pos := INSTR(p_stored, c_sep);
        IF p_stored IS NULL OR v_pos = 0 OR v_pos >= LENGTH(p_stored) THEN
            RETURN NULL;
        END IF;
        RETURN HEXTORAW(SUBSTR(p_stored, v_pos + 1));
    END extract_hash;

    /*function that compute the hash to the given password */
    FUNCTION compute_hash(
        p_password IN VARCHAR2,
        p_salt     IN RAW
    ) RETURN RAW IS
        v_hash RAW(32);
    BEGIN
        IF p_password IS NULL OR p_salt IS NULL THEN
            RETURN NULL;
        END IF;
        SELECT STANDARD_HASH(
                       p_salt || UTL_I18N.STRING_TO_RAW(p_password, 'AL32UTF8'),
                       'SHA256'
               )
        INTO v_hash
        FROM DUAL;
        RETURN v_hash;
    END compute_hash;

    -- function that generate my salt
    FUNCTION generate_salt RETURN RAW IS
        v_hash RAW(32);
    BEGIN
        SELECT STANDARD_HASH(
                       SYS_GUID() || TO_CHAR(SYSTIMESTAMP, 'YYYYMMDDHH24MISSFF6'),
                       'SHA256'
               )
        INTO v_hash
        FROM DUAL;

        RETURN UTL_RAW.SUBSTR(v_hash, 1, 16);
    END generate_salt;

    -- function that generates a random auth token
    FUNCTION generate_auth_token RETURN users.auth_token%TYPE IS
        v_hash RAW(32);
    BEGIN
        SELECT STANDARD_HASH(
                       SYS_GUID() || TO_CHAR(SYSTIMESTAMP, 'YYYYMMDDHH24MISSFF6') || SYS_GUID(),
                       'SHA256'
               )
        INTO v_hash
        FROM DUAL;

        RETURN 'tok_' || LOWER(RAWTOHEX(v_hash));
    END generate_auth_token;

    -- connecion or rotation
    PROCEDURE issue_auth_token(
        p_email      IN  users.email%TYPE,
        p_auth_token OUT users.auth_token%TYPE
    ) IS
        v_email users.email%TYPE;
        v_token users.auth_token%TYPE;
    BEGIN
        p_auth_token := NULL;

        IF p_email IS NULL OR TRIM(p_email) IS NULL THEN
            RETURN;
        END IF;

        v_email := LOWER(TRIM(p_email));
        v_token := generate_auth_token();

        UPDATE users
        SET auth_token = v_token
        WHERE email = v_email;

        IF SQL%ROWCOUNT = 1 THEN
            p_auth_token := v_token;
        END IF;
    EXCEPTION
        WHEN OTHERS THEN
            RAISE;
    END issue_auth_token;

    -- research
    PROCEDURE find_email_by_token(
        p_auth_token IN  users.auth_token%TYPE,
        p_email      OUT users.email%TYPE
    ) IS
        v_token users.auth_token%TYPE;
    BEGIN
        p_email := NULL;

        IF p_auth_token IS NULL OR TRIM(p_auth_token) IS NULL THEN
            RETURN;
        END IF;

        v_token := TRIM(p_auth_token);

        BEGIN
            SELECT email
            INTO p_email
            FROM users
            WHERE auth_token = v_token;
        EXCEPTION
            WHEN NO_DATA_FOUND THEN
                p_email := NULL;
        END;
    EXCEPTION
        WHEN OTHERS THEN
            RAISE;
    END find_email_by_token;

    -- deconexion
    PROCEDURE revoke_auth_token(
        p_auth_token IN users.auth_token%TYPE
    ) IS
        v_token users.auth_token%TYPE;
    BEGIN
        IF p_auth_token IS NULL OR TRIM(p_auth_token) IS NULL THEN
            RETURN;
        END IF;

        v_token := TRIM(p_auth_token);

        UPDATE users
        SET auth_token = NULL
        WHERE auth_token = v_token;
    EXCEPTION
        WHEN OTHERS THEN
            RAISE;
    END revoke_auth_token;

    /*return 0 if error, 1 if ok, 2 if bad credentials*/
    PROCEDURE auth_user(
        p_email      IN  users.email%TYPE,
        p_password   IN  VARCHAR2,
        p_is_valid   OUT NUMBER,
        p_firstname  OUT users.firstname%TYPE,
        p_lastname   OUT users.lastname%TYPE,
        p_role       OUT VARCHAR2,
        p_auth_token OUT users.auth_token%TYPE
    ) IS
        v_email         users.email%TYPE;
        v_firstname     users.firstname%TYPE;
        v_lastname      users.lastname%TYPE;
        v_stored        users.password_hash%TYPE;
        v_salt          RAW(16);
        v_stored_hash   RAW(32);
        v_computed_hash RAW(32);
        v_role          VARCHAR2(20);
        v_token         users.auth_token%TYPE;
    BEGIN
        p_is_valid   := 0;
        p_firstname  := NULL;
        p_lastname   := NULL;
        p_role       := NULL;
        p_auth_token := NULL;

        IF p_email IS NULL OR TRIM(p_email) IS NULL OR p_password IS NULL THEN
            RETURN;
        END IF;

        v_email := LOWER(TRIM(p_email));

        BEGIN
            SELECT firstname, lastname, password_hash
            INTO v_firstname, v_lastname, v_stored
            FROM users
            WHERE email = v_email;
        EXCEPTION
            WHEN NO_DATA_FOUND THEN
                RETURN;
        END;

        v_salt          := extract_salt(v_stored);
        v_stored_hash   := extract_hash(v_stored);
        v_computed_hash := compute_hash(p_password, v_salt); /*hash of the given password*/

        IF v_computed_hash IS NOT NULL
            AND v_stored_hash IS NOT NULL
            AND v_computed_hash = v_stored_hash THEN

            SELECT CASE
                       WHEN EXISTS (SELECT 1 FROM ADMINISTRATOR a WHERE LOWER(TRIM(a.email)) = v_email) THEN 'ADMIN'
                       WHEN EXISTS (SELECT 1 FROM MODERATOR m     WHERE LOWER(TRIM(m.email)) = v_email) THEN 'MODO'
                       ELSE 'USER'
                       END
            INTO v_role
            FROM DUAL;

            issue_auth_token(v_email, v_token);

            p_is_valid   := 1;
            p_firstname  := v_firstname;
            p_lastname   := v_lastname;
            p_role       := v_role;
            p_auth_token := v_token;
        ELSE
            p_is_valid := 2;
        END IF;
    EXCEPTION
        WHEN OTHERS THEN
            RAISE;
    END auth_user;

    PROCEDURE create_account(
        p_email       IN     users.email%TYPE,
        p_firstname   IN     users.firstname%TYPE,
        p_lastname    IN     users.lastname%TYPE,
        p_password    IN     VARCHAR2,
        p_is_created  OUT    NUMBER,
        p_auth_token  OUT    users.auth_token%type
    ) IS
        v_email      users.email%TYPE;
        v_firstname  users.firstname%TYPE;
        v_lastname   users.lastname%TYPE;
        v_exists     users.email%TYPE;
        v_salt       RAW(16);
        v_hash       RAW(32);
        v_stored     users.password_hash%TYPE;
        v_auth_token users.auth_token%TYPE;
    BEGIN
        p_is_created := 0;

        v_email     := LOWER(TRIM(p_email));
        v_firstname := TRIM(p_firstname);
        v_lastname  := TRIM(p_lastname);

        IF v_email IS NULL OR v_firstname IS NULL OR v_lastname IS NULL
            OR p_password IS NULL OR TRIM(p_password) IS NULL THEN
            RETURN;
        END IF;

        BEGIN
            SELECT email
            INTO v_exists
            FROM users
            WHERE LOWER(TRIM(email)) = v_email;

            -- existing account
            RETURN;
        EXCEPTION
            WHEN NO_DATA_FOUND THEN
                NULL;
        END;

        v_salt   := generate_salt();
        v_hash   := compute_hash(p_password, v_salt);
        v_stored := RAWTOHEX(v_salt) || c_sep || RAWTOHEX(v_hash);

        v_auth_token := generate_auth_token();

        INSERT INTO users (email, firstname, lastname, password_hash, auth_token)
        VALUES (v_email, v_firstname, v_lastname, v_stored, v_auth_token);

        p_auth_token := v_auth_token;
        p_is_created := 1;
    EXCEPTION
        WHEN DUP_VAL_ON_INDEX THEN
            p_is_created := 0;
        WHEN OTHERS THEN
            RAISE;
    END create_account;

    FUNCTION is_staff (
        p_email IN USERS.email%TYPE
    ) RETURN BOOLEAN IS
        l_count PLS_INTEGER := 0;
    BEGIN
        IF TRIM(p_email) IS NULL THEN
            RETURN FALSE;
        END IF;

        SELECT COUNT(*)
        INTO l_count
        FROM (
                 SELECT email FROM MODERATOR     WHERE UPPER(email) = UPPER(TRIM(p_email))
                 UNION ALL
                 SELECT email FROM ADMINISTRATOR WHERE UPPER(email) = UPPER(TRIM(p_email))
             );

        RETURN l_count > 0;
    END is_staff;


    PROCEDURE assert_user_exists (
        p_email IN USERS.email%TYPE
    ) IS
        l_count PLS_INTEGER := 0;
    BEGIN
        IF TRIM(p_email) IS NULL THEN
            RAISE_APPLICATION_ERROR(-20043, 'Authentification requise.');
        END IF;

        SELECT COUNT(*)
        INTO l_count
        FROM USERS
        WHERE UPPER(email) = UPPER(TRIM(p_email));

        IF l_count = 0 THEN
            RAISE_APPLICATION_ERROR(-20043, 'Utilisateur inconnu ou non autorisé.');
        END IF;
    END assert_user_exists;


    PROCEDURE assert_staff (
        p_email IN USERS.email%TYPE
    ) IS
    BEGIN
        assert_user_exists(p_email);

        IF NOT is_staff(p_email) THEN
            RAISE_APPLICATION_ERROR(-20043, 'Accès réservé aux modérateurs et administrateurs.');
        END IF;
    END assert_staff;

END pkg_user;
/