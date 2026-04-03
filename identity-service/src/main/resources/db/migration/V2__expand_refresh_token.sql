SET search_path TO identity_service;

ALTER TABLE identity_service.refresh_tokens
    ALTER COLUMN token TYPE TEXT;
