--liquibase formatted sql

--changeset salt-caramel:3

ALTER TABLE orders_with_specific_configuration ADD COLUMN car_in_stock_id UUID;
