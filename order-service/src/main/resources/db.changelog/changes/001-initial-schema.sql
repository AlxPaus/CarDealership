    --liquibase formatted sql
--changeset paus:001-create-tables-order

CREATE TABLE users (
                       id         UUID PRIMARY KEY,
                       created_at TIMESTAMP             DEFAULT NOW(),
                       updated_at TIMESTAMP             DEFAULT NOW(),
                       removed    BOOLEAN      NOT NULL DEFAULT FALSE,
                       username   VARCHAR(255) NOT NULL,
                       role       VARCHAR(50)  NOT NULL
);

CREATE TABLE custom_orders (
                               id         UUID PRIMARY KEY,
                               created_at TIMESTAMP            DEFAULT NOW(),
                               updated_at TIMESTAMP            DEFAULT NOW(),
                               removed    BOOLEAN     NOT NULL DEFAULT FALSE,
                               client_id  UUID        NOT NULL REFERENCES users (id),
                               manager_id UUID        NOT NULL REFERENCES users (id),
                               car_id     UUID        NOT NULL,
                               state      VARCHAR(50) NOT NULL
);


CREATE TABLE custom_order_details (
                                      order_id  UUID NOT NULL REFERENCES custom_orders (id),
                                      detail_id UUID NOT NULL,
                                      PRIMARY KEY (order_id, detail_id)
);

CREATE TABLE in_stock_orders (
                                 id         UUID PRIMARY KEY,
                                 created_at TIMESTAMP            DEFAULT NOW(),
                                 updated_at TIMESTAMP            DEFAULT NOW(),
                                 removed    BOOLEAN     NOT NULL DEFAULT FALSE,
                                 client_id  UUID        NOT NULL REFERENCES users (id),
                                 manager_id UUID        NOT NULL REFERENCES users (id),
                                 car_id     UUID        NOT NULL,
                                 state      VARCHAR(50) NOT NULL
);

CREATE TABLE test_drive_requests (
                                     id              UUID PRIMARY KEY,
                                     created_at      TIMESTAMP          DEFAULT NOW(),
                                     updated_at      TIMESTAMP          DEFAULT NOW(),
                                     removed         BOOLEAN   NOT NULL DEFAULT FALSE,
                                     client_id       UUID      NOT NULL REFERENCES users (id),
                                     car_id          UUID      NOT NULL,
                                     start_date_time TIMESTAMP NOT NULL
);