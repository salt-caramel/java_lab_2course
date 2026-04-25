--liquibase formatted sql

--changeset salt-caramel:2

INSERT INTO details (detail_type, variant, price, supported_models)
VALUES
    ('Wheels', '17 Standard', 0, '{"BMW":["320i"]}'),
    ('Wheels', '19 M-Sport', 95000, '{"BMW":["320i", "330i", "M340i"]}'),
    ('Wheels', '18 Aero', 45000, '{"BMW":["320i", "330i"]}'),
    ('Wheels', '17 Standard', 0, '{"BMW":["320i"]}'),
    ('Transmission', 'Автоматическая 8АТ', 0, '{"BMW":["320i", "330i"]}'),
    ('Rudder', 'Спортивный кожаный (Standard)', 0, '{"BMW":["320i", "330i"]}'),
    ('Interior', 'Тканевый Graphite', 0, '{"BMW":["320i"]}'),
    ('Transmission', 'Механическая 6МТ', -30000, '{"BMW":["320i", "330i"]}'),
    ('Rudder', 'M-sport с подогревом', 25000, '{"BMW":["320i", "330i", "M340i"]}'),
    ('Interior', 'Кожаный Dakota', 110000, '{"BMW":["320i", "330i"]}'),
    ('Interior', 'Спортивный Performance', 160000, '{"BMW":["330i", "M340i"]}');