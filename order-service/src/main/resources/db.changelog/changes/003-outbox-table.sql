--liquibase formatted sql
--changeset paus:003-create-outbox-table

CREATE TABLE outbox_messages (
                                 id         UUID PRIMARY KEY,
                                 payload    TEXT NOT NULL,
                                 topic      VARCHAR(255) NOT NULL,
                                 status     VARCHAR(50) NOT NULL,
                                 created_at TIMESTAMP DEFAULT NOW(),
                                 processed_at TIMESTAMP
);