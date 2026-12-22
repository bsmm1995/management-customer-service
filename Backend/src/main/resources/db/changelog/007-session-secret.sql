--liquibase formatted sql

--changeset customer-service:007-session-secret
-- Sessions opened before this change have no secret. They stay valid until they expire but cannot be restored.
ALTER TABLE sessions ADD COLUMN secret_digest text UNIQUE;
