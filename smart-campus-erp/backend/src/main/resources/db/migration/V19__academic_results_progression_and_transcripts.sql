-- V19__academic_results_progression_and_transcripts.sql
-- Autonomous Academic Results, Progression & Transcript Intelligence Domain

-- 1. Assessment Schemes (Configurable per Course / Term / Program)
CREATE TABLE IF NOT EXISTS assessment_schemes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL,
    course_id UUID REFERENCES courses(id) ON DELETE CASCADE,
    academic_term_id UUID REFERENCES academic_terms(id) ON DELETE CASCADE,
    program_id UUID,
    total_weight DOUBLE PRECISION NOT NULL DEFAULT 100.0,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', -- 'ACTIVE', 'INACTIVE', 'ARCHIVED'
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_assessment_schemes_course ON assessment_schemes(course_id);
CREATE INDEX IF NOT EXISTS idx_assessment_schemes_term ON assessment_schemes(academic_term_id);
CREATE INDEX IF NOT EXISTS idx_assessment_schemes_status ON assessment_schemes(status);

-- 2. Assessment Components (Internal, Practical, Mid-Term, End-Semester, etc.)
CREATE TABLE IF NOT EXISTS assessment_components (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    scheme_id UUID NOT NULL REFERENCES assessment_schemes(id) ON DELETE CASCADE,
    name VARCHAR(50) NOT NULL,
    component_type VARCHAR(30) NOT NULL, -- 'INTERNAL', 'MIDTERM', 'ASSIGNMENT', 'PRACTICAL', 'PROJECT', 'VIVA', 'END_SEMESTER', 'OTHER'
    weightage DOUBLE PRECISION NOT NULL, -- e.g. 30.0 for 30%
    max_marks DOUBLE PRECISION NOT NULL DEFAULT 100.0,
    passing_marks DOUBLE PRECISION NOT NULL DEFAULT 40.0,
    display_order INT NOT NULL DEFAULT 1,
    is_mandatory BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_scheme_component_name UNIQUE (scheme_id, name)
);

CREATE INDEX IF NOT EXISTS idx_assessment_components_scheme ON assessment_components(scheme_id);
CREATE INDEX IF NOT EXISTS idx_assessment_components_type ON assessment_components(component_type);

-- 3. Student Assessment Marks (Component-level granular marks)
CREATE TABLE IF NOT EXISTS student_assessment_marks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    component_id UUID NOT NULL REFERENCES assessment_components(id) ON DELETE CASCADE,
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    course_id UUID NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    academic_term_id UUID NOT NULL REFERENCES academic_terms(id) ON DELETE CASCADE,
    marks_obtained DOUBLE PRECISION,
    max_marks DOUBLE PRECISION NOT NULL,
    percentage DOUBLE PRECISION,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT', -- 'DRAFT', 'SUBMITTED', 'VERIFIED', 'LOCKED'
    remarks VARCHAR(255),
    entered_by UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_component_student_mark UNIQUE (component_id, student_id)
);

CREATE INDEX IF NOT EXISTS idx_student_assessment_marks_comp ON student_assessment_marks(component_id);
CREATE INDEX IF NOT EXISTS idx_student_assessment_marks_stud ON student_assessment_marks(student_id);
CREATE INDEX IF NOT EXISTS idx_student_assessment_marks_course ON student_assessment_marks(course_id);
CREATE INDEX IF NOT EXISTS idx_student_assessment_marks_term ON student_assessment_marks(academic_term_id);

-- 4. Academic Progression (Evaluated per student per semester)
CREATE TABLE IF NOT EXISTS academic_progressions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    academic_term_id UUID NOT NULL REFERENCES academic_terms(id) ON DELETE CASCADE,
    current_semester INT NOT NULL,
    total_earned_credits INT NOT NULL DEFAULT 0,
    required_credits INT NOT NULL DEFAULT 0,
    cumulative_cgpa DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    active_backlogs_count INT NOT NULL DEFAULT 0,
    progression_status VARCHAR(30) NOT NULL DEFAULT 'ELIGIBLE', -- 'ELIGIBLE', 'CONDITIONALLY_ELIGIBLE', 'AT_RISK', 'NOT_ELIGIBLE'
    remarks TEXT,
    calculated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_student_term_progression UNIQUE (student_id, academic_term_id)
);

CREATE INDEX IF NOT EXISTS idx_academic_prog_student ON academic_progressions(student_id);
CREATE INDEX IF NOT EXISTS idx_academic_prog_status ON academic_progressions(progression_status);

