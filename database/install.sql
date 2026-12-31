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

-- 3. Types creation
BEGIN
    DBMS_OUTPUT.PUT_LINE('======================================================');
    DBMS_OUTPUT.PUT_LINE('3. Types creation');
    DBMS_OUTPUT.PUT_LINE('======================================================');
END;
/
@3_types/create_types.sql

-- 4. Packages creation
BEGIN
    DBMS_OUTPUT.PUT_LINE('======================================================');
    DBMS_OUTPUT.PUT_LINE('4. Packages creation');
    DBMS_OUTPUT.PUT_LINE('======================================================');
END;
/

@4_packages/pkg_user.pks
@4_packages/pkg_user.pkb
@4_packages/pkg_recipes.pks
@4_packages/pkg_recipes.pkb
@4_packages/pkg_catalog.pks
@4_packages/pkg_catalog.pkb
@4_packages/pkg_stats.pks
@4_packages/pkg_stats.pkb

-- 5. Triggers creation
BEGIN
    DBMS_OUTPUT.PUT_LINE('======================================================');
    DBMS_OUTPUT.PUT_LINE('5. Triggers creation');
    DBMS_OUTPUT.PUT_LINE('======================================================');
END;
/
@5_triggers/create_triggers.sql

-- 5. Tables population
BEGIN
    DBMS_OUTPUT.PUT_LINE('======================================================');
    DBMS_OUTPUT.PUT_LINE('5. Tables population');
    DBMS_OUTPUT.PUT_LINE('======================================================');
END;
/
@7_populate/populate.sql

-- End
BEGIN
    DBMS_OUTPUT.PUT_LINE('======================================================');
    DBMS_OUTPUT.PUT_LINE('Scheme successfully installed');
    DBMS_OUTPUT.PUT_LINE('======================================================');
END;
/