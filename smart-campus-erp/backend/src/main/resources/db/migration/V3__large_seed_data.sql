-- V3: Large seed data — 500+ students, sections, enrollments, 100k+ attendance

-- First names pool (100)
WITH first_names AS (
    SELECT name, ROW_NUMBER() OVER () AS rn FROM (
        SELECT unnest(ARRAY[
            'Aarav','Diya','Rohan','Ananya','Kabir','Priya','Vikram','Meera','Arjun','Sneha',
            'Karthik','Nisha','Aditya','Isha','Rahul','Pooja','Karan','Divya','Amit','Neha',
            'Rohan','Sakshi','Varun','Tanvi','Nikhil','Simran','Gaurav','Priti','Manish','Ritu',
            'Deepak','Swati','Saurabh','Kavita','Nitin','Geeta','Sanjay','Rekha','Raj','Asha',
            'Vivek','Nandini','Arun','Sarita','Suresh','Lakshmi','Ramesh','Pallavi','Bharat','Meena',
            'Dharmesh','Sangeeta','Mahesh','Uma','Ganesh','Kavitha','Rajiv','Sunita','Ashwini','Deepak',
            'Harish','Jyoti','Mohan','Leena','Anil','Sunita','Rakesh','Anjali','Vijay','Sudha',
            'Prakash','Geeta','Ashok','Rekha','Dinesh','Anjali','Hari','Sudha','Prakash','Nitin',
            'Rajan','Kamini','Sunil','Monica','Ajay','Indu','Alok','Suman','Vijay','Aarti',
            'Anil','Seema','Mohan','Kavita','Rakesh','Poonam','Sunil','Reena','Ajay','Sunita'
        ]) AS name
    ) sub
),
last_names AS (
    SELECT name, ROW_NUMBER() OVER () AS rn FROM (
        SELECT unnest(ARRAY[
            'Sharma','Patel','Verma','Singh','Mehta','Gupta','Rao','Nair','Reddy','Joshi',
            'Iyer','Agarwal','Mishra','Desai','Bhatt','Bose','Banerjee','Deshpande','Tiwari','Choudhary',
            'Kumar','Sinha','Jain','Kulkarni','Patwardhan','Hegde','Nayak','Prabhu','Saxena','Pillai',
            'Thakur','Chauhan','Malhotra','Kamath','Bhat','Rawat','Raman','Solanki','Iyengar','Shankar',
            'Krishnan','Menon','Garg','Singh','Yadav','Das','Mukherjee','Biswas','Sarkar','Dutta',
            'Chakraborty','Lahiri','Ghosh','Pal','Bose','Sen','Roy','Mitra','Dey','Basu'
        ]) AS name
    ) sub
),
depts AS (
    SELECT id, code, ROW_NUMBER() OVER (ORDER BY code) AS rn FROM departments
),
-- Generate 510 students
student_data AS (
    SELECT
        'STU-' || LPAD(g::text, 4, '0') AS enrollment_no,
        fn.name AS first_name,
        ln.name AS last_name,
        LOWER(fn.name || '.' || ln.name || g || '@campus.edu') AS email,
        d.id AS department_id,
        (g % 8) + 1 AS semester,
        (g % 4) + 1 AS section_num,
        ROUND((4.0 + random() * 6.0)::numeric, 2)::double precision AS cumulative_gpa,
        ROUND((4.0 + random() * 6.0)::numeric, 2)::double precision AS current_semester_gpa,
        ROUND((40 + random() * 55)::numeric, 1)::double precision AS attendance_pct,
        CASE WHEN random() > 0.1 THEN 'ACTIVE' WHEN random() > 0.5 THEN 'INACTIVE' ELSE 'GRADUATED' END AS status
    FROM generate_series(1, 510) g
    JOIN first_names fn ON fn.rn = ((g - 1) % 100) + 1
    JOIN last_names ln ON ln.rn = ((g - 1) % 60) + 1
    JOIN depts d ON d.rn = ((g - 1) % 7) + 1
),
inserted_students AS (
    INSERT INTO students (enrollment_no, first_name, last_name, email, department_id, semester, section, current_semester_gpa, cumulative_gpa, attendance_percentage, status)
    SELECT enrollment_no, first_name, last_name, email, department_id, semester,
        CASE section_num WHEN 1 THEN 'A' WHEN 2 THEN 'B' WHEN 3 THEN 'C' ELSE 'D' END AS section,
        current_semester_gpa, cumulative_gpa, attendance_pct, status
    FROM student_data
    RETURNING id, enrollment_no, department_id, semester
),
-- Create sections for active term
active_term AS (
    SELECT id FROM academic_terms WHERE active = TRUE LIMIT 1
),
section_inserts AS (
    INSERT INTO sections (course_id, section_name, faculty_id, max_capacity, current_enrollment, academic_term_id)
    SELECT
        c.id,
        CASE (g % 3) WHEN 0 THEN 'A' WHEN 1 THEN 'B' ELSE 'C' END,
        f.id,
        60,
        (random() * 40 + 20)::integer,
        t.id
    FROM generate_series(1, 45) g
    JOIN courses c ON c.code = (SELECT code FROM courses ORDER BY random() LIMIT 1)
    JOIN faculty f ON f.employee_id = 'EMP-' || LPAD(((g % 52) + 1)::text, 3, '0')
    CROSS JOIN active_term t
    RETURNING id, course_id
),
-- Enroll students in courses
enrollment_inserts AS (
    INSERT INTO enrollments (student_id, course_id, academic_term_id, internal_marks, external_marks, total_marks, grade, attendance_percentage, status)
    SELECT
        s.id,
        c.id,
        t.id,
        ROUND((10 + random() * 40)::numeric, 1)::double precision,
        ROUND((10 + random() * 40)::numeric, 1)::double precision,
        NULL,
        CASE
            WHEN random() > 0.9 THEN 'F'
            WHEN random() > 0.7 THEN 'D'
            WHEN random() > 0.4 THEN 'C'
            WHEN random() > 0.2 THEN 'B'
            ELSE 'A'
        END,
        ROUND((40 + random() * 55)::numeric, 1)::double precision,
        CASE WHEN random() > 0.1 THEN 'ENROLLED' ELSE 'DROPPED' END
    FROM inserted_students s
    CROSS JOIN (SELECT id FROM courses ORDER BY random() LIMIT 4) c
    CROSS JOIN (SELECT id FROM academic_terms WHERE active = TRUE LIMIT 1) t
    WHERE random() < 0.85
),
-- Generate 100,000+ attendance records
attendance_sections AS (
    SELECT id FROM sections LIMIT 30
)
INSERT INTO attendance (student_id, section_id, attendance_date, status)
SELECT
    s.id,
    asec.id,
    d::date,
    CASE
        WHEN random() < 0.82 THEN 'PRESENT'
        WHEN random() < 0.6 THEN 'ABSENT'
        ELSE 'LATE'
    END
FROM inserted_students s
CROSS JOIN attendance_sections asec
CROSS JOIN generate_series('2026-01-05'::date, '2026-05-20'::date, '1 day'::interval) d
WHERE EXTRACT(DOW FROM d) NOT IN (0, 6)
  AND random() < 0.08;

-- Update section enrollment counts
UPDATE sections s
SET current_enrollment = (
    SELECT COUNT(*)
    FROM enrollments e
    WHERE e.course_id = s.course_id
    AND e.academic_term_id = s.academic_term_id
    AND e.status = 'ENROLLED'
);
