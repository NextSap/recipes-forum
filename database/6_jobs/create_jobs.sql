BEGIN
    DBMS_SCHEDULER.CREATE_JOB(
        job_name        => 'JOB_STATS',
        job_type        => 'PLSQL_BLOCK',
        job_action      => 'BEGIN pkg_stats.recompute_all; END;',
        start_date      => SYSTIMESTAMP,
        repeat_interval => 'FREQ=DAILY; BYHOUR=2; BYMINUTE=0; BYSECOND=0', -- Tous les jours, recalcul à 2h
        enabled         => TRUE,
        comments        => 'Recalcul quotidien des statistiques du forum'
    );
END;
/