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

-- Seed admin user (password: admin123 - BCrypt hash)
INSERT INTO users (username, email, password_hash, role, enabled)
VALUES ('admin', 'admin@campus.edu', '$2a$10$2SmaxRXjtuI5Q/HGQLV./.Pd.tbbSrFM26MLxV6QygIGFPN1XpMV6', 'ADMIN', TRUE)
ON CONFLICT (username) DO NOTHING;

-- Seed faculty user (password: faculty123)
INSERT INTO users (username, email, password_hash, role, enabled)
VALUES ('faculty1', 'faculty1@campus.edu', '$2a$10$xtHgAI387jMd/R22MJNgDucBwzFVxtNJV2ZK53ecR6oV5yacR2o6y', 'FACULTY', TRUE)
ON CONFLICT (username) DO NOTHING;

-- Seed student user (password: student123)
INSERT INTO users (username, email, password_hash, role, enabled)
VALUES ('student1', 'student1@campus.edu', '$2a$10$Vu9zvGLsQKL6DjZOtBcbS.qxFGdzvE9sJCXnpgllbOMRwSHO6Bfmu', 'STUDENT', TRUE)
ON CONFLICT (username) DO NOTHING;