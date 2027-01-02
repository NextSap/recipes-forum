BEGIN
    DBMS_OUTPUT.PUT_LINE('======================================================');
    DBMS_OUTPUT.PUT_LINE('1. Uninstall tables');
    DBMS_OUTPUT.PUT_LINE('======================================================');
END;
/
@1_drop/drop_tables.sql

BEGIN
    DBMS_OUTPUT.PUT_LINE('======================================================');
    DBMS_OUTPUT.PUT_LINE('2. Uninstall packages');
    DBMS_OUTPUT.PUT_LINE('======================================================');
END;
/
@1_drop/drop_packages.sql

BEGIN
    DBMS_OUTPUT.PUT_LINE('======================================================');
    DBMS_OUTPUT.PUT_LINE('3. Uninstall packages');
    DBMS_OUTPUT.PUT_LINE('======================================================');
END;
/
@1_drop/drop_types.sql