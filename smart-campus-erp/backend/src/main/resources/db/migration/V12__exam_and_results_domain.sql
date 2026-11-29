-- V12__exam_and_results_domain.sql
-- Smart Examination, Results, Grading Policies, Marks Entry & Academic Performance Domain

-- 1. Institutional Grading Policies
CREATE TABLE IF NOT EXISTS grading_policies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    grade VARCHAR(10) NOT NULL UNIQUE,
    min_percentage DOUBLE PRECISION NOT NULL,
    max_percentage DOUBLE PRECISION NOT NULL,
    grade_point DOUBLE PRECISION NOT NULL,
    description VARCHAR(100) NOT NULL,
    is_passing BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_grading_policies_grade ON grading_policies(grade);
CREATE INDEX IF NOT EXISTS idx_grading_policies_percentage ON grading_policies(min_percentage, max_percentage);

-- Seed standard 10-point institutional grading policy
INSERT INTO grading_policies (grade, min_percentage, max_percentage, grade_point, description, is_passing) VALUES
('O',  90.0, 100.0, 10.0, 'Outstanding', TRUE),
('A+', 80.0,  89.99,  9.0, 'Excellent', TRUE),
('A',  70.0,  79.99,  8.0, 'Very Good', TRUE),
('B+', 60.0,  69.99,  7.0, 'Good', TRUE),
('B',  50.0,  59.99,  6.0, 'Above Average', TRUE),
('C',  45.0,  49.99,  5.0, 'Average', TRUE),
('P',  40.0,  44.99,  4.0, 'Pass', TRUE),
('F',   0.0,  39.99,  0.0, 'Fail', FALSE),
('AB',  0.0,   0.0,   0.0, 'Absent', FALSE)
ON CONFLICT (grade) DO NOTHING;

-- 2. Master Examinations Table
CREATE TABLE IF NOT EXISTS exams (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    academic_term_id UUID NOT NULL REFERENCES academic_terms(id) ON DELETE CASCADE,
    course_id UUID NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    section_id UUID REFERENCES sections(id) ON DELETE SET NULL,
    exam_type VARCHAR(30) NOT NULL,          -- 'MIDTERM', 'INTERNAL', 'END_SEMESTER', 'PRACTICAL', 'VIVA', 'QUIZ'
    title VARCHAR(150) NOT NULL,
    exam_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    classroom_id UUID REFERENCES classrooms(id) ON DELETE SET NULL,
    max_marks DOUBLE PRECISION NOT NULL DEFAULT 100.0,
    passing_marks DOUBLE PRECISION NOT NULL DEFAULT 40.0,
    weightage DOUBLE PRECISION NOT NULL DEFAULT 1.0,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT', -- 'DRAFT', 'SCHEDULED', 'REGISTRATION_OPEN', 'REGISTRATION_CLOSED', 'ONGOING', 'COMPLETED', 'RESULT_PROCESSING', 'PUBLISHED', 'CANCELLED'
    instructions TEXT,
    created_by UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_exams_term ON exams(academic_term_id);
CREATE INDEX IF NOT EXISTS idx_exams_course ON exams(course_id);
CREATE INDEX IF NOT EXISTS idx_exams_section ON exams(section_id);
CREATE INDEX IF NOT EXISTS idx_exams_date ON exams(exam_date);
CREATE INDEX IF NOT EXISTS idx_exams_status ON exams(status);
CREATE INDEX IF NOT EXISTS idx_exams_type ON exams(exam_type);

-- 3. Student Exam Registrations
CREATE TABLE IF NOT EXISTS exam_registrations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    exam_id UUID NOT NULL REFERENCES exams(id) ON DELETE CASCADE,
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    registration_status VARCHAR(20) NOT NULL DEFAULT 'REGISTERED', -- 'REGISTERED', 'APPROVED', 'BLOCKED', 'CANCELLED'
    eligibility_status VARCHAR(30) NOT NULL DEFAULT 'ELIGIBLE',    -- 'ELIGIBLE', 'LOW_ATTENDANCE_DETENTION', 'DUES_PENDING', 'DISQUALIFIED'
    hall_ticket_number VARCHAR(50),
    registered_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_exam_student_registration UNIQUE (exam_id, student_id)
);

