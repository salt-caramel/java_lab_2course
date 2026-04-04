--liquibase formatted sql

--changeset salt-caramel:1

CREATE TABLE IF NOT EXISTS car_dealership_managers(
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    removed BOOLEAN,
    name TEXT
);

CREATE TABLE IF NOT EXISTS clients(
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    removed BOOLEAN,
    name TEXT
);

CREATE TABLE IF NOT EXISTS warehouse_administrator(
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    removed BOOLEAN,
    name TEXT
);

CREATE TABLE IF NOT EXISTS system_administrator(
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    removed BOOLEAN,
    name TEXT
);

CREATE TABLE IF NOT EXISTS details(
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    removed BOOLEAN,
    detail_type TEXT,
    variant TEXT,
    price NUMERIC(20, 2),
    supported_models TEXT
);

CREATE TABLE IF NOT EXISTS configurations(
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    removed BOOLEAN
);

CREATE TABLE IF NOT EXISTS configuration_detail_relation(
    configuration_id UUID REFERENCES configurations(id),
    detail_id UUID REFERENCES details(id),
    details_key TEXT,

    CONSTRAINT pk_configuration_detail_relation
            PRIMARY KEY (configuration_id, details_key)
);

CREATE TABLE IF NOT EXISTS cars_in_orders(
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    removed BOOLEAN,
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

CREATE TABLE IF NOT EXISTS cars_in_stock(
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    removed BOOLEAN,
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
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    removed BOOLEAN,
    car_id UUID UNIQUE REFERENCES cars_in_stock(id)
);

CREATE TABLE IF NOT EXISTS test_drive_requests(
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    removed BOOLEAN,
    client_id UUID REFERENCES clients(id),
    test_drive_car_id UUID UNIQUE REFERENCES test_drive_cars(id),
    date_and_time TIMESTAMP
);

CREATE TABLE IF NOT EXISTS orders_in_stock(
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    removed BOOLEAN,
    client_id UUID REFERENCES clients(id),
    manager_id UUID REFERENCES car_dealership_managers(id),
    car_id UUID UNIQUE REFERENCES cars_in_orders(id),
    price NUMERIC(20, 2),
    state_enum TEXT
);


CREATE TABLE IF NOT EXISTS orders_with_specific_configuration(
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    removed BOOLEAN,
    client_id UUID REFERENCES clients(id),
    manager_id UUID REFERENCES car_dealership_managers(id),
    car_id UUID UNIQUE REFERENCES cars_in_orders(id),
    price NUMERIC(20, 2),
    state_enum TEXT
);










