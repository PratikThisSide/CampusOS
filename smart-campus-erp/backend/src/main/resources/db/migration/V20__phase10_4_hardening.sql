-- V20__phase10_4_hardening.sql
-- Production Hardening for Phase 10.4: Autonomous Academic Results, Progression & Transcript Intelligence

-- 1. Enable lifecycle-level audit logging for exams (CALCULATE, SUBMIT, APPROVE, PUBLISH, LOCK)
ALTER TABLE exam_result_audits ALTER COLUMN student_id DROP NOT NULL;

-- 2. Add SHA-256 Cryptographic Hash to Transcript Versions
ALTER TABLE transcript_versions ADD COLUMN IF NOT EXISTS sha256_hash VARCHAR(64);

-- Populate existing transcript versions with deterministic hash
UPDATE transcript_versions 
SET sha256_hash = encode(sha256((student_id::text || ':' || version_number::text || ':' || verification_code || ':' || cgpa::text)::bytea), 'hex') 
WHERE sha256_hash IS NULL;

ALTER TABLE transcript_versions ALTER COLUMN sha256_hash SET NOT NULL;

-- 3. Enforce Invariant: At most ONE official transcript version can exist per student
WITH ranked_officials AS (
    SELECT id, ROW_NUMBER() OVER (PARTITION BY student_id ORDER BY version_number DESC, generated_at DESC) as rn
    FROM transcript_versions
    WHERE is_official = TRUE
)
UPDATE transcript_versions
SET is_official = FALSE, is_invalidated = TRUE, invalidation_reason = 'Superseded during database hardening'
WHERE id IN (SELECT id FROM ranked_officials WHERE rn > 1);

CREATE UNIQUE INDEX IF NOT EXISTS uq_student_official_transcript 
ON transcript_versions (student_id) 
WHERE (is_official = TRUE);

-- 4. Enforce Invariant: At most ONE active assessment scheme per course and academic term
WITH ranked_schemes AS (
    SELECT id, ROW_NUMBER() OVER (PARTITION BY course_id, academic_term_id ORDER BY created_at DESC) as rn
    FROM assessment_schemes
    WHERE status = 'ACTIVE' AND course_id IS NOT NULL AND academic_term_id IS NOT NULL
)
UPDATE assessment_schemes
SET status = 'INACTIVE'
WHERE id IN (SELECT id FROM ranked_schemes WHERE rn > 1);

CREATE UNIQUE INDEX IF NOT EXISTS uq_active_scheme_per_course_term 
ON assessment_schemes (course_id, academic_term_id) 
WHERE (status = 'ACTIVE');

-- 5. Optimistic Locking support for concurrent workflow and assessment actions
ALTER TABLE exams ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE assessment_schemes ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;
