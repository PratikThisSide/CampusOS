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

-- ============================================================================
-- SEED DATA FOR PLACEMENTS & CAREER HUB
-- ============================================================================

-- A. Insert Companies
INSERT INTO companies (id, name, code, tier, industry, website, contact_email, contact_phone, description)
VALUES 
    ('11111111-1111-1111-1111-111111111101', 'Google', 'GOOG', 'TIER_1_DREAM', 'Software & Cloud', 'https://careers.google.com', 'university-recruiting@google.com', '+1-650-253-0000', 'Global technology leader specializing in search, cloud computing, and AI systems.'),
    ('11111111-1111-1111-1111-111111111102', 'Microsoft', 'MSFT', 'TIER_1_DREAM', 'Software & Enterprise Cloud', 'https://careers.microsoft.com', 'campus-india@microsoft.com', '+1-425-882-8080', 'Pioneering developer tools, Azure cloud services, and productivity suites.'),
    ('11111111-1111-1111-1111-111111111103', 'Amazon', 'AMZN', 'TIER_1_DREAM', 'E-Commerce & Cloud (AWS)', 'https://amazon.jobs', 'aws-university@amazon.com', '+1-206-266-1000', 'E-commerce and cloud infrastructure powerhouse hiring software engineers.'),
    ('11111111-1111-1111-1111-111111111104', 'Oracle', 'ORCL', 'TIER_2_CORE', 'Enterprise Database & Systems', 'https://oracle.com/careers', 'india-campus@oracle.com', '+1-800-633-0738', 'Database management systems and cloud engineered systems.'),
    ('11111111-1111-1111-1111-111111111105', 'Tata Consultancy Services', 'TCS', 'TIER_3_MASS', 'IT Services & Consulting', 'https://tcs.com/careers', 'campus.connect@tcs.com', '+91-22-6778-9999', 'Global IT services and digital business solutions consulting partner.'),
    ('11111111-1111-1111-1111-111111111106', 'Infosys', 'INFY', 'TIER_3_MASS', 'IT Services & Consulting', 'https://infosys.com/careers', 'freshers-hiring@infosys.com', '+91-80-2852-0261', 'Next-generation digital services and consulting services provider.')
ON CONFLICT (id) DO NOTHING;

-- B. Insert Placement Drives
INSERT INTO placement_drives (id, company_id, academic_year, job_role, job_description, ctc_lpa, min_cgpa, min_attendance_pct, max_backlogs, eligible_departments, drive_date, registration_deadline, status)
VALUES
    ('22222222-2222-2222-2222-222222222201', '11111111-1111-1111-1111-111111111101', '2026-2027', 'Software Engineer - Campus Graduate', 'Design and implement scalable distributed systems and AI services.', 42.50, 8.00, 75.00, 0, 'CSE,ECE', CURRENT_DATE + INTERVAL '14 days', CURRENT_TIMESTAMP + INTERVAL '7 days', 'UPCOMING'),
    ('22222222-2222-2222-2222-222222222202', '11111111-1111-1111-1111-111111111102', '2026-2027', 'Software Development Engineer I', 'Develop cloud-native applications on Azure and TypeScript/Java platforms.', 36.00, 7.50, 75.00, 0, 'CSE,ECE', CURRENT_DATE + INTERVAL '21 days', CURRENT_TIMESTAMP + INTERVAL '10 days', 'UPCOMING'),
    ('22222222-2222-2222-2222-222222222203', '11111111-1111-1111-1111-111111111103', '2026-2027', 'SDE-1 (AWS Core Infrastructure)', 'Build fault-tolerant high-throughput storage and compute infrastructure.', 32.00, 7.00, 75.00, 0, 'CSE,ECE,MECH', CURRENT_DATE + INTERVAL '28 days', CURRENT_TIMESTAMP + INTERVAL '14 days', 'UPCOMING'),
    ('22222222-2222-2222-2222-222222222204', '11111111-1111-1111-1111-111111111104', '2026-2027', 'Server Technologies Member Technical Staff', 'Work on high performance Java runtime and DB engines.', 18.50, 7.00, 75.00, 1, 'CSE,ECE', CURRENT_DATE - INTERVAL '10 days', CURRENT_TIMESTAMP - INTERVAL '15 days', 'ONGOING'),
    ('22222222-2222-2222-2222-222222222205', '11111111-1111-1111-1111-111111111105', '2026-2027', 'Systems Engineer / Digital Cadre', 'Enterprise application modernization and full-stack development.', 7.00, 6.00, 70.00, 2, 'ALL', CURRENT_DATE - INTERVAL '30 days', CURRENT_TIMESTAMP - INTERVAL '35 days', 'COMPLETED')
ON CONFLICT (id) DO NOTHING;

