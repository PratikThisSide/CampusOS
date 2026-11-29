-- V6: Seed attendance domain data (PostgreSQL)
-- References existing data from V1-V4 (departments, courses, faculty, students, terms, sections, users)

-- =============================================
-- PART 1: Create sections for attendance sessions
-- =============================================
-- We need deterministic sections for attendance sessions.
-- V3 creates random sections, so we insert named sections for specific courses.

-- Sections for Fall 2025
INSERT INTO sections (course_id, section_name, faculty_id, max_capacity, current_enrollment, academic_term_id)
SELECT c.id, 'ATT-A', f.id, 60, 30, t.id
FROM courses c, faculty f, academic_terms t
WHERE c.code = 'CS101' AND f.employee_id = 'EMP-001' AND t.term_name = 'Fall 2025'
  AND NOT EXISTS (SELECT 1 FROM sections WHERE course_id = c.id AND section_name = 'ATT-A' AND academic_term_id = t.id);

INSERT INTO sections (course_id, section_name, faculty_id, max_capacity, current_enrollment, academic_term_id)
SELECT c.id, 'ATT-B', f.id, 60, 25, t.id
FROM courses c, faculty f, academic_terms t
WHERE c.code = 'CS201' AND f.employee_id = 'EMP-002' AND t.term_name = 'Fall 2025'
  AND NOT EXISTS (SELECT 1 FROM sections WHERE course_id = c.id AND section_name = 'ATT-B' AND academic_term_id = t.id);

INSERT INTO sections (course_id, section_name, faculty_id, max_capacity, current_enrollment, academic_term_id)
SELECT c.id, 'ATT-C', f.id, 60, 28, t.id
FROM courses c, faculty f, academic_terms t
WHERE c.code = 'CS301' AND f.employee_id = 'EMP-004' AND t.term_name = 'Fall 2025'
  AND NOT EXISTS (SELECT 1 FROM sections WHERE course_id = c.id AND section_name = 'ATT-C' AND academic_term_id = t.id);

INSERT INTO sections (course_id, section_name, faculty_id, max_capacity, current_enrollment, academic_term_id)
SELECT c.id, 'ATT-D', f.id, 60, 30, t.id
FROM courses c, faculty f, academic_terms t
WHERE c.code = 'CS302' AND f.employee_id = 'EMP-006' AND t.term_name = 'Fall 2025'
  AND NOT EXISTS (SELECT 1 FROM sections WHERE course_id = c.id AND section_name = 'ATT-D' AND academic_term_id = t.id);

INSERT INTO sections (course_id, section_name, faculty_id, max_capacity, current_enrollment, academic_term_id)
SELECT c.id, 'ATT-E', f.id, 60, 22, t.id
FROM courses c, faculty f, academic_terms t
WHERE c.code = 'CS401' AND f.employee_id = 'EMP-001' AND t.term_name = 'Fall 2025'
  AND NOT EXISTS (SELECT 1 FROM sections WHERE course_id = c.id AND section_name = 'ATT-E' AND academic_term_id = t.id);

INSERT INTO sections (course_id, section_name, faculty_id, max_capacity, current_enrollment, academic_term_id)
SELECT c.id, 'ATT-F', f.id, 60, 26, t.id
FROM courses c, faculty f, academic_terms t
WHERE c.code = 'CS402' AND f.employee_id = 'EMP-002' AND t.term_name = 'Fall 2025'
  AND NOT EXISTS (SELECT 1 FROM sections WHERE course_id = c.id AND section_name = 'ATT-F' AND academic_term_id = t.id);

INSERT INTO sections (course_id, section_name, faculty_id, max_capacity, current_enrollment, academic_term_id)
SELECT c.id, 'ATT-G', f.id, 60, 24, t.id
FROM courses c, faculty f, academic_terms t
WHERE c.code = 'EE101' AND f.employee_id = 'EMP-007' AND t.term_name = 'Fall 2025'
  AND NOT EXISTS (SELECT 1 FROM sections WHERE course_id = c.id AND section_name = 'ATT-G' AND academic_term_id = t.id);

