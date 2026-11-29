-- Clean production install derived from db/migration/V29__password_history.sql; data mutations omitted.
CREATE TABLE user_password_history (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_user_password_history_recent ON user_password_history(user_id, created_at DESC);
