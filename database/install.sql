-- 1. Scheme cleaning
BEGIN
    DBMS_OUTPUT.PUT_LINE('======================================================');
    DBMS_OUTPUT.PUT_LINE('1. Scheme cleaning');
    DBMS_OUTPUT.PUT_LINE('======================================================');
END;
/
@1_drop/drop_tables.sql

-- 2. Tables creation
BEGIN
    DBMS_OUTPUT.PUT_LINE('======================================================');
    DBMS_OUTPUT.PUT_LINE('2. Tables creation');
    DBMS_OUTPUT.PUT_LINE('======================================================');
END;
/
@2_tables/create_tables.sql

-- 3. Tables population
BEGIN
    DBMS_OUTPUT.PUT_LINE('======================================================');
    DBMS_OUTPUT.PUT_LINE('3. Tables population');
    DBMS_OUTPUT.PUT_LINE('======================================================');
END;
/
@7_populate/populate.sql

-- Fin
BEGIN
    DBMS_OUTPUT.PUT_LINE('======================================================');
    DBMS_OUTPUT.PUT_LINE('Scheme successfully installed');
    DBMS_OUTPUT.PUT_LINE('======================================================');
END;
/