-- C. Insert Skill Profiles for Seed Students
INSERT INTO student_skill_profiles (id, student_id, primary_skills, dsa_score, core_cs_score, aptitude_score, soft_skills_score, mock_interview_score, composite_readiness, target_role)
SELECT '33333333-3333-3333-3333-333333333301', s.id, 'Java, Spring Boot, React, Algorithms, Distributed Systems', 88.00, 92.00, 85.00, 90.00, 86.00, 88.30, 'Full Stack Software Engineer'
FROM students s WHERE s.enrollment_no = 'STU-0001'
ON CONFLICT (student_id) DO NOTHING;

INSERT INTO student_skill_profiles (id, student_id, primary_skills, dsa_score, core_cs_score, aptitude_score, soft_skills_score, mock_interview_score, composite_readiness, target_role)
SELECT '33333333-3333-3333-3333-333333333302', s.id, 'Python, SQL, Machine Learning, FastApi, Statistics', 82.00, 80.00, 90.00, 85.00, 78.00, 82.50, 'Machine Learning Engineer'
FROM students s WHERE s.enrollment_no = 'STU-0002'
ON CONFLICT (student_id) DO NOTHING;

INSERT INTO student_skill_profiles (id, student_id, primary_skills, dsa_score, core_cs_score, aptitude_score, soft_skills_score, mock_interview_score, composite_readiness, target_role)
SELECT '33333333-3333-3333-3333-333333333303', s.id, 'C++, Embedded Systems, Verilog, IoT', 65.00, 70.00, 72.00, 70.00, 68.00, 68.60, 'Embedded Systems Engineer'
FROM students s WHERE s.enrollment_no = 'STU-0003'
ON CONFLICT (student_id) DO NOTHING;

-- D. Insert Placement Applications
INSERT INTO placement_applications (id, drive_id, student_id, resume_url, current_stage, applied_at)
SELECT '44444444-4444-4444-4444-444444444401', '22222222-2222-2222-2222-222222222204', s.id, 'https://storage.campusos.internal/resumes/aarav_sharma_2026.pdf', 'OFFERED', CURRENT_TIMESTAMP - INTERVAL '8 days'
FROM students s WHERE s.enrollment_no = 'STU-0001'
ON CONFLICT (id) DO NOTHING;

INSERT INTO placement_applications (id, drive_id, student_id, resume_url, current_stage, applied_at)
SELECT '44444444-4444-4444-4444-444444444402', '22222222-2222-2222-2222-222222222204', s.id, 'https://storage.campusos.internal/resumes/diya_patel_2026.pdf', 'TECHNICAL_ROUND', CURRENT_TIMESTAMP - INTERVAL '8 days'
FROM students s WHERE s.enrollment_no = 'STU-0002'
ON CONFLICT (id) DO NOTHING;

INSERT INTO placement_applications (id, drive_id, student_id, resume_url, current_stage, applied_at)
SELECT '44444444-4444-4444-4444-444444444403', '22222222-2222-2222-2222-222222222201', s.id, 'https://storage.campusos.internal/resumes/aarav_sharma_2026.pdf', 'APPLIED', CURRENT_TIMESTAMP - INTERVAL '2 days'
FROM students s WHERE s.enrollment_no = 'STU-0001'
ON CONFLICT (id) DO NOTHING;

-- E. Insert Placement Offer
INSERT INTO placement_offers (id, application_id, student_id, company_id, drive_id, offer_letter_url, ctc_lpa, joining_date, status, verified_by_user_id, verified_at)
SELECT '55555555-5555-5555-5555-555555555501', '44444444-4444-4444-4444-444444444401', s.id, '11111111-1111-1111-1111-111111111104', '22222222-2222-2222-2222-222222222204', 'https://storage.campusos.internal/offers/aarav_oracle_offer.pdf', 18.50, CURRENT_DATE + INTERVAL '120 days', 'ACCEPTED', u.id, CURRENT_TIMESTAMP - INTERVAL '1 day'
FROM students s
LEFT JOIN users u ON u.username = 'admin'
WHERE s.enrollment_no = 'STU-0001'
ON CONFLICT (id) DO NOTHING;

-- F. Insert Audit Log
INSERT INTO placement_audit_log (id, actor_user_id, actor_username, entity_type, entity_id, action, old_value, new_value, reason)
SELECT '66666666-6666-6666-6666-666666666601', u.id, 'admin', 'PLACEMENT_OFFER', '55555555-5555-5555-5555-555555555501', 'OFFER_VERIFIED', 'PENDING', 'ACCEPTED', 'Verified official offer letter from Oracle recruitment team.'
FROM users u WHERE u.username = 'admin'
ON CONFLICT (id) DO NOTHING;
