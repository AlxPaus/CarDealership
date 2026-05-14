--liquibase formatted sql
--changeset paus:001-create-tables-storage

CREATE TABLE users (
                       id         UUID PRIMARY KEY,
                       created_at TIMESTAMP             DEFAULT NOW(),
                       updated_at TIMESTAMP             DEFAULT NOW(),
                       removed    BOOLEAN      NOT NULL DEFAULT FALSE,
                       username   VARCHAR(255) NOT NULL,
                       role       VARCHAR(50)  NOT NULL
);

CREATE TABLE cars (
                      id                          UUID PRIMARY KEY,
                      created_at                  TIMESTAMP             DEFAULT NOW(),
                      updated_at                  TIMESTAMP             DEFAULT NOW(),
                      removed                     BOOLEAN      NOT NULL DEFAULT FALSE,
                      brand                       VARCHAR(255) NOT NULL,
                      model                       VARCHAR(255) NOT NULL,
                      base_price                  BIGINT       NOT NULL,
                      is_available_for_test_drive BOOLEAN      NOT NULL DEFAULT FALSE
);

CREATE TABLE details (
                         id         UUID PRIMARY KEY,
                         created_at TIMESTAMP             DEFAULT NOW(),
                         updated_at TIMESTAMP             DEFAULT NOW(),
                         removed    BOOLEAN      NOT NULL DEFAULT FALSE,
                         category   VARCHAR(255) NOT NULL,
                         name       VARCHAR(255) NOT NULL
);

CREATE TABLE detail_compatibilities (
                                        detail_id UUID         NOT NULL REFERENCES details (id),
                                        car_name  VARCHAR(255) NOT NULL,
                                        surcharge BIGINT       NOT NULL,
                                        PRIMARY KEY (detail_id, car_name)
);

CREATE TABLE car_base_details (
                                  car_id          UUID         NOT NULL REFERENCES cars (id),
                                  detail_id       UUID         NOT NULL REFERENCES details (id),
                                  detail_category VARCHAR(255) NOT NULL,
                                  PRIMARY KEY (car_id, detail_id)
);

CREATE TABLE assembly_orders (
                                 id UUID PRIMARY KEY,
                                 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                 updated_at TIMESTAMP,
                                 removed BOOLEAN NOT NULL DEFAULT FALSE,
                                 source_order_id UUID NOT NULL,
                                 status VARCHAR(50) NOT NULL
);