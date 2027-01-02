CREATE OR REPLACE PACKAGE PKG_STATS AUTHID DEFINER AS
    PROCEDURE recompute_all(p_triggered_by IN VARCHAR2 DEFAULT 'JOB');

    PROCEDURE recompute_all_manually(p_requester_email IN users.email%TYPE);

    PROCEDURE get_stats(
        p_requester_email IN users.email%TYPE,
        p_to_validate_count OUT NUMBER,
        p_published_count OUT NUMBER,
        p_inactive_count OUT NUMBER,
        p_total_views OUT NUMBER,
        p_computed_at OUT TIMESTAMP,
        p_top OUT SYS_REFCURSOR
    );
END PKG_STATS;
/