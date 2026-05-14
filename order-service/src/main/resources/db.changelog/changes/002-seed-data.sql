--liquibase formatted sql
--changeset paus:002-insert-seed-data-order

INSERT INTO users (id, username, role)
VALUES ('11111111-1111-1111-1111-111111111111', 'admin', 'SYSTEM_ADMIN'),
       ('22222222-2222-2222-2222-222222222222', 'manager', 'MANAGER');