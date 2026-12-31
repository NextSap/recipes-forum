CREATE OR REPLACE TYPE t_step_obj AS OBJECT
(
    order_number NUMBER,
    instruction  VARCHAR2(4000)
);
/
CREATE OR REPLACE TYPE t_step_tab AS TABLE OF t_step_obj;
/

CREATE OR REPLACE TYPE t_recipe_product_obj AS OBJECT
(
    id_product NUMBER,
    quantity   NUMBER(10, 2),
    id_unit    NUMBER
);
/
CREATE OR REPLACE TYPE t_recipe_product_tab AS TABLE OF t_recipe_product_obj;
/

CREATE OR REPLACE TYPE t_id_tab AS TABLE OF NUMBER;
/

CREATE OR REPLACE TYPE t_varchar_tab AS TABLE OF VARCHAR2(150);
/

CREATE OR REPLACE TYPE t_num_tab AS TABLE OF NUMBER;
/

CREATE OR REPLACE TYPE t_rejected_item_obj AS OBJECT
(
    id_recipe    NUMBER,
    order_number NUMBER,
    reason       VARCHAR2(500)
);
/

CREATE OR REPLACE TYPE t_rejected_item_tab AS TABLE OF t_rejected_item_obj;
/