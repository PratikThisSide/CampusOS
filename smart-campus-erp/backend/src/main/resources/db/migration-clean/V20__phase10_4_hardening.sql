-- Clean production install derived from db/migration/V20__phase10_4_hardening.sql; data mutations omitted.
-- V20__phase10_4_hardening.sql
-- Production Hardening for Phase 10.4: Autonomous Academic Results, Progression & Transcript Intelligence

-- 1. Enable lifecycle-level audit logging for exams (CALCULATE, SUBMIT, APPROVE, PUBLISH, LOCK)
ALTER TABLE exam_result_audits ALTER COLUMN student_id DROP NOT NULL;

-- 2. Add SHA-256 Cryptographic Hash to Transcript Versions
ALTER TABLE transcript_versions ADD COLUMN IF NOT EXISTS sha256_hash VARCHAR(64);

ALTER TABLE transcript_versions ALTER COLUMN sha256_hash SET NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uq_student_official_transcript 
ON transcript_versions (student_id) 
WHERE (is_official = TRUE);

CREATE UNIQUE INDEX IF NOT EXISTS uq_active_scheme_per_course_term 
ON assessment_schemes (course_id, academic_term_id) 
WHERE (status = 'ACTIVE');

-- 5. Optimistic Locking support for concurrent workflow and assessment actions
ALTER TABLE exams ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE assessment_schemes ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;
