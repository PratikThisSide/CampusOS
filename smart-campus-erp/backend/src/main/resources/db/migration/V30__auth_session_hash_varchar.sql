ALTER TABLE auth_sessions
    ALTER COLUMN refresh_token_hash TYPE VARCHAR(64)
    USING RTRIM(refresh_token_hash);
