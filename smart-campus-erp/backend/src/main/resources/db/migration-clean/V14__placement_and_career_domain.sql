-- Clean production install derived from db/migration/V14__placement_and_career_domain.sql; data mutations omitted.
-- ============================================================================
-- CAMPUSOS MIGRATION V14: SMART TRAINING, PLACEMENTS & CAREER HUB
-- ============================================================================

-- 1. Companies Table
CREATE TABLE IF NOT EXISTS companies (
    id UUID PRIMARY KEY,
    name VARCHAR(150) NOT NULL UNIQUE,
    code VARCHAR(50) NOT NULL UNIQUE,
    tier VARCHAR(50) NOT NULL DEFAULT 'TIER_2_CORE', -- TIER_1_DREAM, TIER_2_CORE, TIER_3_MASS
    industry VARCHAR(100) NOT NULL,
    website VARCHAR(255),
    contact_email VARCHAR(150),
    contact_phone VARCHAR(50),
    logo_url VARCHAR(255),
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_companies_tier ON companies(tier);

-- 2. Placement Drives Table
CREATE TABLE IF NOT EXISTS placement_drives (
    id UUID PRIMARY KEY,
    company_id UUID NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
    academic_year VARCHAR(20) NOT NULL,
    job_role VARCHAR(150) NOT NULL,
    job_description TEXT,
    ctc_lpa DECIMAL(8, 2) NOT NULL,
    min_cgpa DECIMAL(3, 2) NOT NULL DEFAULT 6.00,
    min_attendance_pct DECIMAL(5, 2) NOT NULL DEFAULT 75.00,
    max_backlogs INT NOT NULL DEFAULT 0,
    eligible_departments TEXT, -- comma-separated department codes e.g. "CSE,ECE,IT" or "ALL"
    drive_date DATE NOT NULL,
    registration_deadline TIMESTAMP WITH TIME ZONE NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'UPCOMING', -- UPCOMING, ONGOING, COMPLETED, CANCELLED
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_drives_company ON placement_drives(company_id);
CREATE INDEX IF NOT EXISTS idx_drives_status ON placement_drives(status);
CREATE INDEX IF NOT EXISTS idx_drives_date ON placement_drives(drive_date);

-- 3. Placement Applications Table
CREATE TABLE IF NOT EXISTS placement_applications (
    id UUID PRIMARY KEY,
    drive_id UUID NOT NULL REFERENCES placement_drives(id) ON DELETE CASCADE,
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    resume_url VARCHAR(255),
    current_stage VARCHAR(50) NOT NULL DEFAULT 'APPLIED', -- APPLIED, OA_CLEARED, TECHNICAL_ROUND, HR_ROUND, OFFERED, REJECTED
    applied_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_drive_student UNIQUE (drive_id, student_id)
);

CREATE INDEX IF NOT EXISTS idx_pl_app_drive ON placement_applications(drive_id);
CREATE INDEX IF NOT EXISTS idx_pl_app_student ON placement_applications(student_id);
CREATE INDEX IF NOT EXISTS idx_pl_app_stage ON placement_applications(current_stage);

-- 4. Placement Offers Table
CREATE TABLE IF NOT EXISTS placement_offers (
    id UUID PRIMARY KEY,
    application_id UUID NOT NULL REFERENCES placement_applications(id) ON DELETE CASCADE,
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    company_id UUID NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
    drive_id UUID NOT NULL REFERENCES placement_drives(id) ON DELETE CASCADE,
    offer_letter_url VARCHAR(255),
    ctc_lpa DECIMAL(8, 2) NOT NULL,
    joining_date DATE,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING', -- PENDING, ACCEPTED, DECLINED
    verified_by_user_id UUID REFERENCES users(id),
    verified_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_offers_student ON placement_offers(student_id);
CREATE INDEX IF NOT EXISTS idx_offers_company ON placement_offers(company_id);
CREATE INDEX IF NOT EXISTS idx_offers_status ON placement_offers(status);

-- 5. Student Skill Profiles Table
CREATE TABLE IF NOT EXISTS student_skill_profiles (
    id UUID PRIMARY KEY,
    student_id UUID NOT NULL UNIQUE REFERENCES students(id) ON DELETE CASCADE,
    primary_skills TEXT, -- comma-separated e.g. "Java, Spring Boot, React, SQL, DSA"
    dsa_score DECIMAL(5, 2) NOT NULL DEFAULT 70.00,
    core_cs_score DECIMAL(5, 2) NOT NULL DEFAULT 75.00,
    aptitude_score DECIMAL(5, 2) NOT NULL DEFAULT 80.00,
    soft_skills_score DECIMAL(5, 2) NOT NULL DEFAULT 75.00,
    mock_interview_score DECIMAL(5, 2) NOT NULL DEFAULT 70.00,
    composite_readiness DECIMAL(5, 2) NOT NULL DEFAULT 74.00,
    target_role VARCHAR(100) DEFAULT 'Software Development Engineer',
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_skill_profiles_student ON student_skill_profiles(student_id);
CREATE INDEX IF NOT EXISTS idx_skill_profiles_readiness ON student_skill_profiles(composite_readiness);

-- 6. Placement Audit Log Table
CREATE TABLE IF NOT EXISTS placement_audit_log (
    id UUID PRIMARY KEY,
    actor_user_id UUID REFERENCES users(id),
    actor_username VARCHAR(100),
    entity_type VARCHAR(50) NOT NULL,
    entity_id UUID NOT NULL,
    action VARCHAR(50) NOT NULL,
    old_value TEXT,
    new_value TEXT,
    reason TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_pl_audit_entity ON placement_audit_log(entity_type, entity_id);
CREATE INDEX IF NOT EXISTS idx_pl_audit_created ON placement_audit_log(created_at);
