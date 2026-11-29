-- Clean production install derived from db/migration/V16__faculty_course_assignments_and_hardening.sql; data mutations omitted.
-- V16__faculty_course_assignments_and_hardening.sql
-- 1. Create faculty_course_assignments table
CREATE TABLE IF NOT EXISTS faculty_course_assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    faculty_id UUID NOT NULL REFERENCES faculty(id) ON DELETE CASCADE,
    course_id UUID NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    section_id UUID NOT NULL REFERENCES sections(id) ON DELETE CASCADE,
    academic_term_id UUID NOT NULL REFERENCES academic_terms(id) ON DELETE CASCADE,
    academic_year VARCHAR(9) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_fac_course_sec_term UNIQUE (faculty_id, course_id, section_id, academic_term_id)
);

CREATE INDEX IF NOT EXISTS idx_fca_faculty ON faculty_course_assignments(faculty_id);
CREATE INDEX IF NOT EXISTS idx_fca_course_section ON faculty_course_assignments(course_id, section_id);
CREATE INDEX IF NOT EXISTS idx_fca_term ON faculty_course_assignments(academic_term_id);
CREATE INDEX IF NOT EXISTS idx_fca_active ON faculty_course_assignments(active);

-- 2. Performance Indexes for Student Queries
CREATE INDEX IF NOT EXISTS idx_students_search_composite ON students(enrollment_no, last_name, first_name);
CREATE INDEX IF NOT EXISTS idx_students_dept_sem_sec ON students(department_id, semester, section);