-- 5. Versioned Student Transcripts
CREATE TABLE IF NOT EXISTS transcript_versions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    version_number INT NOT NULL DEFAULT 1,
    verification_code VARCHAR(64) NOT NULL UNIQUE,
    total_credits_attempted INT NOT NULL DEFAULT 0,
    total_credits_earned INT NOT NULL DEFAULT 0,
    cgpa DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    overall_standing VARCHAR(30) NOT NULL DEFAULT 'GOOD',
    is_official BOOLEAN NOT NULL DEFAULT TRUE,
    is_invalidated BOOLEAN NOT NULL DEFAULT FALSE,
    invalidation_reason TEXT,
    generated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_student_transcript_version UNIQUE (student_id, version_number)
);

CREATE INDEX IF NOT EXISTS idx_transcript_student ON transcript_versions(student_id);
CREATE INDEX IF NOT EXISTS idx_transcript_code ON transcript_versions(verification_code);
CREATE INDEX IF NOT EXISTS idx_transcript_official ON transcript_versions(is_official, is_invalidated);

-- 6. Academic Anomalies (Deterministic detection + AI analysis tracking)
CREATE TABLE IF NOT EXISTS academic_anomalies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    exam_id UUID REFERENCES exams(id) ON DELETE CASCADE,
    course_id UUID REFERENCES courses(id) ON DELETE CASCADE,
    academic_term_id UUID REFERENCES academic_terms(id) ON DELETE CASCADE,
    anomaly_type VARCHAR(50) NOT NULL, -- 'HIGH_FAILURE_RATE', 'ABNORMAL_AVERAGE', 'SCORE_CONCENTRATION', 'MISSING_MARKS', 'DISTRIBUTION_DEVIATION'
    severity VARCHAR(20) NOT NULL DEFAULT 'MEDIUM', -- 'LOW', 'MEDIUM', 'HIGH', 'CRITICAL'
    description TEXT NOT NULL,
    signals TEXT,
    ai_recommendation VARCHAR(50), -- 'ADMINISTRATIVE_REVIEW', 'FACULTY_RECHECK', 'APPROVE_WITH_FLAG', 'NORMAL'
    ai_confidence DOUBLE PRECISION,
    ai_reason TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'DETECTED', -- 'DETECTED', 'UNDER_REVIEW', 'RESOLVED', 'DISMISSED'
    resolved_by UUID REFERENCES users(id) ON DELETE SET NULL,
    resolution_notes TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_academic_anomalies_exam ON academic_anomalies(exam_id);
CREATE INDEX IF NOT EXISTS idx_academic_anomalies_course ON academic_anomalies(course_id);
CREATE INDEX IF NOT EXISTS idx_academic_anomalies_severity ON academic_anomalies(severity);
CREATE INDEX IF NOT EXISTS idx_academic_anomalies_status ON academic_anomalies(status);

-- 7. Seed standard default assessment scheme for existing courses
WITH first_term AS (
    SELECT id FROM academic_terms WHERE active = TRUE LIMIT 1
),
sample_courses AS (
    SELECT id FROM courses LIMIT 5
)
INSERT INTO assessment_schemes (name, course_id, academic_term_id, total_weight, status)
SELECT 
    'Standard Tier-1 Assessment Scheme',
    c.id,
    t.id,
    100.0,
    'ACTIVE'
FROM sample_courses c
CROSS JOIN first_term t
ON CONFLICT DO NOTHING;

-- Seed components for inserted schemes: Internal 30%, Practical 20%, End Semester 50%
INSERT INTO assessment_components (scheme_id, name, component_type, weightage, max_marks, passing_marks, display_order)
SELECT s.id, 'Internal Continuous Assessment', 'INTERNAL', 30.0, 100.0, 40.0, 1
FROM assessment_schemes s
ON CONFLICT (scheme_id, name) DO NOTHING;

INSERT INTO assessment_components (scheme_id, name, component_type, weightage, max_marks, passing_marks, display_order)
SELECT s.id, 'Practical & Laboratory Viva', 'PRACTICAL', 20.0, 50.0, 20.0, 2
FROM assessment_schemes s
ON CONFLICT (scheme_id, name) DO NOTHING;

INSERT INTO assessment_components (scheme_id, name, component_type, weightage, max_marks, passing_marks, display_order)
SELECT s.id, 'End-Semester Final Examination', 'END_SEMESTER', 50.0, 100.0, 40.0, 3
FROM assessment_schemes s
ON CONFLICT (scheme_id, name) DO NOTHING;