INSERT INTO sections (course_id, section_name, faculty_id, max_capacity, current_enrollment, academic_term_id)
SELECT c.id, 'ATT-H', f.id, 60, 27, t.id
FROM courses c, faculty f, academic_terms t
WHERE c.code = 'EE201' AND f.employee_id = 'EMP-008' AND t.term_name = 'Fall 2025'
  AND NOT EXISTS (SELECT 1 FROM sections WHERE course_id = c.id AND section_name = 'ATT-H' AND academic_term_id = t.id);

INSERT INTO sections (course_id, section_name, faculty_id, max_capacity, current_enrollment, academic_term_id)
SELECT c.id, 'ATT-I', f.id, 60, 20, t.id
FROM courses c, faculty f, academic_terms t
WHERE c.code = 'EE301' AND f.employee_id = 'EMP-007' AND t.term_name = 'Fall 2025'
  AND NOT EXISTS (SELECT 1 FROM sections WHERE course_id = c.id AND section_name = 'ATT-I' AND academic_term_id = t.id);

INSERT INTO sections (course_id, section_name, faculty_id, max_capacity, current_enrollment, academic_term_id)
SELECT c.id, 'ATT-J', f.id, 60, 25, t.id
FROM courses c, faculty f, academic_terms t
WHERE c.code = 'IT101' AND f.employee_id = 'EMP-003' AND t.term_name = 'Fall 2025'
  AND NOT EXISTS (SELECT 1 FROM sections WHERE course_id = c.id AND section_name = 'ATT-J' AND academic_term_id = t.id);

-- Sections for Spring 2026
INSERT INTO sections (course_id, section_name, faculty_id, max_capacity, current_enrollment, academic_term_id)
SELECT c.id, 'ATT-A', f.id, 60, 28, t.id
FROM courses c, faculty f, academic_terms t
WHERE c.code = 'CS101' AND f.employee_id = 'EMP-001' AND t.term_name = 'Spring 2026'
  AND NOT EXISTS (SELECT 1 FROM sections WHERE course_id = c.id AND section_name = 'ATT-A' AND academic_term_id = t.id);

INSERT INTO sections (course_id, section_name, faculty_id, max_capacity, current_enrollment, academic_term_id)
SELECT c.id, 'ATT-B', f.id, 60, 30, t.id
FROM courses c, faculty f, academic_terms t
WHERE c.code = 'CS201' AND f.employee_id = 'EMP-002' AND t.term_name = 'Spring 2026'
  AND NOT EXISTS (SELECT 1 FROM sections WHERE course_id = c.id AND section_name = 'ATT-B' AND academic_term_id = t.id);

INSERT INTO sections (course_id, section_name, faculty_id, max_capacity, current_enrollment, academic_term_id)
SELECT c.id, 'ATT-G', f.id, 60, 22, t.id
FROM courses c, faculty f, academic_terms t
WHERE c.code = 'EE101' AND f.employee_id = 'EMP-007' AND t.term_name = 'Spring 2026'
  AND NOT EXISTS (SELECT 1 FROM sections WHERE course_id = c.id AND section_name = 'ATT-G' AND academic_term_id = t.id);

