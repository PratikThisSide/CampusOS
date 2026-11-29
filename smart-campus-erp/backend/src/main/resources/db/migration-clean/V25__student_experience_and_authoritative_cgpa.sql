-- Clean production install derived from db/migration/V25__student_experience_and_authoritative_cgpa.sql; data mutations omitted.
-- ======================================================================
-- CampusOS: Student Experience Restructure & Authoritative CGPA Engine
-- Migration: V25__student_experience_and_authoritative_cgpa.sql
-- ======================================================================

-- 1. Grading policies evolution (versioning and active status)
ALTER TABLE grading_policies
    ADD COLUMN IF NOT EXISTS is_active BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN IF NOT EXISTS policy_version VARCHAR(20) NOT NULL DEFAULT '2024-V1';

-- Drop single-column unique constraint on grade if exists to allow versioning
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'grading_policies_grade_key'
    ) THEN
        ALTER TABLE grading_policies DROP CONSTRAINT grading_policies_grade_key;
    END IF;
END $$;

CREATE UNIQUE INDEX IF NOT EXISTS uq_grading_policies_grade_version ON grading_policies(grade, policy_version);

-- 3. Exam Results Evolution (Attempt Tracking & Academic Metadata)
ALTER TABLE exam_results
    ADD COLUMN IF NOT EXISTS attempt_number INT NOT NULL DEFAULT 1,
    ADD COLUMN IF NOT EXISTS attempt_type VARCHAR(20) NOT NULL DEFAULT 'CA',
    ADD COLUMN IF NOT EXISTS attempt_flag VARCHAR(10),
    ADD COLUMN IF NOT EXISTS is_cleared_backlog BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS is_grade_improvement BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS effective_for_cgpa BOOLEAN NOT NULL DEFAULT TRUE;

CREATE INDEX IF NOT EXISTS idx_exam_results_effective ON exam_results(student_id, effective_for_cgpa);
CREATE INDEX IF NOT EXISTS idx_exam_results_attempt ON exam_results(student_id, attempt_number);

-- 4. Student Documents Evolution (Expiry Tracking)
ALTER TABLE student_documents
    ADD COLUMN IF NOT EXISTS expiry_date DATE;

CREATE INDEX IF NOT EXISTS idx_student_docs_expiry ON student_documents(expiry_date);
