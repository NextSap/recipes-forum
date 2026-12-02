SET SERVEROUTPUT ON;

PROMPT ======================================================
PROMPT 1. Scheme cleaning
PROMPT ======================================================
@@1_drop/drop_tables.sql

PROMPT ======================================================
PROMPT 2. Tables creation
PROMPT ======================================================
@@2_tables/create_tables.sql

PROMPT ======================================================
PROMPT 3. Tables population
PROMPT ======================================================
@@7_populate/populate.sql

PROMPT ======================================================
PROMPT Scheme successfully installed
PROMPT ======================================================