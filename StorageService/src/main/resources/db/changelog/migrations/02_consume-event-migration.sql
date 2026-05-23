--liquibase formatted sql

--changeset salt-caramel:2

CREATE TABLE IF NOT EXISTS consume_events(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    processed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    removed BOOLEAN DEFAULT FALSE,
    status TEXT
)