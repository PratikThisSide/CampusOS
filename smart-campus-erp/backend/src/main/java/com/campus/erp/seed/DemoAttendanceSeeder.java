package com.campus.erp.seed;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.attendance.AttendanceSession;
import com.campus.erp.attendance.AttendanceSessionRepository;
import com.campus.erp.attendance.AttendanceRecord;
import com.campus.erp.attendance.AttendanceRecordRepository;
import com.campus.erp.attendance.AttendanceStatus;
import com.campus.erp.attendance.SessionStatus;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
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
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Seeds the reference data required by the August_2026_Attendance_Import.xlsx demo file.
 * Runs only when the relevant records are missing (idempotent).
 */
@Component
@Profile({"dev", "demo"})
@ConditionalOnProperty(name = "campus.demo-seed-enabled", havingValue = "true")
@Transactional
public class DemoAttendanceSeeder implements ApplicationRunner {

    private static final String COURSE_CODE = "CS201";
    private static final String SECTION_NAME = "CSE-A";
    private static final String FACULTY_EMP_ID = "EMP-001";
    private static final String TERM_NAME = "Fall 2026";
    private static final LocalDate AUG_3_2026 = LocalDate.of(2026, 8, 3);
    private static final LocalDate DEMO_END_DATE = LocalDate.of(2026, 11, 18);
    private static final int[] ATTENDANCE_TARGETS = {100, 95, 92, 90, 88, 85, 82, 80, 78, 76, 74, 72, 68, 64, 60};

    private static final List<String[]> DEMO_STUDENTS = List.of(
        new String[]{"STU-0001", "Aarav", "Sharma"},
        new String[]{"STU-0002", "Ananya", "Singh"},
        new String[]{"STU-0003", "Rohan", "Kumar"},
        new String[]{"STU-0004", "Priya", "Verma"},
        new String[]{"STU-0005", "Aditya", "Raj"},
        new String[]{"STU-0006", "Sneha", "Gupta"},
        new String[]{"STU-0007", "Rahul", "Das"},
        new String[]{"STU-0008", "Kavya", "Nair"},
        new String[]{"STU-0009", "Vivek", "Patel"},
        new String[]{"STU-0010", "Ishita", "Roy"},
        new String[]{"STU-0011", "Arjun", "Mehta"},
        new String[]{"STU-0012", "Neha", "Kumari"},
        new String[]{"STU-0013", "Kunal", "Singh"},
        new String[]{"STU-0014", "Pooja", "Sinha"},
        new String[]{"STU-0015", "Siddharth", "Jain"}
    );

    private final DepartmentRepository departmentRepository;
    private final AcademicTermRepository termRepository;
    private final CourseRepository courseRepository;
    private final FacultyRepository facultyRepository;
    private final StudentRepository studentRepository;
    private final SectionRepository sectionRepository;
    private final AttendanceSessionRepository sessionRepository;
    private final AttendanceRecordRepository attendanceRecordRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;

    public DemoAttendanceSeeder(DepartmentRepository departmentRepository,
                                AcademicTermRepository termRepository,
                                CourseRepository courseRepository,
                                FacultyRepository facultyRepository,
                                StudentRepository studentRepository,
                                SectionRepository sectionRepository,
                                AttendanceSessionRepository sessionRepository,
                                AttendanceRecordRepository attendanceRecordRepository,
                                EnrollmentRepository enrollmentRepository,
                                UserRepository userRepository) {
        this.departmentRepository = departmentRepository;
        this.termRepository = termRepository;
        this.courseRepository = courseRepository;
        this.facultyRepository = facultyRepository;
        this.studentRepository = studentRepository;
        this.sectionRepository = sectionRepository;
        this.sessionRepository = sessionRepository;
        this.attendanceRecordRepository = attendanceRecordRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        seedReferenceData();
        linkDevUsers();
    }

