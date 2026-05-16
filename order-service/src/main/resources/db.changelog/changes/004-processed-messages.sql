--liquibase formatted sql
--changeset paus:004-create-processed-messages-table

CREATE TABLE processed_messages (
                                    message_id UUID PRIMARY KEY,
                                    processed_at TIMESTAMP DEFAULT NOW()
);