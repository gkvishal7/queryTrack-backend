CREATE SCHEMA IF NOT EXISTS identity_service;
SET search_path TO identity_service;

CREATE TABLE IF NOT EXISTS identity_service.users (
    id UUID PRIMARY KEY,
    username VARCHAR(255) NOT NULL,
    email_id VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    department VARCHAR(32) NOT NULL,
    phone_number VARCHAR(32) NOT NULL UNIQUE,
    role VARCHAR(32) NOT NULL
);

CREATE TABLE IF NOT EXISTS identity_service.refresh_tokens (
    id UUID PRIMARY KEY,
    token VARCHAR(512) NOT NULL UNIQUE,
    expiry_date TIMESTAMP NOT NULL,
    user_id UUID NOT NULL UNIQUE,
    CONSTRAINT fk_refresh_token_user FOREIGN KEY(user_id) REFERENCES identity_service.users(id) ON DELETE CASCADE
);
