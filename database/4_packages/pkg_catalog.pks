create or replace PACKAGE PKG_CATALOG AUTHID DEFINER AS
    PROCEDURE get_all_products (p_cursor OUT SYS_REFCURSOR);
    PROCEDURE get_all_tags (p_cursor OUT SYS_REFCURSOR);
    PROCEDURE get_all_units (p_cursor OUT SYS_REFCURSOR);
END PKG_CATALOG;
/