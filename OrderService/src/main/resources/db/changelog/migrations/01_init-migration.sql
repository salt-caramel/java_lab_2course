--liquibase formatted sql

--changeset salt-caramel:1

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE IF NOT EXISTS details(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    removed BOOLEAN DEFAULT FALSE,
    detail_type TEXT,
    variant TEXT,
    price NUMERIC(20, 2),
    supported_models TEXT
);

CREATE TABLE IF NOT EXISTS configurations(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    removed BOOLEAN DEFAULT FALSE,
    is_default BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS configuration_detail_relation(
    configuration_id UUID REFERENCES configurations(id),
    detail_id UUID REFERENCES details(id),
    details_key TEXT,

    CONSTRAINT pk_configuration_detail_relation
    PRIMARY KEY (configuration_id, details_key)
);

CREATE TABLE IF NOT EXISTS cars_in_stock(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    removed BOOLEAN DEFAULT FALSE,
    price NUMERIC(20, 2),
    brand TEXT,
    model TEXT,
    bodywork TEXT,
    fuel_type TEXT,
    engine_power DOUBLE PRECISION,
    engine_capacity DOUBLE PRECISION,
    gear_shift_box TEXT,
    vehicle_drive TEXT,
    color TEXT,

    base_configuration_id UUID REFERENCES configurations(id),
    configuration_id UUID REFERENCES configurations(id)
);

CREATE TABLE IF NOT EXISTS cars_in_orders(
     id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
     updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
     removed BOOLEAN DEFAULT FALSE,
     price NUMERIC(20, 2),
     brand TEXT,
     model TEXT,
     bodywork TEXT,
     fuel_type TEXT,
     engine_power DOUBLE PRECISION,
     engine_capacity DOUBLE PRECISION,
     gear_shift_box TEXT,
     vehicle_drive TEXT,
     color TEXT,

     base_configuration_id UUID REFERENCES configurations(id),
     configuration_id UUID REFERENCES configurations(id)
);

CREATE TABLE IF NOT EXISTS test_drive_cars(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    removed BOOLEAN DEFAULT FALSE,
    car_id UUID UNIQUE REFERENCES cars_in_stock(id)
);

CREATE TABLE IF NOT EXISTS test_drive_requests(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    removed BOOLEAN DEFAULT FALSE,
    client_id UUID,
    test_drive_car_id UUID UNIQUE REFERENCES test_drive_cars(id),
    date_and_time TIMESTAMP
);

CREATE TABLE IF NOT EXISTS orders_in_stock(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    removed BOOLEAN DEFAULT FALSE,
    client_id UUID,
    manager_id UUID,
    car_id UUID UNIQUE REFERENCES cars_in_orders(id),
    price NUMERIC(20, 2),
    state TEXT
);

CREATE TABLE IF NOT EXISTS orders_with_specific_configuration(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    removed BOOLEAN DEFAULT FALSE,
    client_id UUID,
    manager_id UUID,
    car_id UUID UNIQUE REFERENCES cars_in_orders(id),
    price NUMERIC(20, 2),
    state TEXT
);

CREATE TABLE  IF NOT EXISTS events(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    removed BOOLEAN DEFAULT FALSE,
    type TEXT,
    subtype TEXT,
    payload TEXT,
    status TEXT
)