    private void seedReferenceData() {
        Department dept = departmentRepository.findByCode("CSE")
            .orElseGet(() -> departmentRepository.save(new Department("CSE", "Computer Science & Engineering", "CS Dept")));

        AcademicTerm term = termRepository.findByTermNameAndAcademicYear(TERM_NAME, "2026-27")
            .orElseGet(() -> {
                AcademicTerm t = new AcademicTerm();
                t.setTermName(TERM_NAME);
                t.setAcademicYear("2026-27");
                t.setSemesterNumber(3);
                t.setStartDate(LocalDate.of(2026, 8, 1));
                t.setEndDate(LocalDate.of(2026, 12, 15));
                t.setActive(true);
                return termRepository.save(t);
            });

        Faculty faculty = facultyRepository.findByEmployeeId(FACULTY_EMP_ID)
            .orElseGet(() -> {
                Faculty f = new Faculty();
                f.setEmployeeId(FACULTY_EMP_ID);
                f.setFirstName("Rajesh");
                f.setLastName("Kumar");
                f.setEmail("demo-faculty@example.test");
                f.setDepartment(dept);
                f.setDesignation("Professor");
                f.setTeachingHours(18);
                f.setCoursesCount(3);
                f.setWorkload(95);
                f.setStatus(Faculty.FacultyStatus.AVAILABLE);
                return facultyRepository.save(f);
            });

        Course course = courseRepository.findByCode(COURSE_CODE)
            .orElseGet(() -> {
                Course c = new Course();
                c.setCode(COURSE_CODE);
                c.setName("Data Structures");
                c.setDescription("Arrays, linked lists, trees, graphs");
                c.setCredits(4);
                c.setDepartment(dept);
                c.setSemesterOffered(2);
                return courseRepository.save(c);
            });

        for (String[] demo : DEMO_STUDENTS) {
            if (studentRepository.findByEnrollmentNo(demo[0]).isEmpty()) {
                studentRepository.save(createStudent(demo[0], demo[1], demo[2], dept));
            }
        }

        Section section = sectionRepository.findByCourseCodeAndSectionNameIgnoreCase(COURSE_CODE, SECTION_NAME)
            .orElseGet(() -> {
                Section s = new Section();
                s.setCourse(course);
                s.setSectionName(SECTION_NAME);
                s.setFaculty(faculty);
                s.setMaxCapacity(60);
                s.setCurrentEnrollment(DEMO_STUDENTS.size());
                s.setAcademicTermId(term.getId());
                return sectionRepository.save(s);
            });

        seedEnrollments(course, term);
        seedSessions(course, section, faculty, term);
        updateAttendancePercentages(course, term);
    }

    private void linkDevUsers() {
        facultyRepository.findByEmployeeId(FACULTY_EMP_ID).ifPresent(faculty ->
            userRepository.findByUsername("faculty1").ifPresent(user -> {
                if (user.getFacultyId() == null) {
                    user.setFacultyId(faculty.getId());
                    userRepository.save(user);
                }
            })
        );
        studentRepository.findByEnrollmentNo("STU-0001").ifPresent(demoStudent ->
            userRepository.findByUsername("student1").ifPresent(user -> {
                if (user.getStudentId() == null) {
                    user.setStudentId(demoStudent.getId());
                    userRepository.save(user);
                }
            })
        );
    }

    private Student createStudent(String enrollmentNo, String firstName, String lastName, Department dept) {
        Student s = new Student();
        s.setEnrollmentNo(enrollmentNo);
        s.setFirstName(firstName);
        s.setLastName(lastName);
        s.setEmail(enrollmentNo.toLowerCase() + "@example.test");
        s.setDepartment(dept);
        s.setSemester(3);
        s.setSection("A");
        s.setStatus(Student.StudentStatus.ACTIVE);
        return s;
    }

