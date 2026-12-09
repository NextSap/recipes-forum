CREATE OR REPLACE PACKAGE BODY PKG_RECIPES_READ AS

  PROCEDURE get_published_recipes(
       p_page     IN  NUMBER,
       p_size     IN  NUMBER,
       p_recipes  OUT SYS_REFCURSOR,
       p_total    OUT NUMBER
  ) IS
BEGIN

    IF p_page < 1 OR p_size < 1 THEN
        RAISE_APPLICATION_ERROR(-20001, 'Pagination invalide');
END IF;

SELECT COUNT(r.id_recipe)
INTO p_total
FROM RECIPE r
         JOIN STATUS s ON s.id_status = r.id_status
WHERE s.name = 'PUBLISHED';

OPEN p_recipes FOR
SELECT r.id_recipe,
       r.name,
       u.firstname || ' ' || u.lastname AS author,
       r.views_count,
       r.publication_date,
       LISTAGG(t.name, ',') WITHIN GROUP (ORDER BY t.name) AS tags
FROM RECIPE r
    JOIN STATUS s       ON s.id_status = r.id_status
    JOIN USERS u        ON u.email = r.email
    LEFT JOIN RECIPE_TAG rt ON rt.id_recipe = r.id_recipe
    LEFT JOIN TAG t     ON t.id_tag = rt.id_tag
WHERE s.name = 'PUBLISHED'
GROUP BY r.id_recipe, r.name, u.firstname, u.lastname, r.views_count, r.publication_date
ORDER BY r.publication_date DESC, r.id_recipe DESC
OFFSET (p_page - 1) * p_size ROWS FETCH NEXT p_size ROWS ONLY;

END get_published_recipes;

END PKG_RECIPES_READ;
/