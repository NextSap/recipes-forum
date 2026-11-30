-- ==========================================================
-- 1. STATUTS
-- ==========================================================
INSERT INTO STATUS (id_status, name) VALUES (1, 'draft');
INSERT INTO STATUS (id_status, name) VALUES (2, 'to_validate');
INSERT INTO STATUS (id_status, name) VALUES (3, 'published');
INSERT INTO STATUS (id_status, name) VALUES (4, 'rejected');
INSERT INTO STATUS (id_status, name) VALUES (5, 'archived');

-- ==========================================================
-- 2. USERS, MODERATORS, ADMINISTRATORS
-- ==========================================================
INSERT INTO USERS (id_user, firstname, lastname, email, password, salt)
VALUES (1, 'Admin', 'Admin', 'admin@admin.com', 'password', 'U2tw657mRnW3sN');

INSERT INTO USERS (id_user, firstname, lastname, email, password, salt)
VALUES (2, 'Modo', 'Modo', 'modo@modo.com', 'password', 'kYKt78Zis22n2C');

INSERT INTO USERS (id_user, firstname, lastname, email, password, salt)
VALUES (3, 'Gemini', 'User', 'gemini@user.com', 'password', '29QxENfg87kJa9');

INSERT INTO USERS (id_user, firstname, lastname, email, password, salt)
VALUES (4, 'ChatGPT', 'User', 'chatgpt@user.com', 'password', 'pP3Ae57CzhZg45');

INSERT INTO USERS (id_user, firstname, lastname, email, password, salt)
VALUES (5, 'Claude', 'User', 'claude@user.com', 'password', 'rX89Z43xqJwBr3');

INSERT INTO ADMINISTRATOR (id_user) VALUES (1);
INSERT INTO MODERATOR (id_user) VALUES (2);

INSERT INTO ROLE_MODERATION_HISTORY (id_target_user, id_administrator, old_role, new_role, update_date, reason)
VALUES (2, 1, 'USER', 'MODERATOR', SYSDATE - 10, 'First privileges elevation');