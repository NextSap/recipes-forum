CREATE OR REPLACE PACKAGE pkg_user AS

    PROCEDURE auth_user(
        p_email     IN     users.email%TYPE,
        p_password  IN OUT VARCHAR2,
        p_is_valid  OUT    NUMBER,
        p_firstname OUT    users.firstname%TYPE,
        p_lastname  OUT    users.lastname%TYPE,
        p_role      OUT    VARCHAR2
    );

END pkg_user;
/