-- =============================================
-- PART 2: Create enrollment records for 50 students
-- =============================================
WITH att_sections AS (
    SELECT sec.id AS section_id, sec.course_id, sec.academic_term_id
    FROM sections sec
    WHERE sec.section_name LIKE 'ATT-%'
),
att_students AS (
    SELECT s.id, s.enrollment_no,
           ROW_NUMBER() OVER (ORDER BY s.enrollment_no) AS rn
    FROM students s
    WHERE s.enrollment_no LIKE 'STU-00%'
    LIMIT 50
),
enrollment_inserts AS (
    INSERT INTO enrollments (student_id, course_id, academic_term_id, internal_marks, external_marks, total_marks, grade, attendance_percentage, status)
    SELECT
        ast.id, ats.course_id, ats.academic_term_id,
        ROUND((15 + random() * 35)::numeric, 1)::double precision,
        ROUND((15 + random() * 35)::numeric, 1)::double precision,
        NULL,
        CASE
            WHEN random() > 0.85 THEN 'F'
            WHEN random() > 0.65 THEN 'D'
            WHEN random() > 0.35 THEN 'C'
            WHEN random() > 0.15 THEN 'B'
            ELSE 'A'
        END,
        ROUND((50 + random() * 48)::numeric, 1)::double precision,
        'ENROLLED'
    FROM att_students ast
    CROSS JOIN att_sections ats
    WHERE (ast.rn % 5) < 3
      AND NOT EXISTS (
          SELECT 1 FROM enrollments e
          WHERE e.student_id = ast.id AND e.course_id = ats.course_id AND e.academic_term_id = ats.academic_term_id
      )
)
SELECT 1;

-- =============================================
-- PART 3: Create attendance sessions (32 sessions across 2 terms)
-- =============================================
WITH att_sec AS (
    SELECT sec.id, sec.course_id, sec.faculty_id, sec.academic_term_id,
           t.term_name, t.start_date
    FROM sections sec
    JOIN academic_terms t ON t.id = sec.academic_term_id
    WHERE sec.section_name LIKE 'ATT-%'
      AND t.term_name IN ('Fall 2025', 'Spring 2026')
),
-- Fall 2025 sessions (22 sessions)
fall_sessions AS (
    INSERT INTO attendance_sessions (course_id, section_id, faculty_id, academic_term_id, session_date, start_time, end_time, topic, status, created_by)
    SELECT
        a.course_id, a.id, a.faculty_id, a.academic_term_id,
        a.start_date + (g * 3),
        TIME '09:00',
        TIME '10:00',
        CASE (g % 6)
            WHEN 0 THEN 'Course Introduction'
            WHEN 1 THEN 'Fundamentals - Part 1'
            WHEN 2 THEN 'Fundamentals - Part 2'
            WHEN 3 THEN 'Mid-term Review'
            WHEN 4 THEN 'Advanced Topics'
            ELSE 'Guest Lecture'
        END,
        'COMPLETED',
        (SELECT id FROM users WHERE username = 'admin')
    FROM att_sec a
    CROSS JOIN generate_series(0, 7) g
    WHERE a.term_name = 'Fall 2025'
    ON CONFLICT (section_id, academic_term_id, session_date, start_time) DO NOTHING
),
-- Spring 2026 sessions (10 sessions)
spring_sessions AS (
    INSERT INTO attendance_sessions (course_id, section_id, faculty_id, academic_term_id, session_date, start_time, end_time, topic, status, created_by)
    SELECT
        a.course_id, a.id, a.faculty_id, a.academic_term_id,
        a.start_date + (g * 3),
        TIME '10:00',
        TIME '11:00',
        CASE (g % 4)
            WHEN 0 THEN 'Semester Kickoff'
            WHEN 1 THEN 'Core Module - Part 1'
            WHEN 2 THEN 'Core Module - Part 2'
            ELSE 'Lab Session'
        END,
        CASE WHEN g < 3 THEN 'COMPLETED' ELSE 'SCHEDULED' END,
        (SELECT id FROM users WHERE username = 'admin')
    FROM att_sec a
    CROSS JOIN generate_series(0, 3) g
    WHERE a.term_name = 'Spring 2026'
    ON CONFLICT (section_id, academic_term_id, session_date, start_time) DO NOTHING
)
SELECT 1;