CREATE INDEX IF NOT EXISTS idx_exam_reg_exam ON exam_registrations(exam_id);
CREATE INDEX IF NOT EXISTS idx_exam_reg_student ON exam_registrations(student_id);
CREATE INDEX IF NOT EXISTS idx_exam_reg_status ON exam_registrations(registration_status);

-- 4. Exam Results & Marks
CREATE TABLE IF NOT EXISTS exam_results (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    exam_id UUID NOT NULL REFERENCES exams(id) ON DELETE CASCADE,
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    marks_obtained DOUBLE PRECISION,
    max_marks DOUBLE PRECISION NOT NULL,
    percentage DOUBLE PRECISION,
    grade VARCHAR(10),
    grade_point DOUBLE PRECISION,
    result_status VARCHAR(20) NOT NULL DEFAULT 'PASS', -- 'PASS', 'FAIL', 'ABSENT', 'WITHHELD', 'MALPRACTICE', 'INCOMPLETE', 'REAPPEAR'
    remarks VARCHAR(255),
    entered_by UUID REFERENCES users(id) ON DELETE SET NULL,
    published_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_exam_student_result UNIQUE (exam_id, student_id)
);

CREATE INDEX IF NOT EXISTS idx_exam_results_exam ON exam_results(exam_id);
CREATE INDEX IF NOT EXISTS idx_exam_results_student ON exam_results(student_id);
CREATE INDEX IF NOT EXISTS idx_exam_results_status ON exam_results(result_status);
CREATE INDEX IF NOT EXISTS idx_exam_results_grade ON exam_results(grade);

-- 5. Student Semester GPA Snapshots
CREATE TABLE IF NOT EXISTS student_semester_gpa (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    academic_term_id UUID NOT NULL REFERENCES academic_terms(id) ON DELETE CASCADE,
    semester INT NOT NULL,
    total_credits INT NOT NULL DEFAULT 0,
    earned_credits INT NOT NULL DEFAULT 0,
    sgpa DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    cgpa DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    total_courses INT NOT NULL DEFAULT 0,
    passed_courses INT NOT NULL DEFAULT 0,
    failed_courses INT NOT NULL DEFAULT 0,
    standing VARCHAR(30) NOT NULL DEFAULT 'GOOD', -- 'EXEMPLARY', 'GOOD', 'SATISFACTORY', 'ACADEMIC_PROBATION', 'CRITICAL_RISK'
    calculated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_student_term_gpa UNIQUE (student_id, academic_term_id)
);

CREATE INDEX IF NOT EXISTS idx_sgpa_student ON student_semester_gpa(student_id);
CREATE INDEX IF NOT EXISTS idx_sgpa_term ON student_semester_gpa(academic_term_id);
CREATE INDEX IF NOT EXISTS idx_sgpa_standing ON student_semester_gpa(standing);

