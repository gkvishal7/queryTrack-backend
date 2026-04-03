CREATE SCHEMA IF NOT EXISTS query_service;
SET search_path TO query_service;

CREATE TABLE IF NOT EXISTS query_service.category (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    icon VARCHAR(255),
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO query_service.category (id, name, icon, description)
VALUES
(gen_random_uuid(), 'General', '📋', 'Other inquiries not covered by specific categories'),
(gen_random_uuid(), 'Finance', '💰', 'Expense reports, budget questions, payment issues, accounting'),
(gen_random_uuid(), 'Facilities', '🏢', 'Building maintenance, office supplies, workspace issues, security'),
(gen_random_uuid(), 'Human Resources', '👥', 'Policy questions, benefits, workplace issues, employment matters'),
(gen_random_uuid(), 'IT Support', '💻', 'Technical issues, software problems, hardware requests, network connectivity')
ON CONFLICT (name) DO NOTHING;

CREATE TABLE IF NOT EXISTS query_service.queries (
    id UUID PRIMARY KEY,
    query_issue_date TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    status VARCHAR(32) NOT NULL,
    priority VARCHAR(32) NOT NULL,
    created_by UUID NOT NULL,
    created_by_email VARCHAR(255) NOT NULL,
    category_id UUID NOT NULL,
    CONSTRAINT fk_queries_category FOREIGN KEY (category_id) REFERENCES query_service.category(id)
);
