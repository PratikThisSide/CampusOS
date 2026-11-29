-- Clean production install derived from db/migration/V12__exam_and_results_domain.sql; data mutations omitted.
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
