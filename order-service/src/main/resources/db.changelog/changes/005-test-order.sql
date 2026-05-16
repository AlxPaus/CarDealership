--changeset paus:005-insert-test-order

INSERT INTO users (id, username, role)
VALUES ('89bf663a-c5e9-4fd8-8e4f-fbcbd8f7d381', 'testuser', 'USER')
    ON CONFLICT (id) DO NOTHING;

INSERT INTO custom_orders (id, client_id, manager_id, car_id, state)
VALUES (
           'e423e0b8-8abb-47c4-8e68-488fc7b55e9d',
           '89bf663a-c5e9-4fd8-8e4f-fbcbd8f7d381',
           '22222222-2222-2222-2222-222222222222',
           gen_random_uuid(),
           'WAITING_FOR_PAYMENT'
       );