-- =============================================
-- PART 4: Create attendance records (300+ records)
-- =============================================
WITH session_data AS (
    SELECT s.id AS session_id, s.section_id, s.academic_term_id,
           sec.course_id
    FROM attendance_sessions s
    JOIN sections sec ON sec.id = s.section_id
    WHERE sec.section_name LIKE 'ATT-%'
),
enrolled AS (
    SELECT e.student_id, e.course_id, e.academic_term_id
    FROM enrollments e
    WHERE e.status = 'ENROLLED'
),
attendance_inserts AS (
    INSERT INTO attendance_records (session_id, student_id, status, marked_by, notes)
    SELECT
        sd.session_id,
        e.student_id,
        CASE
            WHEN (ROW_NUMBER() OVER (PARTITION BY sd.session_id ORDER BY e.student_id) % 10) = 0 THEN 'ABSENT'
            WHEN (ROW_NUMBER() OVER (PARTITION BY sd.session_id ORDER BY e.student_id) % 10) = 1 THEN 'EXCUSED'
            ELSE 'PRESENT'
        END,
        (SELECT id FROM users WHERE username = 'admin'),
        CASE
            WHEN (ROW_NUMBER() OVER (PARTITION BY sd.session_id ORDER BY e.student_id) % 10) = 0 THEN 'Absent without notice'
            WHEN (ROW_NUMBER() OVER (PARTITION BY sd.session_id ORDER BY e.student_id) % 10) = 1 THEN 'Medical leave approved'
            ELSE NULL
        END
    FROM session_data sd
    JOIN enrolled e ON e.course_id = sd.course_id AND e.academic_term_id = sd.academic_term_id
    WHERE NOT EXISTS (
        SELECT 1 FROM attendance_records ar
        WHERE ar.session_id = sd.session_id AND ar.student_id = e.student_id
    )
)
SELECT 1;

