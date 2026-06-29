--liquibase formatted sql

--changeset salt-caramel:2

INSERT INTO details (id, detail_type, variant, price, supported_models)
VALUES
    ('cf4ebde9-6600-433a-a691-6206c1cfe500', 'WheelsInOrderEntity', '17 Standard', 0, '{"BMW":["320i"]}'),
    ('75487321-c550-402a-b73d-66b45f81ed90', 'WheelsInOrderEntity', '19 M-Sport', 95000, '{"BMW":["320i", "330i", "M340i"]}'),
    ('f3ba861a-26dd-4416-a6de-bf586e8f790c', 'WheelsInOrderEntity', '18 Aero', 45000, '{"BMW":["320i", "330i"]}'),
    ('efc4ba72-50d8-46d6-8ae1-2f042ce930b3', 'WheelsInOrderEntity', '17 Standard', 0, '{"BMW":["320i"]}'),
    ('02557718-0445-48ce-8492-9c638b0d3078', 'TransmissionInOrderEntity', 'Автоматическая 8АТ', 0, '{"BMW":["320i", "330i"]}'),
    ('9edf04cf-0120-4939-9396-5b8aa5cbe4fc','RudderInOrderEntity', 'Спортивный кожаный (Standard)', 0, '{"BMW":["320i", "330i"]}'),
    ('0bfd796f-ae4a-49a6-a225-026e68215782','InteriorInOrderEntity', 'Тканевый Graphite', 0, '{"BMW":["320i"]}'),
    ('6e15e963-1bc4-45b5-8d01-fc1f0d372d8d','TransmissionInOrderEntity', 'Механическая 6МТ', -30000, '{"BMW":["320i", "330i"]}'),
    ('e137d026-a0fb-44e7-b04d-4ded138ffc50','RudderInOrderEntity', 'M-sport с подогревом', 25000, '{"BMW":["320i", "330i", "M340i"]}'),
    ('3b18c559-957c-47ee-a206-385c9f92ee03','InteriorInOrderEntity', 'Кожаный Dakota', 110000, '{"BMW":["320i", "330i"]}'),
    ('cb140cca-6390-4775-9877-011fec805aeb','InteriorInOrderEntity', 'Спортивный Performance', 160000, '{"BMW":["330i", "M340i"]}');

INSERT INTO configurations (id, is_default)
VALUES
    ('2d178bbb-3582-469a-b8fb-cdf54aad772a', true);

INSERT INTO configuration_detail_relation(configuration_id, detail_id, details_key)
VALUES
    ('2d178bbb-3582-469a-b8fb-cdf54aad772a', 'cf4ebde9-6600-433a-a691-6206c1cfe500', 'WheelsInOrderEntity'),
    ('2d178bbb-3582-469a-b8fb-cdf54aad772a', '02557718-0445-48ce-8492-9c638b0d3078', 'TransmissionInOrderEntity'),
    ('2d178bbb-3582-469a-b8fb-cdf54aad772a', '9edf04cf-0120-4939-9396-5b8aa5cbe4fc', 'RudderInOrderEntity'),
    ('2d178bbb-3582-469a-b8fb-cdf54aad772a', '0bfd796f-ae4a-49a6-a225-026e68215782', 'InteriorInOrderEntity');


INSERT INTO cars_in_stock(id, price, brand, model, bodywork, fuel_type, engine_power, engine_capacity, gear_shift_box, vehicle_drive, color, base_configuration_id, configuration_id)
VALUES
    ('c71f5536-6e4f-461b-98fd-b330d2daa4e9', 1000000, 'BMW', '320i', 'седан', 'бензин', 222, 1.5, 'механическая', 'передний', 'чёрный', '2d178bbb-3582-469a-b8fb-cdf54aad772a', '2d178bbb-3582-469a-b8fb-cdf54aad772a');
