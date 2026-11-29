-- Clean production install derived from db/migration/V4__add_users_table.sql; data mutations omitted.
-- Users table for Spring Security authentication
CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    student_id UUID REFERENCES students(id),
    faculty_id UUID REFERENCES faculty(id),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Indexes
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_student ON users(student_id) WHERE student_id IS NOT NULL;
CREATE INDEX idx_users_faculty ON users(faculty_id) WHERE faculty_id IS NOT NULL;