-- 6. Exam Result Audit Trail
CREATE TABLE IF NOT EXISTS exam_result_audits (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    result_id UUID REFERENCES exam_results(id) ON DELETE CASCADE,
    exam_id UUID NOT NULL REFERENCES exams(id) ON DELETE CASCADE,
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    actor_user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    actor_username VARCHAR(50) NOT NULL,
    action VARCHAR(50) NOT NULL, -- 'MARKS_ENTERED', 'MARKS_UPDATED', 'RESULT_PROCESSED', 'RESULT_PUBLISHED', 'RESULT_REOPENED'
    old_marks DOUBLE PRECISION,
    new_marks DOUBLE PRECISION,
    old_grade VARCHAR(10),
    new_grade VARCHAR(10),
    reason TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_exam_audits_result ON exam_result_audits(result_id);
CREATE INDEX IF NOT EXISTS idx_exam_audits_exam ON exam_result_audits(exam_id);
CREATE INDEX IF NOT EXISTS idx_exam_audits_student ON exam_result_audits(student_id);

-- 7. Bulk Exam Results Imports Staging
CREATE TABLE IF NOT EXISTS exam_imports (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    filename VARCHAR(255) NOT NULL,
    source VARCHAR(20) NOT NULL, -- 'EXCEL', 'CSV'
    uploaded_by UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    exam_id UUID REFERENCES exams(id) ON DELETE SET NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'UPLOADED', -- 'UPLOADED', 'PROCESSING', 'COMPLETED', 'FAILED'
    total_rows INT NOT NULL DEFAULT 0,
    valid_rows INT NOT NULL DEFAULT 0,
    invalid_rows INT NOT NULL DEFAULT 0,
    duplicate_rows INT NOT NULL DEFAULT 0,
    unknown_students INT NOT NULL DEFAULT 0,
    error_message TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_exam_imports_status ON exam_imports(status);

CREATE TABLE IF NOT EXISTS exam_import_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    import_id UUID NOT NULL REFERENCES exam_imports(id) ON DELETE CASCADE,
    row_number INT NOT NULL,
    enrollment_no VARCHAR(50),
    student_name VARCHAR(100),
    course_code VARCHAR(20),
    marks_obtained DOUBLE PRECISION,
    max_marks DOUBLE PRECISION,
    matched_student_id UUID REFERENCES students(id) ON DELETE SET NULL,
    matched_exam_id UUID REFERENCES exams(id) ON DELETE SET NULL,
    validation_status VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- 'PENDING', 'VALID', 'INVALID', 'DUPLICATE', 'UNKNOWN_STUDENT'
    validation_error VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_exam_import_records_import ON exam_import_records(import_id);
CREATE INDEX IF NOT EXISTS idx_exam_import_records_status ON exam_import_records(validation_status);

-- 8. Seed Baseline Demo Exams
WITH sample_data AS (
    SELECT 
        t.id AS term_id,
        c.id AS course_id,
        c.code AS course_code,
        c.name AS course_name,
        cr.id AS room_id,
        u.id AS admin_id,
        row_number() OVER (ORDER BY c.code) AS rn
    FROM courses c
    CROSS JOIN (SELECT id FROM academic_terms WHERE active = TRUE LIMIT 1) t
    LEFT JOIN (SELECT id FROM classrooms LIMIT 1) cr ON TRUE
    LEFT JOIN (SELECT id FROM users WHERE role = 'ADMIN' LIMIT 1) u ON TRUE
    LIMIT 6
)
INSERT INTO exams (academic_term_id, course_id, exam_type, title, exam_date, start_time, end_time, classroom_id, max_marks, passing_marks, weightage, status, instructions, created_by)
SELECT 
    sd.term_id,
    sd.course_id,
    CASE 
        WHEN sd.rn % 3 = 1 THEN 'END_SEMESTER'
        WHEN sd.rn % 3 = 2 THEN 'MIDTERM'
        ELSE 'INTERNAL'
    END,
    sd.course_code || ' ' || (CASE WHEN sd.rn % 3 = 1 THEN 'Final Exam' WHEN sd.rn % 3 = 2 THEN 'Midterm Exam' ELSE 'Internal Assessment' END),
    CURRENT_DATE + ((sd.rn * 2) || ' days')::INTERVAL,
    '10:00:00',
    '13:00:00',
    sd.room_id,
    100.0,
    40.0,
    1.0,
    CASE 
        WHEN sd.rn = 1 THEN 'PUBLISHED'
        WHEN sd.rn = 2 THEN 'RESULT_PROCESSING'
        WHEN sd.rn = 3 THEN 'SCHEDULED'
        WHEN sd.rn = 4 THEN 'REGISTRATION_OPEN'
        ELSE 'DRAFT'
    END,
    'Please bring university ID card and standard non-programmable scientific calculator. Mobile phones prohibited.',
    sd.admin_id
FROM sample_data sd;

-- Seed Exam Registrations for active students into scheduled exams
INSERT INTO exam_registrations (exam_id, student_id, registration_status, eligibility_status, hall_ticket_number)
SELECT 
    e.id AS exam_id,
    s.id AS student_id,
    'REGISTERED',
    'ELIGIBLE',
    'HT-2026-' || SUBSTRING(s.enrollment_no, 1, 10) || '-' || SUBSTRING(e.title, 1, 3)
FROM (SELECT id, title FROM exams LIMIT 4) e
CROSS JOIN (SELECT id, enrollment_no FROM students WHERE status = 'ACTIVE' LIMIT 25) s
ON CONFLICT (exam_id, student_id) DO NOTHING;

-- Seed Exam Results for Published and Result Processing Exams
INSERT INTO exam_results (exam_id, student_id, marks_obtained, max_marks, percentage, grade, grade_point, result_status, published_at)
SELECT 
    e.id AS exam_id,
    s.id AS student_id,
    calc.marks AS marks_obtained,
    100.0 AS max_marks,
    calc.marks AS percentage,
    CASE 
        WHEN calc.marks >= 90.0 THEN 'O'
        WHEN calc.marks >= 80.0 THEN 'A+'
        WHEN calc.marks >= 70.0 THEN 'A'
        WHEN calc.marks >= 60.0 THEN 'B+'
        WHEN calc.marks >= 50.0 THEN 'B'
        WHEN calc.marks >= 45.0 THEN 'C'
        WHEN calc.marks >= 40.0 THEN 'P'
        ELSE 'F'
    END AS grade,
    CASE 
        WHEN calc.marks >= 90.0 THEN 10.0
        WHEN calc.marks >= 80.0 THEN 9.0
        WHEN calc.marks >= 70.0 THEN 8.0
        WHEN calc.marks >= 60.0 THEN 7.0
        WHEN calc.marks >= 50.0 THEN 6.0
        WHEN calc.marks >= 45.0 THEN 5.0
        WHEN calc.marks >= 40.0 THEN 4.0
        ELSE 0.0
    END AS grade_point,
    CASE WHEN calc.marks >= 40.0 THEN 'PASS' ELSE 'FAIL' END AS result_status,
    CASE WHEN e.status = 'PUBLISHED' THEN CURRENT_TIMESTAMP ELSE NULL END AS published_at
FROM (SELECT id, status FROM exams WHERE status IN ('PUBLISHED', 'RESULT_PROCESSING') LIMIT 2) e
CROSS JOIN (
    SELECT id, row_number() OVER (ORDER BY id) AS s_rn
    FROM students 
    WHERE status = 'ACTIVE' 
    LIMIT 25
) s
CROSS JOIN LATERAL (
    SELECT 
        CASE 
            WHEN s.s_rn % 10 = 0 THEN 32.0 -- 1 in 10 fails
            WHEN s.s_rn % 5 = 0 THEN 94.0  -- O grade
            WHEN s.s_rn % 3 = 0 THEN 82.5  -- A+ grade
            WHEN s.s_rn % 2 = 0 THEN 74.0  -- A grade
            ELSE 65.0                      -- B+ grade
        END AS marks
) calc
ON CONFLICT (exam_id, student_id) DO NOTHING;

-- Seed Semester GPA Snapshots for seeded students
INSERT INTO student_semester_gpa (student_id, academic_term_id, semester, total_credits, earned_credits, sgpa, cgpa, total_courses, passed_courses, failed_courses, standing)
SELECT 
    s.id AS student_id,
    t.id AS academic_term_id,
    s.semester,
    20 AS total_credits,
    CASE WHEN s_rn % 10 = 0 THEN 16 ELSE 20 END AS earned_credits,
    CASE 
        WHEN s_rn % 10 = 0 THEN 4.85
        WHEN s_rn % 5 = 0 THEN 9.60
        WHEN s_rn % 3 = 0 THEN 8.75
        WHEN s_rn % 2 = 0 THEN 7.80
        ELSE 7.10
    END AS sgpa,
    CASE 
        WHEN s_rn % 10 = 0 THEN 5.10
        WHEN s_rn % 5 = 0 THEN 9.40
        WHEN s_rn % 3 = 0 THEN 8.50
        WHEN s_rn % 2 = 0 THEN 7.65
        ELSE 7.20
    END AS cgpa,
    5 AS total_courses,
    CASE WHEN s_rn % 10 = 0 THEN 4 ELSE 5 END AS passed_courses,
    CASE WHEN s_rn % 10 = 0 THEN 1 ELSE 0 END AS failed_courses,
    CASE 
        WHEN s_rn % 10 = 0 THEN 'ACADEMIC_PROBATION'
        WHEN s_rn % 5 = 0 THEN 'EXEMPLARY'
        ELSE 'GOOD'
    END AS standing
FROM (
    SELECT id, semester, row_number() OVER (ORDER BY id) AS s_rn
    FROM students 
    WHERE status = 'ACTIVE' 
    LIMIT 25
) s
CROSS JOIN (SELECT id FROM academic_terms WHERE active = TRUE LIMIT 1) t
ON CONFLICT (student_id, academic_term_id) DO NOTHING;
