-- Clean production install derived from db/migration/V27__temporary_password_change_required.sql; data mutations omitted.
ALTER TABLE users
    ADD COLUMN must_change_password BOOLEAN NOT NULL DEFAULT FALSE;
