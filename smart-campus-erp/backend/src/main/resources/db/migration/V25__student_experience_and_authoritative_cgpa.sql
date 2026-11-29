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

-- Insert configurable letter grades C+ and D if they don't exist
INSERT INTO grading_policies (id, grade, min_percentage, max_percentage, grade_point, description, is_passing, is_active, policy_version, created_at, updated_at)
SELECT gen_random_uuid(), 'C+', 45.0, 49.99, 5.5, 'Average Plus', true, true, '2024-V1', now(), now()
WHERE NOT EXISTS (SELECT 1 FROM grading_policies WHERE grade = 'C+' AND policy_version = '2024-V1');

INSERT INTO grading_policies (id, grade, min_percentage, max_percentage, grade_point, description, is_passing, is_active, policy_version, created_at, updated_at)
SELECT gen_random_uuid(), 'D', 40.0, 44.99, 4.5, 'Marginal Pass', true, true, '2024-V1', now(), now()
WHERE NOT EXISTS (SELECT 1 FROM grading_policies WHERE grade = 'D' AND policy_version = '2024-V1');

-- 2. Course Catalog Expansion for Semester 7 (Computer Science & Engineering)
DO $$
DECLARE
    dept_cse_id UUID;
BEGIN
    SELECT id INTO dept_cse_id FROM departments WHERE code = 'CSE' LIMIT 1;

    IF dept_cse_id IS NOT NULL THEN
        -- CS702: Kubernetes (3 credits)
        IF NOT EXISTS (SELECT 1 FROM courses WHERE code = 'CS702') THEN
            INSERT INTO courses (id, code, name, description, credits, department_id, semester_offered, created_at, updated_at)
            VALUES (gen_random_uuid(), 'CS702', 'Kubernetes', 'Container Orchestration, Architecture, Pods, Deployments & Networking', 3, dept_cse_id, 7, now(), now());
        END IF;

        -- CS702L: Kubernetes Lab (1 credit)
        IF NOT EXISTS (SELECT 1 FROM courses WHERE code = 'CS702L') THEN
            INSERT INTO courses (id, code, name, description, credits, department_id, semester_offered, created_at, updated_at)
            VALUES (gen_random_uuid(), 'CS702L', 'Kubernetes Lab', 'Hands-on Kubernetes Cluster Configuration, Pod Management & Ingress Lab', 1, dept_cse_id, 7, now(), now());
        END IF;

        -- CS703: DLA (3 credits)
        IF NOT EXISTS (SELECT 1 FROM courses WHERE code = 'CS703') THEN
            INSERT INTO courses (id, code, name, description, credits, department_id, semester_offered, created_at, updated_at)
            VALUES (gen_random_uuid(), 'CS703', 'DLA', 'Distributed Ledger Architecture & Deep Learning Analytics', 3, dept_cse_id, 7, now(), now());
        END IF;

        -- CS704: LPS (3 credits)
        IF NOT EXISTS (SELECT 1 FROM courses WHERE code = 'CS704') THEN
            INSERT INTO courses (id, code, name, description, credits, department_id, semester_offered, created_at, updated_at)
            VALUES (gen_random_uuid(), 'CS704', 'LPS', 'Linear Programming & Simulation / Low Power Systems', 3, dept_cse_id, 7, now(), now());
        END IF;

        -- CS705: Cloud Solutions Architect (4 credits)
        IF NOT EXISTS (SELECT 1 FROM courses WHERE code = 'CS705') THEN
            INSERT INTO courses (id, code, name, description, credits, department_id, semester_offered, created_at, updated_at)
            VALUES (gen_random_uuid(), 'CS705', 'Cloud Solutions Architect', 'Enterprise Cloud Architecture, High Availability, Microservices & Multi-Cloud', 4, dept_cse_id, 7, now(), now());
        END IF;

        -- CS706: MDM (Multidisciplinary Minor) (3 credits)
        IF NOT EXISTS (SELECT 1 FROM courses WHERE code = 'CS706') THEN
            INSERT INTO courses (id, code, name, description, credits, department_id, semester_offered, created_at, updated_at)
            VALUES (gen_random_uuid(), 'CS706', 'MDM', 'Multidisciplinary Minor (MDM)', 3, dept_cse_id, 7, now(), now());
        END IF;

        -- CS707: Dissertation Phase 1 (4 credits)
        IF NOT EXISTS (SELECT 1 FROM courses WHERE code = 'CS707') THEN
            INSERT INTO courses (id, code, name, description, credits, department_id, semester_offered, created_at, updated_at)
            VALUES (gen_random_uuid(), 'CS707', 'Dissertation Phase 1', 'Capstone Engineering Dissertation & Research Project Phase 1', 4, dept_cse_id, 7, now(), now());
        END IF;
    END IF;
END $$;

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

-- 5. Establish Baseline Student Data for student1
DO $$
DECLARE
    stu_id UUID;
    term_fall_id UUID;
    cs702_id UUID;
    cs702l_id UUID;
    cs703_id UUID;
    cs704_id UUID;
    cs705_id UUID;
    cs706_id UUID;
    cs707_id UUID;
    fee_struct_id UUID;
    assign_id UUID;
