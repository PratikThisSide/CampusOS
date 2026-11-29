-- Link seeded users to real students/faculty for personalized dashboards
-- Uses enrollment_no STU-0001 (first student from V3) and EMP-001 (first faculty from V2)
-- Safe: only updates where link is NULL, idempotent

UPDATE users
SET student_id = (SELECT id FROM students WHERE enrollment_no = 'STU-0001' LIMIT 1)
WHERE username = 'student1' AND student_id IS NULL;

UPDATE users
SET faculty_id = (SELECT id FROM faculty WHERE employee_id = 'EMP-001' LIMIT 1)
WHERE username = 'faculty1' AND faculty_id IS NULL;

-- Ensure H2 compatibility: LIMIT 1 works in both PostgreSQL and H2
