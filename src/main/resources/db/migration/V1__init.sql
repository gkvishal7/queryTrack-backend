CREATE SCHEMA IF NOT EXISTS queryTrack;

SET search_path TO queryTrack;

-- Create users table
CREATE TABLE IF NOT EXISTS queryTrack.users (
    id UUID PRIMARY KEY,
    username VARCHAR(255) NOT NULL,
    email_id VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    department VARCHAR(32) NOT NULL,
    phone_number VARCHAR(32) NOT NULL UNIQUE,
    role VARCHAR(32) NOT NULL
);

-- Create category table
CREATE TABLE IF NOT EXISTS queryTrack.category (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    icon VARCHAR(255),
    description TEXT
);

-- Insert initial categories
INSERT INTO queryTrack.category (id, name, icon, description) VALUES
(gen_random_uuid(), 'General', '📋', 'Other inquiries not covered by specific categories'),
(gen_random_uuid(), 'Finance', '💰', 'Expense reports, budget questions, payment issues, accounting'),
(gen_random_uuid(), 'Facilities', '🏢', 'Building maintenance, office supplies, workspace issues, security'),
(gen_random_uuid(), 'Human Resources', '👥', 'Policy questions, benefits, workplace issues, employment matters'),
(gen_random_uuid(), 'IT Support', '💻', 'Technical issues, software problems, hardware requests, network connectivity')
ON CONFLICT (name) DO NOTHING;

-- Create refresh_tokens table
CREATE TABLE IF NOT EXISTS queryTrack.refresh_tokens (
    id UUID PRIMARY KEY,
    token VARCHAR(512) NOT NULL UNIQUE,
    expiry_date TIMESTAMP NOT NULL,
    user_id UUID NOT NULL UNIQUE,
    CONSTRAINT fk_refresh_token_user FOREIGN KEY(user_id) REFERENCES queryTrack.users(id) ON DELETE CASCADE
);

-- Create queries table with all foreign key constraints
CREATE TABLE IF NOT EXISTS queryTrack.queries (
    id UUID PRIMARY KEY,
    query_issue_date TIMESTAMP,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    status VARCHAR(32),
    priority VARCHAR(32),
    user_id UUID NOT NULL,
    category_id UUID,
    CONSTRAINT fk_queries_user FOREIGN KEY(user_id) REFERENCES queryTrack.users(id) ON DELETE CASCADE,
    CONSTRAINT fk_queries_category FOREIGN KEY (category_id) REFERENCES queryTrack.category(id)
);
