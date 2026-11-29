-- V2: Seed realistic data (PostgreSQL)

WITH dept_inserts AS (
    INSERT INTO departments (code, name, description) VALUES
        ('CSE', 'Computer Science & Engineering', 'Department of Computer Science and Engineering'),
        ('IT', 'Information Technology', 'Department of Information Technology'),
        ('ECE', 'Electronics & Communication Engineering', 'Department of Electronics and Communication Engineering'),
        ('ME', 'Mechanical Engineering', 'Department of Mechanical Engineering'),
        ('CE', 'Civil Engineering', 'Department of Civil Engineering'),
        ('EE', 'Electrical Engineering', 'Department of Electrical Engineering'),
        ('CH', 'Chemical Engineering', 'Department of Chemical Engineering')
    RETURNING id, code
),
dept AS (
    SELECT id, code, ROW_NUMBER() OVER (ORDER BY code) AS rn FROM dept_inserts
),
term_inserts AS (
    INSERT INTO academic_terms (term_name, academic_year, semester_number, start_date, end_date) VALUES
        ('Fall 2025', '2025-26', 1, '2025-08-01', '2025-12-15'),
        ('Spring 2026', '2025-26', 2, '2026-01-05', '2026-05-20'),
        ('Fall 2026', '2026-27', 1, '2026-08-01', '2026-12-15')
    RETURNING id, semester_number
),
terms AS (
    SELECT id, semester_number, ROW_NUMBER() OVER (ORDER BY semester_number) AS rn FROM term_inserts
),
course_inserts AS (
    INSERT INTO courses (code, name, description, credits, department_id, semester_offered)
    SELECT v.code, v.name, v.description, v.credits, d.id, v.sem
    FROM (VALUES
        ('CS101', 'Introduction to Programming', 'Fundamentals of programming using Python', 4, 'CSE', 1),
        ('CS201', 'Data Structures', 'Arrays, linked lists, trees, graphs', 4, 'CSE', 2),
        ('CS301', 'Algorithms', 'Algorithm design and analysis', 4, 'CSE', 3),
        ('CS302', 'Database Systems', 'Relational databases and SQL', 3, 'CSE', 3),
        ('CS401', 'Operating Systems', 'Process management, memory, file systems', 4, 'CSE', 4),
        ('CS402', 'Computer Networks', 'TCP/IP, network protocols', 3, 'CSE', 4),
        ('CS501', 'Machine Learning', 'Supervised and unsupervised learning', 4, 'CSE', 5),
        ('CS502', 'Web Development', 'Full-stack web development', 3, 'CSE', 5),
        ('CS503', 'Cloud Computing', 'AWS, Docker, Kubernetes', 3, 'CSE', 5),
        ('CS601', 'Artificial Intelligence', 'AI fundamentals and applications', 4, 'CSE', 6),
        ('CS602', 'Cyber Security', 'Network security and cryptography', 3, 'CSE', 6),
        ('CS701', 'Deep Learning', 'Neural networks and transformers', 4, 'CSE', 7),
        ('IT101', 'Web Technologies', 'HTML, CSS, JavaScript fundamentals', 3, 'IT', 1),
        ('IT201', 'Software Engineering', 'SDLC, agile, testing', 4, 'IT', 2),
        ('IT301', 'Mobile App Development', 'Android and iOS development', 3, 'IT', 3),
        ('IT401', 'Cybersecurity', 'Network security and ethical hacking', 4, 'IT', 4),
        ('IT501', 'Data Analytics', 'Big data and visualization', 3, 'IT', 5),
        ('IT601', 'DevOps Engineering', 'CI/CD pipelines and infrastructure', 3, 'IT', 6),
        ('EC101', 'Basic Electronics', 'Circuit analysis and components', 4, 'ECE', 1),
        ('EC201', 'Digital Electronics', 'Logic gates, microprocessors', 4, 'ECE', 2),
        ('EC301', 'Signal Processing', 'DSP fundamentals', 4, 'ECE', 3),
        ('EC401', 'Communication Systems', 'Analog and digital communication', 4, 'ECE', 4),
        ('EC501', 'VLSI Design', 'Chip design and fabrication', 3, 'ECE', 5),
        ('EC601', 'Embedded Systems', 'Microcontroller programming', 3, 'ECE', 6),
        ('ME101', 'Engineering Mechanics', 'Statics and dynamics', 4, 'ME', 1),
        ('ME201', 'Thermodynamics', 'Laws of thermodynamics', 4, 'ME', 2),
        ('ME301', 'Fluid Mechanics', 'Fluid dynamics and applications', 4, 'ME', 3),
        ('ME401', 'Machine Design', 'Design of machine elements', 4, 'ME', 4),
        ('ME501', 'Robotics', 'Industrial robotics and automation', 3, 'ME', 5),
        ('ME601', 'CAD/CAM', 'Computer-aided design and manufacturing', 3, 'ME', 6),
        ('CE101', 'Engineering Drawing', 'Technical drawing and CAD', 3, 'CE', 1),
        ('CE201', 'Surveying', 'Land surveying techniques', 3, 'CE', 2),
        ('CE301', 'Structural Analysis', 'Analysis of structures', 4, 'CE', 3),
        ('CE401', 'Construction Technology', 'Modern construction methods', 3, 'CE', 4),
        ('CE501', 'Environmental Engineering', 'Water and air pollution control', 4, 'CE', 5),
        ('EE101', 'Circuit Theory', 'Electrical circuit fundamentals', 4, 'EE', 1),
        ('EE201', 'Power Systems', 'Generation, transmission, distribution', 4, 'EE', 2),
        ('EE301', 'Control Systems', 'Feedback control theory', 4, 'EE', 3),
        ('EE401', 'Power Electronics', 'Converters and inverters', 3, 'EE', 4),
        ('EE501', 'Renewable Energy', 'Solar, wind, and hydro systems', 3, 'EE', 5),
        ('CH101', 'Engineering Chemistry', 'Chemical fundamentals', 4, 'CH', 1),
        ('CH201', 'Organic Chemistry', 'Carbon compounds and reactions', 4, 'CH', 2),
        ('CH301', 'Chemical Process Calculations', 'Material and energy balances', 4, 'CH', 3),
        ('CH401', 'Fluid Dynamics', 'Fluid flow in chemical processes', 3, 'CH', 4),
        ('CH501', 'Process Control', 'Instrumentation and control', 3, 'CH', 5)
    ) AS v(code, name, description, credits, dept_code, sem)
    JOIN dept d ON d.code = v.dept_code
    RETURNING id, code
),
courses AS (
    SELECT id, code, ROW_NUMBER() OVER (ORDER BY code) AS rn FROM course_inserts
),
faculty_inserts AS (
    INSERT INTO faculty (employee_id, first_name, last_name, email, phone, department_id, designation, teaching_hours, courses_count, workload, status)
    SELECT emp_id, fn, ln, email, phone, d.id, desig, tch, crs, wl, st
    FROM (VALUES
        ('EMP-001', 'Rajesh', 'Kumar', 'rajesh.kumar@campus.edu', '9876543210', 'CSE', 'Professor', 22, 4, 112, 'IN_CLASS'),
        ('EMP-002', 'Sunita', 'Sharma', 'sunita.sharma@campus.edu', '9876543211', 'CSE', 'Associate Professor', 12, 2, 64, 'AVAILABLE'),
        ('EMP-003', 'Amit', 'Desai', 'amit.desai@campus.edu', '9876543212', 'IT', 'Professor', 18, 3, 98, 'IN_CLASS'),
        ('EMP-004', 'Priya', 'Menon', 'priya.menon@campus.edu', '9876543213', 'CSE', 'Assistant Professor', 16, 3, 88, 'AVAILABLE'),
        ('EMP-005', 'Sanjay', 'Mishra', 'sanjay.mishra@campus.edu', '9876543214', 'IT', 'Associate Professor', 14, 2, 72, 'ON_LEAVE'),
        ('EMP-006', 'Kavita', 'Singh', 'kavita.singh@campus.edu', '9876543215', 'CSE', 'Professor', 20, 4, 105, 'IN_CLASS'),
        ('EMP-007', 'Vikram', 'Patel', 'vikram.patel@campus.edu', '9876543216', 'ECE', 'Professor', 18, 3, 92, 'AVAILABLE'),
        ('EMP-008', 'Neha', 'Gupta', 'neha.gupta@campus.edu', '9876543217', 'ECE', 'Assistant Professor', 14, 2, 70, 'IN_CLASS'),
        ('EMP-009', 'Anil', 'Joshi', 'anil.joshi@campus.edu', '9876543218', 'ME', 'Professor', 20, 3, 100, 'AVAILABLE'),
        ('EMP-010', 'Meera', 'Reddy', 'meera.reddy@campus.edu', '9876543219', 'ME', 'Associate Professor', 16, 2, 82, 'IN_CLASS'),
        ('EMP-011', 'Suresh', 'Nair', 'suresh.nair@campus.edu', '9876543220', 'CE', 'Professor', 18, 3, 90, 'AVAILABLE'),
        ('EMP-012', 'Deepa', 'Iyer', 'deepa.iyer@campus.edu', '9876543221', 'CE', 'Assistant Professor', 14, 2, 68, 'ON_LEAVE'),
        ('EMP-013', 'Manoj', 'Tiwari', 'manoj.tiwari@campus.edu', '9876543222', 'CSE', 'Associate Professor', 18, 3, 95, 'IN_CLASS'),
        ('EMP-014', 'Lata', 'Verma', 'lata.verma@campus.edu', '9876543223', 'IT', 'Professor', 16, 2, 80, 'AVAILABLE'),
        ('EMP-015', 'Ravi', 'Choudhary', 'ravi.choudhary@campus.edu', '9876543224', 'ECE', 'Professor', 20, 3, 102, 'IN_CLASS'),
        ('EMP-016', 'Pooja', 'Bhatt', 'pooja.bhatt@campus.edu', '9876543225', 'CSE', 'Assistant Professor', 14, 2, 72, 'AVAILABLE'),
        ('EMP-017', 'Gopal', 'Krishnan', 'gopal.krishnan@campus.edu', '9876543226', 'ME', 'Associate Professor', 16, 2, 84, 'IN_CLASS'),
        ('EMP-018', 'Shweta', 'Bose', 'shweta.bose@campus.edu', '9876543227', 'CE', 'Professor', 18, 3, 94, 'AVAILABLE'),
        ('EMP-019', 'Ashok', 'Banerjee', 'ashok.banerjee@campus.edu', '9876543228', 'CSE', 'Professor', 20, 4, 108, 'IN_CLASS'),
        ('EMP-020', 'Kiran', 'Deshpande', 'kiran.deshpande@campus.edu', '9876543229', 'IT', 'Assistant Professor', 12, 2, 62, 'AVAILABLE'),
        ('EMP-021', 'Ranjit', 'Sinha', 'ranjit.sinha@campus.edu', '9876543230', 'ECE', 'Associate Professor', 16, 2, 78, 'IN_CLASS'),
        ('EMP-022', 'Usha', 'Rao', 'usha.rao@campus.edu', '9876543231', 'ME', 'Professor', 18, 3, 96, 'AVAILABLE'),
        ('EMP-023', 'Dinesh', 'Chandra', 'dinesh.chandra@campus.edu', '9876543232', 'CE', 'Associate Professor', 14, 2, 74, 'ON_LEAVE'),
        ('EMP-024', 'Anjali', 'Kulkarni', 'anjali.kulkarni@campus.edu', '9876543233', 'CSE', 'Assistant Professor', 14, 2, 70, 'AVAILABLE'),
        ('EMP-025', 'Hari', 'Prasad', 'hari.prasad@campus.edu', '9876543234', 'IT', 'Professor', 18, 3, 92, 'IN_CLASS'),
        ('EMP-026', 'Sudha', 'Murthy', 'sudha.murthy@campus.edu', '9876543235', 'ECE', 'Professor', 16, 2, 86, 'AVAILABLE'),
        ('EMP-027', 'Prakash', 'Rao', 'prakash.rao@campus.edu', '9876543236', 'ME', 'Associate Professor', 14, 2, 76, 'IN_CLASS'),
        ('EMP-028', 'Geeta', 'Pandey', 'geeta.pandey@campus.edu', '9876543237', 'CE', 'Assistant Professor', 12, 2, 66, 'AVAILABLE'),
        ('EMP-029', 'Nitin', 'Garg', 'nitin.garg@campus.edu', '9876543238', 'CSE', 'Professor', 20, 3, 100, 'IN_CLASS'),
        ('EMP-030', 'Rekha', 'Jain', 'rekha.jain@campus.edu', '9876543239', 'IT', 'Associate Professor', 16, 2, 82, 'AVAILABLE'),
        ('EMP-031', 'Vivek', 'Malhotra', 'vivek.malhotra@campus.edu', '9876543240', 'ECE', 'Professor', 18, 3, 94, 'AVAILABLE'),
        ('EMP-032', 'Sarita', 'Chauhan', 'sarita.chauhan@campus.edu', '9876543241', 'EE', 'Professor', 20, 3, 102, 'IN_CLASS'),
        ('EMP-033', 'Ramesh', 'Kulkarni', 'ramesh.kulkarni@campus.edu', '9876543242', 'EE', 'Associate Professor', 16, 2, 80, 'AVAILABLE'),
        ('EMP-034', 'Pallavi', 'Deshmukh', 'pallavi.deshmukh@campus.edu', '9876543243', 'CH', 'Professor', 18, 3, 96, 'IN_CLASS'),
        ('EMP-035', 'Arun', 'Bhat', 'arun.bhat@campus.edu', '9876543244', 'CH', 'Associate Professor', 14, 2, 72, 'AVAILABLE'),
        ('EMP-036', 'Nandini', 'Kamath', 'nandini.kamath@campus.edu', '9876543245', 'CSE', 'Assistant Professor', 12, 2, 62, 'AVAILABLE'),
        ('EMP-037', 'Satish', 'Kulkarni', 'satish.kulkarni@campus.edu', '9876543246', 'IT', 'Professor', 20, 4, 108, 'IN_CLASS'),
        ('EMP-038', 'Meena', 'Iyengar', 'meena.iyengar@campus.edu', '9876543247', 'ECE', 'Assistant Professor', 14, 2, 70, 'AVAILABLE'),
        ('EMP-039', 'Bharat', 'Rawat', 'bharat.rawat@campus.edu', '9876543248', 'ME', 'Professor', 18, 3, 92, 'IN_CLASS'),
        ('EMP-040', 'Kavitha', 'Raman', 'kavitha.raman@campus.edu', '9876543249', 'CE', 'Professor', 16, 2, 84, 'AVAILABLE'),
        ('EMP-041', 'Dharmesh', 'Solanki', 'dharmesh.solanki@campus.edu', '9876543250', 'EE', 'Assistant Professor', 14, 2, 68, 'ON_LEAVE'),
        ('EMP-042', 'Sangeeta', 'Hegde', 'sangeeta.hegde@campus.edu', '9876543251', 'CH', 'Assistant Professor', 12, 2, 64, 'AVAILABLE'),
        ('EMP-043', 'Mahesh', 'Prabhu', 'mahesh.prabhu@campus.edu', '9876543252', 'CSE', 'Professor', 22, 4, 110, 'IN_CLASS'),
        ('EMP-044', 'Uma', 'Shankar', 'uma.shankar@campus.edu', '9876543253', 'IT', 'Associate Professor', 16, 3, 86, 'AVAILABLE'),
        ('EMP-045', 'Ganesh', 'Patwardhan', 'ganesh.patwardhan@campus.edu', '9876543254', 'ECE', 'Professor', 18, 3, 98, 'IN_CLASS'),
        ('EMP-046', 'Lakshmi', 'Srinivasan', 'lakshmi.srinivasan@campus.edu', '9876543255', 'ME', 'Associate Professor', 14, 2, 76, 'AVAILABLE'),
        ('EMP-047', 'Rajiv', 'Aggarwal', 'rajiv.aggarwal@campus.edu', '9876543256', 'CE', 'Professor', 20, 3, 100, 'IN_CLASS'),
        ('EMP-048', 'Sunita', 'Kulkarni', 'sunita.kulkarni@campus.edu', '9876543257', 'EE', 'Professor', 18, 3, 94, 'AVAILABLE'),
        ('EMP-049', 'Ashwini', 'Nayak', 'ashwini.nayak@campus.edu', '9876543258', 'CH', 'Associate Professor', 16, 2, 82, 'IN_CLASS'),
        ('EMP-050', 'Deepak', 'Saxena', 'deepak.saxena@campus.edu', '9876543259', 'CSE', 'Associate Professor', 16, 3, 88, 'AVAILABLE'),
        ('EMP-051', 'Harish', 'Pillai', 'harish.pillai@campus.edu', '9876543260', 'IT', 'Professor', 18, 3, 96, 'IN_CLASS'),
        ('EMP-052', 'Jyoti', 'Thakur', 'jyoti.thakur@campus.edu', '9876543261', 'ECE', 'Assistant Professor', 14, 2, 70, 'AVAILABLE')
    ) AS v(emp_id, fn, ln, email, phone, dept_code, desig, tch, crs, wl, st)
    JOIN dept d ON d.code = v.dept_code
    RETURNING id, employee_id
),
fac AS (
    SELECT id, employee_id, ROW_NUMBER() OVER (ORDER BY employee_id) AS rn FROM faculty_inserts
)
SELECT 1;
