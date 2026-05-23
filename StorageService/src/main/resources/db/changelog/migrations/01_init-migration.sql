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
    supported_models TEXT,
    remains integer,
    reserve integer
);

CREATE TABLE IF NOT EXISTS configurations(
     id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
     updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
     removed BOOLEAN DEFAULT FALSE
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

    remains integer,
    reserve integer
);

CREATE TABLE IF NOT EXISTS assembly_orders_in_stock(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    removed BOOLEAN DEFAULT FALSE,
    source_order_id UUID,
    warehouse_admin_id UUID,
    car_id UUID REFERENCES cars_in_stock(id),
    state TEXT,
    type TEXT
);

CREATE TABLE IF NOT EXISTS assembly_orders_with_specific_configuration(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    removed BOOLEAN DEFAULT FALSE,
    source_order_id UUID,
    warehouse_admin_id UUID,
    car_id UUID REFERENCES cars_in_stock(id),
    configuration_id UUID REFERENCES configurations(id),
    state TEXT,
    type TEXT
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