-- V16__faculty_course_assignments_and_hardening.sql
-- 1. Create faculty_course_assignments table
CREATE TABLE IF NOT EXISTS faculty_course_assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    faculty_id UUID NOT NULL REFERENCES faculty(id) ON DELETE CASCADE,
    course_id UUID NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    section_id UUID NOT NULL REFERENCES sections(id) ON DELETE CASCADE,
    academic_term_id UUID NOT NULL REFERENCES academic_terms(id) ON DELETE CASCADE,
    academic_year VARCHAR(9) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_fac_course_sec_term UNIQUE (faculty_id, course_id, section_id, academic_term_id)
);

CREATE INDEX IF NOT EXISTS idx_fca_faculty ON faculty_course_assignments(faculty_id);
CREATE INDEX IF NOT EXISTS idx_fca_course_section ON faculty_course_assignments(course_id, section_id);
CREATE INDEX IF NOT EXISTS idx_fca_term ON faculty_course_assignments(academic_term_id);
CREATE INDEX IF NOT EXISTS idx_fca_active ON faculty_course_assignments(active);

-- 2. Performance Indexes for Student Queries
CREATE INDEX IF NOT EXISTS idx_students_search_composite ON students(enrollment_no, last_name, first_name);
CREATE INDEX IF NOT EXISTS idx_students_dept_sem_sec ON students(department_id, semester, section);

-- 3. Seed Faculty Course Assignments from existing sections and terms
INSERT INTO faculty_course_assignments (id, faculty_id, course_id, section_id, academic_term_id, academic_year, active, created_at, updated_at)
SELECT 
    gen_random_uuid(),
    s.faculty_id,
    s.course_id,
    s.id,
    s.academic_term_id,
    COALESCE(t.academic_year, '2026-2027'),
    TRUE,
    now(),
    now()
FROM sections s
JOIN academic_terms t ON t.id = s.academic_term_id
WHERE s.faculty_id IS NOT NULL
ON CONFLICT (faculty_id, course_id, section_id, academic_term_id) DO NOTHING;

-- If faculty1 (EMP-001 Rajesh Kumar) has sections in CSE, ensure he is mapped to sections
INSERT INTO faculty_course_assignments (id, faculty_id, course_id, section_id, academic_term_id, academic_year, active, created_at, updated_at)
SELECT 
    gen_random_uuid(),
    f.id,
    sec.course_id,
    sec.id,
    sec.academic_term_id,
    '2026-2027',
    TRUE,
    now(),
    now()
FROM faculty f
CROSS JOIN LATERAL (
    SELECT s.id, s.course_id, s.academic_term_id 
    FROM sections s 
    LIMIT 3
) sec
WHERE f.employee_id = 'EMP-001'
ON CONFLICT (faculty_id, course_id, section_id, academic_term_id) DO NOTHING;

-- 4. Update student names to realistic, varied names across the student body
WITH name_pool AS (
    SELECT 
        s.id,
        (ARRAY[
            'Aarav','Diya','Rohan','Ananya','Kabir','Priya','Vikram','Meera','Arjun','Sneha',
            'Karthik','Nisha','Aditya','Isha','Rahul','Pooja','Karan','Divya','Amit','Neha',
            'Varun','Tanvi','Nikhil','Simran','Gaurav','Priti','Manish','Ritu','Deepak','Swati',
            'Saurabh','Kavita','Nitin','Geeta','Sanjay','Rekha','Raj','Asha','Vivek','Nandini',
            'Arun','Sarita','Suresh','Lakshmi','Ramesh','Pallavi','Bharat','Meena','Dharmesh','Sangeeta',
            'Mahesh','Uma','Ganesh','Kavitha','Rajiv','Sunita','Ashwini','Harish','Jyoti','Mohan',
            'Leena','Anil','Rakesh','Anjali','Vijay','Sudha','Prakash','Ashok','Dinesh','Hari',
            'Rajan','Kamini','Sunil','Monica','Ajay','Indu','Alok','Suman','Aarti','Seema',
            'Poonam','Dev','Kiran','Pranav','Aditi','Shreya','Rohit','Pooja','Sameer','Kavya',
            'Ishaan','Tanmay','Riddhima','Yash','Avani','Rhea','Ayush','Tanya','Rishabh','Bhavna'
        ])[1 + (abs(hashtext(s.id::text || 'first')) % 100)] AS new_first_name,
        (ARRAY[
            'Sharma','Patel','Verma','Singh','Mehta','Gupta','Rao','Nair','Reddy','Joshi',
            'Iyer','Agarwal','Mishra','Desai','Bhatt','Bose','Banerjee','Deshpande','Tiwari','Choudhary',
            'Kumar','Sinha','Jain','Kulkarni','Patwardhan','Hegde','Nayak','Prabhu','Saxena','Pillai',
            'Thakur','Chauhan','Malhotra','Kamath','Bhat','Rawat','Raman','Solanki','Iyengar','Shankar',
            'Krishnan','Menon','Garg','Yadav','Das','Mukherjee','Biswas','Sarkar','Dutta','Chakraborty',
            'Lahiri','Ghosh','Pal','Sen','Roy','Mitra','Dey','Basu','Chatterjee','Ganguly'
        ])[1 + (abs(hashtext(s.id::text || 'last')) % 60)] AS new_last_name
    FROM students s
)
UPDATE students s
SET 
    first_name = CASE WHEN s.enrollment_no = 'STU-0001' THEN 'Reena' ELSE np.new_first_name END,
    last_name = CASE WHEN s.enrollment_no = 'STU-0001' THEN 'Mukherjee' ELSE np.new_last_name END,
    email = CASE WHEN s.enrollment_no = 'STU-0001' THEN 'reena.mukherjee@campus.edu' ELSE LOWER(np.new_first_name || '.' || np.new_last_name || RIGHT(s.enrollment_no, 4) || '@campus.edu') END
FROM name_pool np
WHERE s.id = np.id;
