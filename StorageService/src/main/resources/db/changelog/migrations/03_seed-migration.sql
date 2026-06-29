--liquibase formatted sql

--changeset salt-caramel:2

INSERT INTO details (id, detail_type, variant, price, supported_models, remains, reserve)
VALUES
    ('cf4ebde9-6600-433a-a691-6206c1cfe500', 'WheelsInWarehouseEntity', '17 Standard', 0, '{"BMW":["320i"]}', 15, 0),
    ('75487321-c550-402a-b73d-66b45f81ed90', 'WheelsInWarehouseEntity', '19 M-Sport', 95000, '{"BMW":["320i", "330i", "M340i"]}', 15, 0),
    ('f3ba861a-26dd-4416-a6de-bf586e8f790c', 'WheelsInWarehouseEntityls', '18 Aero', 45000, '{"BMW":["320i", "330i"]}', 15, 0),
    ('efc4ba72-50d8-46d6-8ae1-2f042ce930b3', 'WheelsInWarehouseEntity', '17 Standard', 0, '{"BMW":["320i"]}', 15, 0),
    ('02557718-0445-48ce-8492-9c638b0d3078', 'TransmissionInWarehouseEntity', 'Автоматическая 8АТ', 0, '{"BMW":["320i", "330i"]}', 15, 0),
    ('9edf04cf-0120-4939-9396-5b8aa5cbe4fc','RudderInWarehouseEntity', 'Спортивный кожаный (Standard)', 0, '{"BMW":["320i", "330i"]}', 15, 0),
    ('0bfd796f-ae4a-49a6-a225-026e68215782','InteriorInWarehouseEntity', 'Тканевый Graphite', 0, '{"BMW":["320i"]}', 15, 0),
    ('6e15e963-1bc4-45b5-8d01-fc1f0d372d8d','TransmissionInWarehouseEntity', 'Механическая 6МТ', -30000, '{"BMW":["320i", "330i"]}', 15, 0),
    ('e137d026-a0fb-44e7-b04d-4ded138ffc50','RudderInWarehouseEntity', 'M-sport с подогревом', 25000, '{"BMW":["320i", "330i", "M340i"]}', 15, 0),
    ('3b18c559-957c-47ee-a206-385c9f92ee03','InteriorInWarehouseEntity', 'Кожаный Dakota', 110000, '{"BMW":["320i", "330i"]}', 15, 0),
    ('cb140cca-6390-4775-9877-011fec805aeb','InteriorInWarehouseEntity', 'Спортивный Performance', 160000, '{"BMW":["330i", "M340i"]}', 15, 0);


INSERT INTO configurations (id)
VALUES
    ('2d178bbb-3582-469a-b8fb-cdf54aad772a');

INSERT INTO configuration_detail_relation(configuration_id, detail_id, details_key)
VALUES
    ('2d178bbb-3582-469a-b8fb-cdf54aad772a', 'cf4ebde9-6600-433a-a691-6206c1cfe500', 'WheelsInWarehouseEntity'),
    ('2d178bbb-3582-469a-b8fb-cdf54aad772a', '02557718-0445-48ce-8492-9c638b0d3078', 'TransmissionInWarehouseEntity'),
    ('2d178bbb-3582-469a-b8fb-cdf54aad772a', '9edf04cf-0120-4939-9396-5b8aa5cbe4fc', 'RudderInWarehouseEntity'),
    ('2d178bbb-3582-469a-b8fb-cdf54aad772a', '0bfd796f-ae4a-49a6-a225-026e68215782', 'InteriorInWarehouseEntity');

INSERT INTO cars_in_stock(id, price, brand, model, bodywork, fuel_type, engine_power, engine_capacity, gear_shift_box, vehicle_drive, color, base_configuration_id, remains, reserve)
VALUES
    ('c71f5536-6e4f-461b-98fd-b330d2daa4e9', 1000000, 'BMW', '320i', 'седан', 'бензин', 222, 1.5, 'механическая', 'передний', 'чёрный', '2d178bbb-3582-469a-b8fb-cdf54aad772a', 3, 0)