-- =============================================
-- PART 5: Create attendance import and records
-- =============================================
WITH admin_user AS (
    SELECT id FROM users WHERE username = 'admin'
),
inserted_import AS (
    INSERT INTO attendance_imports (filename, source, uploaded_by, status, total_rows, valid_rows, invalid_rows, duplicate_rows, conflict_rows, unknown_students, unknown_courses)
    SELECT 'attendance_fall2025_batch1.csv', 'CSV', au.id, 'COMPLETED', 50, 43, 2, 3, 1, 1, 0
    FROM admin_user au
    RETURNING id
),
inserted_import_records AS (
    INSERT INTO attendance_import_records
        (import_id, row_number, enrollment_no, student_name, course_code, section_name,
         session_date, status, normalized_status, matched_student_id, matched_session_id, validation_status)
    SELECT
        ii.id, v.rn, v.enrollment_no, v.student_name, v.course_code, 'ATT-A',
        v.session_date::date, v.status, v.status,
        (SELECT s.id FROM students s WHERE s.enrollment_no = v.enrollment_no LIMIT 1),
        (SELECT sess.id FROM attendance_sessions sess
         JOIN sections sec ON sec.id = sess.section_id
         WHERE sec.course_id = (SELECT c.id FROM courses c WHERE c.code = v.course_code LIMIT 1)
           AND sec.section_name = 'ATT-A'
           AND sess.session_date = v.session_date::date
         LIMIT 1),
        v.val_status
    FROM inserted_import ii
    CROSS JOIN (VALUES
        (1,  'STU-0001', 'Aarav Sharma',      'CS101', '2025-08-18', 'PRESENT', 'VALID'),
        (2,  'STU-0002', 'Diya Patel',         'CS101', '2025-08-18', 'PRESENT', 'VALID'),
        (3,  'STU-0003', 'Rohan Verma',        'CS101', '2025-08-18', 'ABSENT',  'VALID'),
        (4,  'STU-0004', 'Ananya Singh',       'CS101', '2025-08-21', 'PRESENT', 'VALID'),
        (5,  'STU-0005', 'Kabir Mehta',        'CS101', '2025-08-21', 'EXCUSED', 'VALID'),
        (6,  'STU-0006', 'Priya Gupta',        'CS201', '2025-08-24', 'PRESENT', 'VALID'),
        (7,  'STU-0007', 'Vikram Rao',         'CS201', '2025-08-24', 'PRESENT', 'VALID'),
        (8,  'STU-0008', 'Meera Nair',         'CS201', '2025-08-27', 'ABSENT',  'VALID'),
        (9,  'STU-0009', 'Arjun Reddy',        'CS201', '2025-08-27', 'PRESENT', 'VALID'),
        (10, 'STU-0010', 'Sneha Joshi',        'CS301', '2025-08-30', 'PRESENT', 'VALID'),
        (11, 'STU-0011', 'Karthik Iyer',       'CS301', '2025-08-30', 'ABSENT',  'VALID'),
        (12, 'STU-0012', 'Nisha Agarwal',      'CS302', '2025-09-02', 'PRESENT', 'VALID'),
        (13, 'STU-0001', 'Aarav Sharma',       'CS101', '2025-08-18', 'PRESENT', 'DUPLICATE'),
        (14, 'STU-0013', 'Aditya Mishra',      'CS302', '2025-09-02', 'PRESENT', 'VALID'),
        (15, 'STU-0014', 'Isha Desai',         'CS401', '2025-09-05', 'ABSENT',  'CONFLICT'),
        (16, 'STU-0015', 'Rahul Bhatt',        'CS401', '2025-09-05', 'PRESENT', 'VALID'),
        (17, 'STU-0016', 'Pooja Bose',         'CS402', '2025-09-08', 'EXCUSED', 'VALID'),
        (18, 'STU-0017', 'Karan Banerjee',     'CS402', '2025-09-08', 'PRESENT', 'VALID'),
        (19, 'STU-0018', 'Divya Deshpande',    'EE101', '2025-09-11', 'PRESENT', 'VALID'),
        (20, 'STU-0019', 'Amit Tiwari',        'EE101', '2025-09-11', 'ABSENT',  'INVALID'),
        (21, 'STU-0020', 'Neha Choudhary',     'EE201', '2025-09-14', 'PRESENT', 'VALID'),
        (22, 'STU-0021', 'Sakshi Kumar',       'EE201', '2025-09-14', 'PRESENT', 'VALID'),
        (23, 'STU-0022', 'Varun Sinha',        'EE301', '2025-09-17', 'ABSENT',  'VALID'),
        (24, 'STU-0023', 'Tanvi Jain',         'EE301', '2025-09-17', 'PRESENT', 'VALID'),
        (25, 'STU-0024', 'Nikhil Kulkarni',    'IT101', '2025-09-20', 'PRESENT', 'VALID'),
        (26, 'STU-0025', 'Simran Patwardhan',  'IT101', '2025-09-20', 'EXCUSED', 'VALID'),
        (27, 'STU-0026', 'Gaurav Hegde',       'CS101', '2025-09-23', 'PRESENT', 'VALID'),
        (28, 'STU-0027', 'Priti Nayak',        'CS101', '2025-09-23', 'PRESENT', 'VALID'),
        (29, 'STU-0028', 'Manish Prabhu',      'CS201', '2025-09-26', 'ABSENT',  'VALID'),
        (30, 'STU-0029', 'Ritu Saxena',        'CS201', '2025-09-26', 'PRESENT', 'VALID'),
        (31, 'STU-0030', 'Deepak Pillai',      'CS301', '2025-09-29', 'PRESENT', 'VALID'),
        (32, 'STU-0031', 'Swati Thakur',       'CS301', '2025-09-29', 'ABSENT',  'VALID'),
        (33, 'STU-0032', 'Saurabh Chauhan',    'CS401', '2025-10-02', 'PRESENT', 'VALID'),
        (34, 'STU-0033', 'Kavita Malhotra',    'CS401', '2025-10-02', 'EXCUSED', 'VALID'),
        (35, 'STU-0034', 'Nitin Kamath',       'CS402', '2025-10-05', 'PRESENT', 'VALID'),
        (36, 'STU-0035', 'Geeta Bhat',         'CS402', '2025-10-05', 'PRESENT', 'VALID'),
        (37, 'STU-0036', 'Sanjay Rawat',       'EE101', '2025-10-08', 'ABSENT',  'VALID'),
        (38, 'STU-0037', 'Rekha Raman',        'EE101', '2025-10-08', 'PRESENT', 'VALID'),
        (39, 'STU-0038', 'Raj Solanki',        'EE201', '2025-10-11', 'PRESENT', 'VALID'),
        (40, 'STU-0039', 'Asha Iyengar',       'EE201', '2025-10-11', 'ABSENT',  'VALID'),
        (41, 'STU-0040', 'Vivek Shankar',      'EE301', '2025-10-14', 'PRESENT', 'VALID'),
        (42, 'STU-0041', 'Nandini Krishnan',   'EE301', '2025-10-14', 'EXCUSED', 'VALID'),
        (43, 'STU-0042', 'Arun Menon',         'IT101', '2025-10-17', 'PRESENT', 'VALID'),
        (44, 'STU-0043', 'Sarita Garg',        'IT101', '2025-10-17', 'ABSENT',  'UNKNOWN_STUDENT'),
        (45, 'STU-0044', 'Suresh Singh',       'CS101', '2025-10-20', 'PRESENT', 'VALID'),
        (46, 'STU-0045', 'Lakshmi Yadav',      'CS101', '2025-10-20', 'PRESENT', 'DUPLICATE'),
        (47, 'STU-0046', 'Ramesh Das',         'CS201', '2025-10-23', 'ABSENT',  'VALID'),
        (48, 'STU-0047', 'Pallavi Mukherjee',  'CS201', '2025-10-23', 'PRESENT', 'VALID'),
        (49, 'STU-0048', 'Bharat Biswas',      'CS301', '2025-10-26', 'PRESENT', 'VALID'),
        (50, 'STU-0049', 'Meena Sarkar',       'CS301', '2025-10-26', 'EXCUSED', 'VALID')
    ) AS v(rn, enrollment_no, student_name, course_code, session_date, status, val_status)
    RETURNING id, matched_session_id, matched_student_id, normalized_status, validation_status
)
SELECT 1;