BEGIN
    -- Resolve the seeded student by stable business key; database UUIDs are generated.
    SELECT id INTO stu_id FROM students WHERE enrollment_no = 'STU-0001' LIMIT 1;

    IF stu_id IS NOT NULL THEN
    -- Update student1 profile to Semester 7, 7.28 CGPA, 82.0% attendance
    UPDATE students
    SET semester = 7,
        cumulative_gpa = 7.28,
        attendance_percentage = 82.0,
        status = 'ACTIVE'
    WHERE id = stu_id;

    -- Fetch an active academic term
    SELECT id INTO term_fall_id FROM academic_terms ORDER BY created_at DESC LIMIT 1;

    -- Fetch course IDs
    SELECT id INTO cs702_id FROM courses WHERE code = 'CS702';
    SELECT id INTO cs702l_id FROM courses WHERE code = 'CS702L';
    SELECT id INTO cs703_id FROM courses WHERE code = 'CS703';
    SELECT id INTO cs704_id FROM courses WHERE code = 'CS704';
    SELECT id INTO cs705_id FROM courses WHERE code = 'CS705';
    SELECT id INTO cs706_id FROM courses WHERE code = 'CS706';
    SELECT id INTO cs707_id FROM courses WHERE code = 'CS707';

    -- Enroll student in 7th semester subjects
    IF term_fall_id IS NOT NULL THEN
        IF cs702_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM enrollments WHERE student_id = stu_id AND course_id = cs702_id) THEN
            INSERT INTO enrollments (id, student_id, course_id, academic_term_id, attendance_percentage, status, created_at, updated_at)
            VALUES (gen_random_uuid(), stu_id, cs702_id, term_fall_id, 85.0, 'ENROLLED', now(), now());
        END IF;
        IF cs702l_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM enrollments WHERE student_id = stu_id AND course_id = cs702l_id) THEN
            INSERT INTO enrollments (id, student_id, course_id, academic_term_id, attendance_percentage, status, created_at, updated_at)
            VALUES (gen_random_uuid(), stu_id, cs702l_id, term_fall_id, 90.0, 'ENROLLED', now(), now());
        END IF;
        IF cs703_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM enrollments WHERE student_id = stu_id AND course_id = cs703_id) THEN
            INSERT INTO enrollments (id, student_id, course_id, academic_term_id, attendance_percentage, status, created_at, updated_at)
            VALUES (gen_random_uuid(), stu_id, cs703_id, term_fall_id, 80.0, 'ENROLLED', now(), now());
        END IF;
        IF cs704_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM enrollments WHERE student_id = stu_id AND course_id = cs704_id) THEN
            INSERT INTO enrollments (id, student_id, course_id, academic_term_id, attendance_percentage, status, created_at, updated_at)
            VALUES (gen_random_uuid(), stu_id, cs704_id, term_fall_id, 78.0, 'ENROLLED', now(), now());
        END IF;
        IF cs705_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM enrollments WHERE student_id = stu_id AND course_id = cs705_id) THEN
            INSERT INTO enrollments (id, student_id, course_id, academic_term_id, attendance_percentage, status, created_at, updated_at)
            VALUES (gen_random_uuid(), stu_id, cs705_id, term_fall_id, 82.0, 'ENROLLED', now(), now());
        END IF;
        IF cs706_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM enrollments WHERE student_id = stu_id AND course_id = cs706_id) THEN
            INSERT INTO enrollments (id, student_id, course_id, academic_term_id, attendance_percentage, status, created_at, updated_at)
            VALUES (gen_random_uuid(), stu_id, cs706_id, term_fall_id, 88.0, 'ENROLLED', now(), now());
        END IF;
        IF cs707_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM enrollments WHERE student_id = stu_id AND course_id = cs707_id) THEN
            INSERT INTO enrollments (id, student_id, course_id, academic_term_id, attendance_percentage, status, created_at, updated_at)
            VALUES (gen_random_uuid(), stu_id, cs707_id, term_fall_id, 92.0, 'ENROLLED', now(), now());
        END IF;
    END IF;

    -- Ensure a sample document with expiry exists (e.g. Photo ID expiring in 25 days)
    IF NOT EXISTS (SELECT 1 FROM student_documents WHERE student_id = stu_id AND document_type = 'ID_PROOF') THEN
        INSERT INTO student_documents (id, student_id, document_type, document_number, title, file_name, file_path, status, verification_code, expiry_date, created_at, updated_at)
        VALUES (gen_random_uuid(), stu_id, 'ID_PROOF', 'DOC-STU001-ID', 'Student Identity Card', 'id_card.pdf', '/docs/id_card.pdf', 'ISSUED', 'VER-ID-001', CURRENT_DATE + INTERVAL '25 days', now(), now());
    ELSE
        UPDATE student_documents SET expiry_date = CURRENT_DATE + INTERVAL '25 days' WHERE student_id = stu_id AND document_type = 'ID_PROOF';
    END IF;

    -- Ensure fee structure and invoice exist for fee countdown tracking
    SELECT id INTO fee_struct_id FROM fee_structures LIMIT 1;
    IF fee_struct_id IS NOT NULL THEN
        IF NOT EXISTS (SELECT 1 FROM student_fee_assignments WHERE student_id = stu_id) THEN
            assign_id := gen_random_uuid();
            INSERT INTO student_fee_assignments (id, student_id, fee_structure_id, original_amount, final_amount, paid_amount, status, due_date, assigned_at)
            VALUES (assign_id, stu_id, fee_struct_id, 65000.00, 65000.00, 0.00, 'ISSUED', CURRENT_DATE + INTERVAL '15 days', now());

            INSERT INTO invoices (id, invoice_number, student_id, assignment_id, amount, paid_amount, due_date, status, issued_at)
            VALUES (gen_random_uuid(), 'INV-2025-07-001', stu_id, assign_id, 65000.00, 0.00, CURRENT_DATE + INTERVAL '15 days', 'ISSUED', now());
        END IF;
    END IF;
    END IF;
END $$;
