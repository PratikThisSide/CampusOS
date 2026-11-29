-- ======================================================================
-- CampusOS Phase 10.5.1: Academic Risk Intelligence Foundation
-- Tables: academic_risk_policies, academic_risk_assessments, academic_risk_factor_evidences
-- ======================================================================

-- 1. Versioned Academic Risk Policies
CREATE TABLE IF NOT EXISTS academic_risk_policies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    policy_version VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    active BOOLEAN NOT NULL DEFAULT FALSE,
    effective_date DATE NOT NULL,

    -- Factor weights (sum to 100.0)
    cgpa_weight DOUBLE PRECISION NOT NULL DEFAULT 25.0,
    sgpa_trajectory_weight DOUBLE PRECISION NOT NULL DEFAULT 20.0,
    backlog_weight DOUBLE PRECISION NOT NULL DEFAULT 20.0,
    credit_progress_weight DOUBLE PRECISION NOT NULL DEFAULT 15.0,
    progression_status_weight DOUBLE PRECISION NOT NULL DEFAULT 10.0,
    deterioration_weight DOUBLE PRECISION NOT NULL DEFAULT 10.0,

    -- Thresholds
    cgpa_critical_threshold DOUBLE PRECISION NOT NULL DEFAULT 5.0,
    cgpa_warning_threshold DOUBLE PRECISION NOT NULL DEFAULT 6.5,
    sgpa_critical_drop DOUBLE PRECISION NOT NULL DEFAULT 1.5,
    sgpa_warning_drop DOUBLE PRECISION NOT NULL DEFAULT 0.75,
    backlog_critical_count INT NOT NULL DEFAULT 3,
    backlog_warning_count INT NOT NULL DEFAULT 1,
    credit_critical_ratio DOUBLE PRECISION NOT NULL DEFAULT 0.75,
    credit_warning_ratio DOUBLE PRECISION NOT NULL DEFAULT 0.90,

    -- Cutoff scores
    low_risk_max DOUBLE PRECISION NOT NULL DEFAULT 24.99,
    moderate_risk_max DOUBLE PRECISION NOT NULL DEFAULT 49.99,
    high_risk_max DOUBLE PRECISION NOT NULL DEFAULT 74.99,
    critical_risk_min DOUBLE PRECISION NOT NULL DEFAULT 75.00,

    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- Ensure only one policy is active at any time
CREATE UNIQUE INDEX IF NOT EXISTS uq_active_risk_policy
    ON academic_risk_policies (active) WHERE (active = TRUE);

-- Seed initial authoritative Risk Policy v1.0
INSERT INTO academic_risk_policies (
    id, policy_version, name, description, active, effective_date,
    cgpa_weight, sgpa_trajectory_weight, backlog_weight,
    credit_progress_weight, progression_status_weight, deterioration_weight,
    cgpa_critical_threshold, cgpa_warning_threshold,
    sgpa_critical_drop, sgpa_warning_drop,
    backlog_critical_count, backlog_warning_count,
    credit_critical_ratio, credit_warning_ratio,
    low_risk_max, moderate_risk_max, high_risk_max, critical_risk_min,
    created_at, updated_at
) VALUES (
    gen_random_uuid(), 'v1.0', 'CampusOS Standard Academic Risk Policy',
    'Initial authoritative policy with 6 deterministic academic factors summing to 100 maximum risk score points.',
    TRUE, CURRENT_DATE,
    25.0, 20.0, 20.0, 15.0, 10.0, 10.0,
    5.0, 6.5,
    1.5, 0.75,
    3, 1,
    0.75, 0.90,
    24.99, 49.99, 74.99, 75.00,
    NOW(), NOW()
) ON CONFLICT (policy_version) DO NOTHING;

-- 2. Academic Risk Assessments (Snapshots)
CREATE TABLE IF NOT EXISTS academic_risk_assessments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    academic_term_id UUID REFERENCES academic_terms(id) ON DELETE SET NULL,
    risk_score DOUBLE PRECISION NOT NULL CHECK (risk_score >= 0.0 AND risk_score <= 100.0),
    risk_level VARCHAR(20) NOT NULL CHECK (risk_level IN ('LOW', 'MODERATE', 'HIGH', 'CRITICAL')),
    policy_id UUID REFERENCES academic_risk_policies(id) ON DELETE SET NULL,
    policy_version VARCHAR(20) NOT NULL,
    engine_version VARCHAR(20) NOT NULL DEFAULT '1.0.0',
    assessed_at TIMESTAMP WITH TIME ZONE NOT NULL,
    previous_score DOUBLE PRECISION,
    previous_level VARCHAR(20),
    score_delta DOUBLE PRECISION,
    trend VARCHAR(20) NOT NULL DEFAULT 'NEW_ASSESSMENT' CHECK (trend IN ('IMPROVING', 'STABLE', 'DETERIORATING', 'NEW_ASSESSMENT')),
    summary_notes TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_risk_assessment_student
    ON academic_risk_assessments (student_id, assessed_at DESC);

CREATE INDEX IF NOT EXISTS idx_risk_assessment_level
    ON academic_risk_assessments (risk_level);

CREATE INDEX IF NOT EXISTS idx_risk_assessment_term
    ON academic_risk_assessments (academic_term_id);

-- 3. Explainable Risk Factor Evidences
CREATE TABLE IF NOT EXISTS academic_risk_factor_evidences (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    assessment_id UUID NOT NULL REFERENCES academic_risk_assessments(id) ON DELETE CASCADE,
    factor_type VARCHAR(30) NOT NULL CHECK (factor_type IN (
        'CGPA_PERFORMANCE', 'SGPA_TRAJECTORY', 'ACTIVE_BACKLOGS',
        'CREDIT_PROGRESS', 'PROGRESSION_STATUS', 'PERFORMANCE_DETERIORATION'
    )),
    factor_name VARCHAR(100) NOT NULL,
    observed_value VARCHAR(255) NOT NULL,
    points_contributed DOUBLE PRECISION NOT NULL CHECK (points_contributed >= 0.0),
    max_possible_points DOUBLE PRECISION NOT NULL,
    severity VARCHAR(20) NOT NULL CHECK (severity IN ('NONE', 'LOW', 'MODERATE', 'HIGH', 'CRITICAL')),
    reason TEXT NOT NULL,
    metadata_json TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_factor_evidence_assessment
    ON academic_risk_factor_evidences (assessment_id);
