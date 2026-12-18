CREATE OR REPLACE PACKAGE pkg_user AS

    PROCEDURE auth_user(
        p_email     IN  users.email%TYPE,
        p_password  IN  OUT VARCHAR2,
        p_is_valid  OUT NUMBER,
        p_firstname OUT users.firstname%TYPE,
        p_lastname  OUT users.lastname%TYPE
    );

    PROCEDURE create_account(
        p_email     IN  users.email%TYPE,
        p_firstname IN users.firstname%TYPE,
        p_lastname  IN users.lastname%TYPE,
        p_password  IN  OUT VARCHAR2,
        p_is_created  OUT NUMBER
    );

END pkg_user;
/