-- Clean production install derived from db/migration/V31__admin_mfa_and_recovery_codes.sql; data mutations omitted.
ALTER TABLE users ADD COLUMN mfa_secret VARCHAR(300);
ALTER TABLE users ADD COLUMN mfa_enabled BOOLEAN NOT NULL DEFAULT FALSE;

CREATE TABLE mfa_recovery_codes (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    code_hash VARCHAR(64) NOT NULL UNIQUE,
    used_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_mfa_recovery_codes_user ON mfa_recovery_codes(user_id, used_at);
