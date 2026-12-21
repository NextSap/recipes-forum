CREATE OR REPLACE TRIGGER trg_check_recipe_status_transition
    BEFORE UPDATE OF id_status ON recipe
    FOR EACH ROW
DECLARE
    v_old_status status.name%TYPE;
    v_new_status status.name%TYPE;
    v_allowed    BOOLEAN := FALSE;
BEGIN
    SELECT name INTO v_old_status FROM status WHERE id_status = :OLD.id_status;
    SELECT name INTO v_new_status FROM status WHERE id_status = :NEW.id_status;

    v_allowed := CASE v_old_status
                     WHEN 'DRAFT' THEN
                         v_new_status IN ('DRAFT', 'TO_VALIDATE', 'ARCHIVED')
                     WHEN 'TO_VALIDATE' THEN
                         v_new_status IN ('DRAFT', 'TO_VALIDATE', 'PUBLISHED', 'REJECTED', 'ARCHIVED')
                     WHEN 'PUBLISHED' THEN
                         v_new_status IN ('DRAFT', 'TO_VALIDATE', 'PUBLISHED', 'ARCHIVED')
                     WHEN 'REJECTED' THEN
                         v_new_status IN ('DRAFT', 'TO_VALIDATE', 'REJECTED', 'ARCHIVED')
                     WHEN 'ARCHIVED' THEN
                         v_new_status IN ('ARCHIVED')
                     ELSE
                         FALSE
        END;

    IF NOT v_allowed THEN
        RAISE_APPLICATION_ERROR(
                23000,
                'Transition de statut interdite : ' || v_old_status || ' -> ' || v_new_status
        );
    END IF;
END;
/