--liquibase formatted sql

--changeset salt-caramel:4

ALTER TABLE orders_in_stock ADD COLUMN car_in_stock_id UUID;
