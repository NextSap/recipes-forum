CREATE OR REPLACE
    PACKAGE BODY PKG_STATS AS

    e_busy EXCEPTION;
    PRAGMA EXCEPTION_INIT(e_busy, -54);

    PROCEDURE compute_current(
        p_to_validate OUT NUMBER,
        p_published OUT NUMBER,
        p_inactive OUT NUMBER,
        p_total_views OUT NUMBER
    ) IS
    BEGIN
        SELECT COUNT(CASE WHEN s.name = 'TO_VALIDATE' THEN 1 END),
               COUNT(CASE WHEN s.name = 'PUBLISHED'   THEN 1 END),
               COUNT(CASE WHEN s.name = 'PUBLISHED'
                   -- Si la dernière consultation d'une recette publiée date de plus de 30 jours, elle est inactive
                   AND NVL(r.last_viewed_date, r.publication_date) < SYSDATE - 30
                              THEN 1
                   END),
               NVL(SUM(r.views_count), 0)
        INTO p_to_validate, p_published, p_inactive, p_total_views
        FROM recipe r
                 JOIN status s ON s.id_status = r.id_status;
    END compute_current;

    PROCEDURE recompute_all(p_triggered_by IN VARCHAR2 DEFAULT 'JOB') IS
        l_id_job_log job_log.id_job_log%TYPE;
        l_to_validate NUMBER;
        l_published NUMBER;
        l_inactive NUMBER;
        l_views NUMBER;
        l_rows NUMBER;
    BEGIN
        INSERT INTO job_log(start_time, status)
        VALUES (SYSTIMESTAMP, 'RUNNING')
        RETURNING id_job_log INTO l_id_job_log;
        COMMIT;

        LOCK TABLE stats IN EXCLUSIVE MODE NOWAIT;

        compute_current(l_to_validate, l_published, l_inactive, l_views);

        MERGE INTO stats s
        USING (SELECT 1 AS id_stats FROM dual) src
        ON (s.id_stats = src.id_stats)
        WHEN MATCHED THEN
            UPDATE SET s.published_count = l_published,
                       s.to_validate_count = l_to_validate,
                       s.inactive_count = l_inactive,
                       s.total_views = l_views,
                       s.computed_at = SYSTIMESTAMP,
                       s.triggered_by = p_triggered_by
        WHEN NOT MATCHED THEN
            INSERT (id_stats, published_count, to_validate_count, inactive_count, total_views, computed_at, triggered_by)
            VALUES (1, l_published, l_to_validate, l_inactive, l_views, SYSTIMESTAMP, p_triggered_by);

        l_rows := SQL%ROWCOUNT;

        UPDATE job_log
        SET end_time = SYSTIMESTAMP, status = 'SUCCESS', rows_processed = l_rows
        WHERE id_job_log = l_id_job_log;

        COMMIT;

    EXCEPTION
        WHEN e_busy THEN
            ROLLBACK;
            UPDATE job_log
            SET end_time = SYSTIMESTAMP, status = 'SKIPPED', message = 'The recalculation is already in progress.'
            WHERE id_job_log = l_id_job_log;
            COMMIT;
        WHEN OTHERS THEN
            ROLLBACK;
            UPDATE job_log
            SET end_time = SYSTIMESTAMP, status = 'ERROR', message = SUBSTR(DBMS_UTILITY.FORMAT_ERROR_STACK || DBMS_UTILITY.FORMAT_ERROR_BACKTRACE, 1, 4000)
            WHERE id_job_log = l_id_job_log;
            COMMIT;
            RAISE;
    END recompute_all;

    -- Lancer le recalcul manuellement et non périodiquement : nécessite une vérification de 'qui demande ?'
    PROCEDURE recompute_all_manually(p_requester_email IN users.email%TYPE) IS
    BEGIN
        pkg_user.assert_staff(p_requester_email);  -- refuse si pas modérateur/admin
        recompute_all('MANUAL');
    END recompute_all_manually;

    PROCEDURE get_stats(
        p_requester_email IN users.email%TYPE,
        p_to_validate_count OUT NUMBER,
        p_published_count OUT NUMBER,
        p_inactive_count OUT NUMBER,
        p_total_views OUT NUMBER,
        p_computed_at OUT TIMESTAMP,
        p_top OUT SYS_REFCURSOR
    ) IS
    BEGIN
        pkg_user.assert_staff(p_requester_email);

        BEGIN
            SELECT to_validate_count, published_count, inactive_count, total_views, computed_at
            INTO p_to_validate_count, p_published_count, p_inactive_count, p_total_views, p_computed_at
            FROM stats
            WHERE id_stats = 1;
        EXCEPTION
            WHEN NO_DATA_FOUND THEN          -- aucun calcul pour l'instant
                p_to_validate_count := NULL;
                p_published_count := NULL;
                p_inactive_count := NULL;
                p_total_views := NULL;
                p_computed_at := NULL;
        END;

        OPEN p_top FOR
            SELECT r.id_recipe, r.name, r.views_count
            FROM recipe r
                     JOIN status s ON s.id_status = r.id_status
            WHERE s.name = 'PUBLISHED'
            ORDER BY r.views_count DESC, r.id_recipe
                FETCH FIRST 3 ROWS ONLY; -- Top 3 des recettes publiées avec le plus de vues
    END get_stats;
END PKG_STATS;
/