    private void seedEnrollments(Course course, AcademicTerm term) {
        var existing = enrollmentRepository.findByCourseIdAndAcademicTermId(course.getId(), term.getId());
        for (String[] demo : DEMO_STUDENTS) {
            String enrollmentNo = demo[0];
            boolean already = existing.stream()
                .anyMatch(e -> e.getStudent().getEnrollmentNo().equals(enrollmentNo));
            if (already) continue;

            studentRepository.findByEnrollmentNo(enrollmentNo).ifPresent(student -> {
                Enrollment e = new Enrollment();
                e.setStudent(student);
                e.setCourse(course);
                e.setAcademicTerm(term);
                e.setStatus(Enrollment.EnrollmentStatus.ENROLLED);
                enrollmentRepository.save(e);
            });
        }
    }

    private void seedSessions(Course course, Section section, Faculty faculty, AcademicTerm term) {
        List<LocalDate> dates = new java.util.ArrayList<>();
        for (LocalDate date = AUG_3_2026; !date.isAfter(DEMO_END_DATE); date = date.plusDays(1)) {
            if (date.getDayOfWeek() == DayOfWeek.MONDAY
                    || date.getDayOfWeek() == DayOfWeek.WEDNESDAY
                    || date.getDayOfWeek() == DayOfWeek.FRIDAY) {
                dates.add(date);
            }
        }
        List<Student> students = DEMO_STUDENTS.stream()
            .map(demo -> studentRepository.findByEnrollmentNo(demo[0]).orElse(null))
            .filter(java.util.Objects::nonNull)
            .toList();
        User marker = userRepository.findByUsername("faculty1").orElse(null);

        for (int sessionIndex = 0; sessionIndex < dates.size(); sessionIndex++) {
            LocalDate date = dates.get(sessionIndex);
            AttendanceSession session = sessionRepository.findBySectionIdAndSessionDate(section.getId(), date).stream()
                .filter(existing -> LocalTime.of(9, 0).equals(existing.getStartTime()))
                .findFirst()
                .orElseGet(() -> {
                    AttendanceSession created = new AttendanceSession();
                    created.setCourse(course);
                    created.setSection(section);
                    created.setFaculty(faculty);
                    created.setAcademicTerm(term);
                    created.setSessionDate(date);
                    created.setStartTime(LocalTime.of(9, 0));
                    created.setEndTime(LocalTime.of(9, 50));
                    created.setTopic("Data Structures Lecture");
                    return created;
                });
            session.setStatus(SessionStatus.COMPLETED);
            session = sessionRepository.save(session);

            for (int studentIndex = 0; studentIndex < students.size(); studentIndex++) {
                Student student = students.get(studentIndex);
                if (attendanceRecordRepository.existsBySessionIdAndStudentId(session.getId(), student.getId())) {
                    continue;
                }
                int targetPresentCount = (int) Math.round(ATTENDANCE_TARGETS[studentIndex] * dates.size() / 100.0);
                int distributedSlot = Math.floorMod(sessionIndex * 7 + studentIndex * 11, dates.size());
                AttendanceStatus status = distributedSlot < targetPresentCount
                    ? AttendanceStatus.PRESENT
                    : AttendanceStatus.ABSENT;
                attendanceRecordRepository.save(new AttendanceRecord(session, student, status, marker));
            }
        }
    }

    private void updateAttendancePercentages(Course course, AcademicTerm term) {
        var enrollments = enrollmentRepository.findByCourseIdAndAcademicTermId(course.getId(), term.getId());
        for (String[] demo : DEMO_STUDENTS) {
            Student student = studentRepository.findByEnrollmentNo(demo[0]).orElse(null);
            if (student == null) continue;
            long total = 0;
            long present = 0;
            for (Object[] row : attendanceRecordRepository.countByStudentAndTerm(student.getId(), term.getId())) {
                long count = ((Number) row[1]).longValue();
                total += count;
                if (row[0] == AttendanceStatus.PRESENT) present += count;
            }
            if (total == 0) continue;
            double percentage = Math.round((double) present / total * 1000.0) / 10.0;
            student.setAttendancePercentage(percentage);
            studentRepository.save(student);
            for (Enrollment enrollment : enrollments) {
                if (enrollment.getStudent().getId().equals(student.getId())) {
                    enrollment.setAttendancePercentage(percentage);
                    enrollmentRepository.save(enrollment);
                }
            }
        }
    }
}
