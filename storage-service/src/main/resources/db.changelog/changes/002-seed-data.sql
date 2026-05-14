--liquibase formatted sql
--changeset paus:002-insert-seed-data-storage

INSERT INTO users (id, username, role)
VALUES ('11111111-1111-1111-1111-111111111111', 'admin', 'SYSTEM_ADMIN'),
       ('22222222-2222-2222-2222-222222222222', 'manager', 'MANAGER');

INSERT INTO cars (id, brand, model, base_price, is_available_for_test_drive)
VALUES ('33333333-3333-3333-3333-333333333333', 'BMW', 'X5', 5000000, true);

INSERT INTO details (id, category, name)
VALUES ('44444444-4444-4444-4444-444444444441', 'BODY', 'Внедорожник'),
       ('44444444-4444-4444-4444-444444444442', 'COLOR', 'Чёрный');

INSERT INTO car_base_details (car_id, detail_id, detail_category)
VALUES ('33333333-3333-3333-3333-333333333333', '44444444-4444-4444-4444-444444444441', 'BODY'),
       ('33333333-3333-3333-3333-333333333333', '44444444-4444-4444-4444-444444444442', 'COLOR');