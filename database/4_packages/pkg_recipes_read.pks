CREATE OR REPLACE PACKAGE PKG_RECIPES_READ AS
  PROCEDURE get_published_recipes(
    p_page     IN  NUMBER,
    p_size     IN  NUMBER,
    p_recipes  OUT SYS_REFCURSOR,
    p_total    OUT NUMBER
  );
END PKG_RECIPES_READ;
/