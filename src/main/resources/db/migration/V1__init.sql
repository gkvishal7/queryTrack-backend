CREATE SCHEMA IF NOT EXISTS queryTrack;

SET search_path TO queryTrack;

CREATE TABLE IF NOT EXISTS queryTrack.users (
    id UUID PRIMARY KEY,
    username VARCHAR(255) NOT NULL,
    email_id VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    department VARCHAR(32) NOT NULL,
    phone_number VARCHAR(32) NOT NULL UNIQUE,
    role VARCHAR(32) NOT NULL
);

CREATE TABLE IF NOT EXISTS queryTrack.queries (
    id UUID PRIMARY KEY,
    query_issue_date TIMESTAMP,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    status VARCHAR(32),
    category VARCHAR(32),
    priority VARCHAR(32),
    user_id UUID NOT NULL,
    CONSTRAINT fk_queries_user FOREIGN KEY(user_id) REFERENCES queryTrack.users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS queryTrack.refresh_tokens (
    id UUID PRIMARY KEY,
    token VARCHAR(512) NOT NULL UNIQUE,
    expiry_date TIMESTAMP NOT NULL,
    user_id UUID NOT NULL UNIQUE,
    CONSTRAINT fk_refresh_token_user FOREIGN KEY(user_id) REFERENCES queryTrack.users(id) ON DELETE CASCADE
); 