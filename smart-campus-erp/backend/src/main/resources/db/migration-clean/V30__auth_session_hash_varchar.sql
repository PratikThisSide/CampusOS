-- Clean production install derived from db/migration/V30__auth_session_hash_varchar.sql; data mutations omitted.
ALTER TABLE auth_sessions
    ALTER COLUMN refresh_token_hash TYPE VARCHAR(64)
    USING RTRIM(refresh_token_hash);
