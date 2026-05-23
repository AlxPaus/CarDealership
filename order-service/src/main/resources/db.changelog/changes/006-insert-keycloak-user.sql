--changeset paus:006-insert-keycloak-user

INSERT INTO users (id, username, role)
VALUES ('69110042-a7b2-4e4c-ab89-00b2f9d138f2', 'postman_user', 'CLIENT')
    ON CONFLICT (id) DO NOTHING;