-- =============================================
-- PART 6: Create attendance conflicts
-- =============================================
INSERT INTO attendance_conflicts
    (import_record_id, existing_record_id, session_id, student_id, existing_status, imported_status, resolution, resolved_by, resolved_at, reason)
SELECT
    ir.id,
    ar.id,
    ir.matched_session_id,
    ir.matched_student_id,
    ar.status,
    ir.normalized_status,
    'USE_IMPORTED',
    (SELECT id FROM users WHERE username = 'admin'),
    NOW(),
    'Imported data overrides manual entry - verified with student'
FROM attendance_import_records ir
JOIN attendance_records ar ON ar.session_id = ir.matched_session_id AND ar.student_id = ir.matched_student_id
WHERE ir.validation_status = 'CONFLICT'
  AND ir.matched_session_id IS NOT NULL
  AND ir.matched_student_id IS NOT NULL
LIMIT 1;

-- =============================================
-- PART 7: Create audit log entries
-- =============================================
INSERT INTO attendance_audit_log (user_id, operation, resource_type, resource_id, before_state, after_state, details)
SELECT
    (SELECT id FROM users WHERE username = 'admin'),
    v.operation,
    v.resource_type,
    s.id,
    v.before_state::jsonb,
    v.after_state::jsonb,
    v.details
FROM attendance_sessions s
CROSS JOIN (VALUES
    ('SESSION_CREATED', 'SESSION', NULL,         '{"status":"SCHEDULED"}', 'Attendance session created'),
    ('SESSION_UPDATED', 'SESSION', '{"status":"SCHEDULED"}', '{"status":"COMPLETED"}', 'Session marked as completed')
) AS v(operation, resource_type, before_state, after_state, details)
WHERE s.section_id IN (SELECT id FROM sections WHERE section_name LIKE 'ATT-%')
LIMIT 20;

-- =============================================
-- PART 8: Ensure institutional policy exists
-- =============================================
INSERT INTO institutional_policies (policy_key, policy_value, description, updated_by)
SELECT 'minimum_attendance_percentage', '75', 'Minimum attendance percentage required for students', (SELECT id FROM users WHERE username = 'admin')
WHERE NOT EXISTS (SELECT 1 FROM institutional_policies WHERE policy_key = 'minimum_attendance_percentage');
