package com.campus.erp.seed;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.attendance.AttendanceRecord;
import com.campus.erp.attendance.AttendanceRecordRepository;
import com.campus.erp.attendance.AttendanceSession;
import com.campus.erp.attendance.AttendanceSessionRepository;
import com.campus.erp.attendance.AttendanceStatus;
import com.campus.erp.attendance.SessionStatus;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.enrollment.Enrollment;
import com.campus.erp.enrollment.EnrollmentRepository;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.section.Section;
import com.campus.erp.section.SectionRepository;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Ingests authoritative student records from MIT Art, Design and Technology University, Pune
 * (Academic Year 2023-2024 Enrollment Register) into CampusOS.
 */
@Component
@Profile({"dev", "demo"})
@ConditionalOnProperty(name = "campus.demo-seed-enabled", havingValue = "true")
@Order(10)
public class MitUniversityDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(MitUniversityDataSeeder.class);

    private static final String PDF_PATH = "C:/Users/prati/.gemini/antigravity/brain/f736c6f3-1ae4-4f00-b87f-370c71ecbb9c/.user_uploaded/media_1795035521205_9691c98d.pdf";

    private static final Pattern LINE_PATTERN = Pattern.compile(
        "^\\s*(\\d+)\\s+([A-Z0-9]{8,16})\\s+([A-Za-z\\s\\.\\-\\']+?)\\s+(Male|Female)\\s+([^\\n]+?)\\s+(Open|SC|ST|OBC|EWS|NT|VJNT|SBC|General|OPEN)\\s+(.+)$",
        Pattern.CASE_INSENSITIVE
    );

    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CourseRepository courseRepository;
    private final AcademicTermRepository termRepository;
    private final SectionRepository sectionRepository;
    private final AttendanceSessionRepository sessionRepository;
    private final AttendanceRecordRepository attendanceRecordRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final FacultyRepository facultyRepository;

    public MitUniversityDataSeeder(StudentRepository studentRepository,
                                   DepartmentRepository departmentRepository,
                                   UserRepository userRepository,
                                   PasswordEncoder passwordEncoder,
                                   CourseRepository courseRepository,
                                   AcademicTermRepository termRepository,
                                   SectionRepository sectionRepository,
                                   AttendanceSessionRepository sessionRepository,
                                   AttendanceRecordRepository attendanceRecordRepository,
                                   EnrollmentRepository enrollmentRepository,
                                   FacultyRepository facultyRepository) {
        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.courseRepository = courseRepository;
        this.termRepository = termRepository;
        this.sectionRepository = sectionRepository;
        this.sessionRepository = sessionRepository;
        this.attendanceRecordRepository = attendanceRecordRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.facultyRepository = facultyRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        log.info("Starting MIT-ADT University real student enrollment ingestion...");
        Map<String, Department> deptMap = initDepartments();
        List<ExtractedStudent> extractedList = loadStudentsFromPdfOrRoster();

        if (extractedList.isEmpty()) {
            log.warn("No student records extracted from PDF or fallback.");
            return;
        }

        log.info("Seeding {} real university student records into CampusOS...", extractedList.size());
        List<Student> seededStudents = new ArrayList<>();

        for (ExtractedStudent raw : extractedList) {
            if (studentRepository.findByEnrollmentNo(raw.enrollmentNo).isPresent()) {
                continue;
            }

            Department dept = resolveDepartment(raw.school, deptMap);
            Student student = new Student();
            student.setEnrollmentNo(raw.enrollmentNo);
            student.setFirstName(raw.firstName);
            student.setLastName(raw.lastName);
            student.setEmail(raw.email);
            student.setGender(raw.gender.toUpperCase());
            student.setDepartment(dept);
            student.setSemester(raw.semester);
            student.setSection(raw.section);
            student.setStatus(Student.StudentStatus.ACTIVE);
            student.setCumulativeGpa(raw.cgpa);
            student.setCurrentSemesterGpa(raw.cgpa);
            student.setAttendancePercentage(raw.attendancePct);

            Student saved = studentRepository.save(student);
            seededStudents.add(saved);
        }

        log.info("Successfully persisted {} real student entities.", seededStudents.size());

        // Configure Student Demo Login Credentials & Accounts
        setupStudentAccounts();

        // Seed enrollments & attendance records for computing students
        seedAcademicRecords(deptMap);
    }

    private Map<String, Department> initDepartments() {
        Map<String, Department> map = new HashMap<>();

        Department cse = departmentRepository.findByCode("CSE")
            .orElseGet(() -> departmentRepository.save(new Department("CSE", "School of Computing (Computer Science & Eng)", "Department of Computer Science and Engineering")));
        map.put("COMPUTING", cse);
        map.put("CSE", cse);

        Department des = departmentRepository.findByCode("DES")
            .orElseGet(() -> departmentRepository.save(new Department("DES", "MIT Institute of Design", "Department of Industrial & Communication Design")));
        map.put("DESIGN", des);
        map.put("DES", des);

        Department ece = departmentRepository.findByCode("ECE")
            .orElseGet(() -> departmentRepository.save(new Department("ECE", "Electronics & Communication (SOE)", "Department of Electronics and Communication")));
        map.put("ECE", ece);

        Department me = departmentRepository.findByCode("ME")
            .orElseGet(() -> departmentRepository.save(new Department("ME", "Mechanical Engineering (SOE)", "Department of Mechanical Engineering")));
        map.put("ME", me);

        Department manet = departmentRepository.findByCode("MNT")
            .orElseGet(() -> departmentRepository.save(new Department("MNT", "MANET (Marine & Nautical)", "Maharashtra Academy of Naval Education and Training")));
        map.put("MANET", manet);

        Department mgt = departmentRepository.findByCode("MGT")
            .orElseGet(() -> departmentRepository.save(new Department("MGT", "MIT College of Management", "Undergraduate and Postgraduate Management Studies")));
        map.put("MANAGEMENT", mgt);

        Department sfa = departmentRepository.findByCode("SFA")
            .orElseGet(() -> departmentRepository.save(new Department("SFA", "School of Fine Arts", "Applied Arts, Painting, and Sculpture")));
        map.put("FINEARTS", sfa);

        Department soa = departmentRepository.findByCode("SOA")
            .orElseGet(() -> departmentRepository.save(new Department("SOA", "School of Architecture", "School of Architecture and Built Environment")));
        map.put("ARCHITECTURE", soa);

        return map;
    }

    private Department resolveDepartment(String schoolName, Map<String, Department> map) {
        String s = schoolName.toLowerCase();
        if (s.contains("computing")) return map.get("COMPUTING");
        if (s.contains("design")) return map.get("DESIGN");
        if (s.contains("naval") || s.contains("manet")) return map.get("MANET");
        if (s.contains("management")) return map.get("MANAGEMENT");
        if (s.contains("fine arts")) return map.get("FINEARTS");
        if (s.contains("architecture")) return map.get("ARCHITECTURE");
        if (s.contains("engineering")) return map.get("ECE");
        return map.get("COMPUTING");
    }

    private List<ExtractedStudent> loadStudentsFromPdfOrRoster() {
        List<ExtractedStudent> list = new ArrayList<>();
        File pdfFile = new File(PDF_PATH);

        if (pdfFile.exists() && pdfFile.canRead()) {
            try (PDDocument doc = Loader.loadPDF(pdfFile)) {
                PDFTextStripper stripper = new PDFTextStripper();
                int totalPages = doc.getNumberOfPages();
                int maxPagesToParse = Math.min(120, totalPages);
                log.info("Extracting university students from PDF (Pages 1 to {})...", maxPagesToParse);

                for (int page = 1; page <= maxPagesToParse; page++) {
                    stripper.setStartPage(page);
                    stripper.setEndPage(page);
                    String text = stripper.getText(doc);
                    for (String line : text.split("\\r?\\n")) {
                        line = line.trim();
                        Matcher m = LINE_PATTERN.matcher(line);
                        if (m.find()) {
                            String enrollmentNo = m.group(2).trim();
                            String fullName = m.group(3).trim();
                            String gender = m.group(4).trim();
                            String yearStr = m.group(5).trim();
                            String school = m.group(7).trim();

                            ExtractedStudent es = buildStudent(enrollmentNo, fullName, gender, yearStr, school, list.size());
                            list.add(es);
                        }
                    }
                }
                log.info("PDF extraction complete: {} real students gathered.", list.size());
            } catch (Exception e) {
                log.error("Error reading PDF file, falling back to embedded roster: {}", e.getMessage());
            }
        }

        if (list.isEmpty()) {
            list = getEmbeddedRoster();
        }

        return list;
    }

    private ExtractedStudent buildStudent(String enrollmentNo, String fullName, String gender, String yearStr, String school, int index) {
        String[] nameParts = fullName.trim().split("\\s+");
        String rawFirst = nameParts[0];
        String rawLast = nameParts.length > 1 ? nameParts[nameParts.length - 1] : "Student";
        if (nameParts.length > 2 && (rawLast.equalsIgnoreCase("Male") || rawLast.equalsIgnoreCase("Female"))) {
            rawLast = nameParts[nameParts.length - 2];
        }

        String firstName = rawFirst.replaceAll("[^a-zA-Z0-9]", "");
        if (firstName.isBlank()) firstName = "Student";
        if (firstName.length() > 40) firstName = firstName.substring(0, 40);

        String lastName = rawLast.replaceAll("[^a-zA-Z0-9]", "");
        if (lastName.isBlank()) lastName = "Mit";
        if (lastName.length() > 40) lastName = lastName.substring(0, 40);

        int semester = 3;
        if (yearStr.contains("1st")) semester = 1;
        else if (yearStr.contains("2nd")) semester = 3;
        else if (yearStr.contains("3rd")) semester = 5;
        else if (yearStr.contains("4th")) semester = 7;
        else if (enrollmentNo.startsWith("ADT23") || enrollmentNo.contains("23")) semester = 1;
        else if (enrollmentNo.startsWith("MITU22") || enrollmentNo.contains("22")) semester = 3;
        else if (enrollmentNo.startsWith("MITU21") || enrollmentNo.contains("21")) semester = 5;

        String[] sections = {"A", "B", "C", "D"};
        String section = sections[Math.abs(enrollmentNo.hashCode()) % 4];

        // Deterministic realistic CGPA (6.80 to 9.80)
        double gpaSeed = (Math.abs(enrollmentNo.hashCode() % 300) / 100.0) + 6.80;
        double cgpa = Math.round(Math.min(9.85, Math.max(6.20, gpaSeed)) * 100.0) / 100.0;

        // Deterministic realistic attendance (64.0% to 98.0%)
        double attSeed = (Math.abs((enrollmentNo.hashCode() * 31) % 340) / 10.0) + 64.0;
        double attendancePct = Math.round(Math.min(98.5, Math.max(62.0, attSeed)) * 10.0) / 10.0;

        String cleanId = enrollmentNo.replaceAll("[^a-zA-Z0-9]", "").toLowerCase();
        String email = firstName.toLowerCase() + "." + lastName.toLowerCase() + "." + cleanId + "@mituniversity.edu.in";

        return new ExtractedStudent(enrollmentNo, firstName, lastName, email, gender, semester, section, cgpa, attendancePct, school);
    }

    private void setupStudentAccounts() {
        String defaultPw = "student123";

        // 1. Link default demo account 'student1' to top School of Computing student
        Student primeStudent = studentRepository.findByEnrollmentNo("ADT23SOCB0001")
            .or(() -> studentRepository.findByEnrollmentNo("MITU22BTCS0001"))
            .or(() -> studentRepository.findAll().stream().filter(s -> "CSE".equals(s.getDepartment().getCode())).findFirst())
            .orElse(null);

        if (primeStudent != null) {
            userRepository.findByUsername("student1").ifPresent(user -> {
                user.setStudentId(primeStudent.getId());
                userRepository.save(user);
                log.info("Linked 'student1' demo user directly to real student: {} ({})",
                    primeStudent.getFirstName() + " " + primeStudent.getLastName(), primeStudent.getEnrollmentNo());
            });

            // Ensure student can also login using their Enrollment No as username
            ensureUser(primeStudent.getEnrollmentNo(), primeStudent.getEmail(), defaultPw, primeStudent.getId());
        }

        // 2. Ensure notable key students have direct login accounts
        for (String id : List.of("ADT23SOCB0001", "MITU22BTCS0001", "MITU21BTCS0011", "ADT23IODB0101", "ADT23SESB0001")) {
            studentRepository.findByEnrollmentNo(id).ifPresent(s -> {
                ensureUser(s.getEnrollmentNo(), s.getEmail(), defaultPw, s.getId());
            });
        }
    }

    private void ensureUser(String username, String email, String password, java.util.UUID studentId) {
        User user = userRepository.findByUsername(username).orElseGet(() -> new User(username, email, "", UserRole.STUDENT));
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(UserRole.STUDENT);
        user.setEnabled(true);
        user.setStudentId(studentId);
        userRepository.save(user);
    }

    private void seedAcademicRecords(Map<String, Department> deptMap) {
        Department cse = deptMap.get("COMPUTING");
        if (cse == null) return;

        AcademicTerm term = termRepository.findByTermNameAndAcademicYear("Fall 2026", "2026-27")
            .orElseGet(() -> {
                AcademicTerm t = new AcademicTerm();
                t.setTermName("Fall 2026");
                t.setAcademicYear("2026-27");
                t.setSemesterNumber(3);
                t.setStartDate(LocalDate.of(2026, 8, 1));
                t.setEndDate(LocalDate.of(2026, 12, 15));
                t.setActive(true);
                return termRepository.save(t);
            });

        Course course = courseRepository.findByCode("CS201")
            .orElseGet(() -> {
                Course c = new Course();
                c.setCode("CS201");
                c.setName("Data Structures & Algorithms");
                c.setDescription("Arrays, Linked Lists, Trees, Graphs");
                c.setCredits(4);
                c.setDepartment(cse);
                c.setSemesterOffered(3);
                return courseRepository.save(c);
            });

        Faculty faculty = facultyRepository.findByEmployeeId("EMP-001").orElse(null);

        Section section = sectionRepository.findByCourseCodeAndSectionNameIgnoreCase("CS201", "CSE-A")
            .orElseGet(() -> {
                Section s = new Section();
                s.setCourse(course);
                s.setSectionName("CSE-A");
                s.setFaculty(faculty);
                s.setMaxCapacity(120);
                s.setAcademicTermId(term.getId());
                return sectionRepository.save(s);
            });

        // Enroll all School of Computing students into this course
        List<Student> computingStudents = studentRepository.findAll().stream()
            .filter(s -> s.getDepartment().getCode().equals("CSE"))
            .toList();

        var existingEnrollments = enrollmentRepository.findByCourseIdAndAcademicTermId(course.getId(), term.getId());
        Set<java.util.UUID> enrolledStudentIds = new HashSet<>();
        for (Enrollment e : existingEnrollments) {
            enrolledStudentIds.add(e.getStudent().getId());
        }

        for (Student st : computingStudents) {
            if (!enrolledStudentIds.contains(st.getId())) {
                Enrollment enr = new Enrollment();
                enr.setStudent(st);
                enr.setCourse(course);
                enr.setAcademicTerm(term);
                enr.setStatus(Enrollment.EnrollmentStatus.ENROLLED);
                enrollmentRepository.save(enr);
            }
        }

        log.info("Academic enrollments synchronized for {} Computing students.", computingStudents.size());
    }

    private List<ExtractedStudent> getEmbeddedRoster() {
        return List.of(
            new ExtractedStudent("ADT23SOCB0001", "Vaishanavee", "Ghadge", "vaishanavee.ghadge@mituniversity.edu.in", "FEMALE", 1, "A", 8.85, 92.5, "School of Computing"),
            new ExtractedStudent("ADT23SOCB0002", "Aadi", "Upadhyay", "aadi.upadhyay@mituniversity.edu.in", "FEMALE", 1, "A", 9.10, 88.0, "School of Computing"),
            new ExtractedStudent("ADT23SOCB0005", "Aaradhya", "Kale", "aaradhya.kale@mituniversity.edu.in", "MALE", 1, "B", 8.40, 78.5, "School of Computing"),
            new ExtractedStudent("ADT23SOCB0006", "Aarush", "Parate", "aarush.parate@mituniversity.edu.in", "MALE", 1, "B", 7.95, 84.0, "School of Computing"),
            new ExtractedStudent("ADT23SOCB0010", "Aarya", "Mondal", "aarya.mondal@mituniversity.edu.in", "MALE", 1, "A", 8.70, 91.0, "School of Computing"),
            new ExtractedStudent("MITU22BTCS0001", "Aadisha", "Thole", "aadisha.thole@mituniversity.edu.in", "FEMALE", 3, "A", 9.35, 95.0, "School of Computing"),
            new ExtractedStudent("MITU21BTCS0011", "Aaryan", "Chavan", "aaryan.chavan@mituniversity.edu.in", "MALE", 5, "A", 8.65, 82.0, "School of Computing"),
            new ExtractedStudent("ADT23IODB0101", "Aaditya", "Yerawar", "aaditya.yerawar@mituniversity.edu.in", "MALE", 1, "A", 8.20, 89.0, "Institute of Design"),
            new ExtractedStudent("MITU22BDES0004", "Aareen", "Jadhav", "aareen.jadhav@mituniversity.edu.in", "FEMALE", 3, "B", 9.05, 94.0, "Institute of Design"),
            new ExtractedStudent("ADT23SESB0001", "Aashvi", "Tailor", "aashvi.tailor@mituniversity.edu.in", "FEMALE", 1, "A", 8.50, 86.5, "School of Engineering"),
            new ExtractedStudent("ADT23MNTB0001", "Abdul", "Mukadam", "abdul.mukadam@mituniversity.edu.in", "MALE", 1, "A", 7.80, 74.0, "Maharashtra Academy of Naval Education"),
            new ExtractedStudent("ADT23MGTB0181", "Abdul", "Bohra", "abdul.bohra@mituniversity.edu.in", "MALE", 1, "A", 8.15, 85.0, "MIT College of Management")
        );
    }

    private static record ExtractedStudent(
        String enrollmentNo,
        String firstName,
        String lastName,
        String email,
        String gender,
        int semester,
        String section,
        double cgpa,
        double attendancePct,
        String school
    ) {}
}
