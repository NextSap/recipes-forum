CREATE OR REPLACE PACKAGE pkg_user AS

    PROCEDURE auth_user(
        p_email     IN     users.email%TYPE,
        p_password  IN  VARCHAR2,
        p_is_valid  OUT    NUMBER,
        p_firstname OUT    users.firstname%TYPE,
        p_lastname  OUT    users.lastname%TYPE,
        p_role      OUT    VARCHAR2
    );

    PROCEDURE create_account(
        p_email     IN  users.email%TYPE,
        p_firstname IN users.firstname%TYPE,
        p_lastname  IN users.lastname%TYPE,
        p_password  IN VARCHAR2,
        p_is_created  OUT NUMBER
    );

    FUNCTION is_staff (
        p_email IN USERS.email%TYPE
    ) RETURN BOOLEAN;

    PROCEDURE assert_user_exists (
        p_email IN USERS.email%TYPE
    );

    PROCEDURE assert_staff (
        p_email IN USERS.email%TYPE
    );

END pkg_user;
/