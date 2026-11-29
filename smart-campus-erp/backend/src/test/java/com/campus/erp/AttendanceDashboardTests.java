package com.campus.erp;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.auth.*;
import com.campus.erp.attendance.*;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.enrollment.Enrollment;
import com.campus.erp.enrollment.EnrollmentRepository;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyCourseAssignment;
import com.campus.erp.faculty.FacultyCourseAssignmentRepository;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.section.Section;
import com.campus.erp.section.SectionRepository;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import com.campus.erp.student.StudentIntelligenceService;
import com.campus.erp.timetable.Classroom;
import com.campus.erp.timetable.ClassroomRepository;
import com.campus.erp.timetable.RecurrenceType;
import com.campus.erp.timetable.RoomType;
import com.campus.erp.timetable.TimeSlot;
import com.campus.erp.timetable.TimeSlotRepository;
import com.campus.erp.timetable.TimetableEntry;
import com.campus.erp.timetable.TimetableEntryRepository;
import com.campus.erp.timetable.TimetableEntryStatus;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.DayOfWeek;
import java.util.Base64;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AttendanceDashboardTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private CourseRepository courseRepository;
    @Autowired private FacultyRepository facultyRepository;
    @Autowired private FacultyCourseAssignmentRepository assignmentRepository;
    @Autowired private StudentRepository studentRepository;
    @Autowired private EnrollmentRepository enrollmentRepository;
    @Autowired private StudentIntelligenceService studentIntelligenceService;
    @Autowired private TimeSlotRepository timeSlotRepository;
    @Autowired private ClassroomRepository classroomRepository;
    @Autowired private TimetableEntryRepository timetableEntryRepository;
    @Autowired private AcademicTermRepository termRepository;
    @Autowired private SectionRepository sectionRepository;
    @Autowired private AttendanceSessionRepository sessionRepository;
    @Autowired private AttendanceRecordRepository recordRepository;
    @Autowired private InstitutionalPolicyRepository policyRepository;
    @Autowired private JwtService jwtService;
    @Autowired private PasswordEncoder passwordEncoder;

    private Department dept;
    private Department eeDept;
    private Course cs101;
    private Course ee101;
    private AcademicTerm term1;
    private Faculty fac1;
    private Student stu1, stu2, stu3;
    private Section sec1, sec2;
    private AttendanceSession session1, session2, session3, session4, session5, session6;
    private User adminUser;
    private User studentUser;

    private String adminToken;
    private String studentToken;

    @BeforeEach
    void setUp() {
        dept = departmentRepository.save(new Department("CSE", "Computer Science & Engineering", "CS Dept"));
        eeDept = departmentRepository.save(new Department("EEE", "Electrical & Electronics Eng", "EE Dept"));

        term1 = createTerm("Fall 2025", "2025-26", 1, LocalDate.of(2025, 8, 1), LocalDate.of(2025, 12, 15));

        cs101 = courseRepository.save(createCourse("CS101", "Intro to Programming", dept, 4, 1));
        ee101 = courseRepository.save(createCourse("EE101", "Circuit Theory", eeDept, 4, 1));

        fac1 = facultyRepository.save(createFaculty("EMP-901", "Rajesh", "Kumar", dept));

        stu1 = studentRepository.save(createStudent("ENR-9001", "Aarav", "Sharma", dept, 3, "A"));
        stu2 = studentRepository.save(createStudent("ENR-9002", "Diya", "Patel", dept, 3, "A"));
        stu3 = studentRepository.save(createStudent("ENR-9003", "Rohan", "Verma", eeDept, 3, "A"));

        sec1 = sectionRepository.save(createSection(cs101, "A", fac1, term1));
        sec2 = sectionRepository.save(createSection(ee101, "A", fac1, term1));

        // Create admin and student users similar to AttendanceTests pattern
        adminUser = userRepository.save(new User("dashadmin", "dashadmin@test.com",
                passwordEncoder.encode("adminpass"), UserRole.ADMIN));
        studentUser = userRepository.save(new User("dashstudent", "dashstudent@test.com",
                passwordEncoder.encode("studentpass"), UserRole.STUDENT));
        studentUser.setStudentId(stu1.getId());
        studentUser = userRepository.save(studentUser);

        // Also create seed-like users for spec compliance: student1/student123 and faculty1
        User seedStudent = userRepository.save(new User("student1", "student1@campus.edu",
                passwordEncoder.encode("student123"), UserRole.STUDENT));
        seedStudent.setStudentId(stu2.getId());
        userRepository.save(seedStudent);

        User seedFaculty = userRepository.save(new User("faculty1", "faculty1@campus.edu",
                passwordEncoder.encode("faculty123"), UserRole.FACULTY));
        userRepository.save(seedFaculty);

        User seedAdmin = userRepository.findByUsername("admin").orElse(null);
        if (seedAdmin == null) {
            userRepository.save(new User("admin", "admin@campus.edu",
                    passwordEncoder.encode("admin123"), UserRole.ADMIN));
        }

        // Generate JWT tokens via JwtService (reuse pattern from SecurityTests)
        adminToken = jwtService.generateAccessToken(adminUser);
        studentToken = jwtService.generateAccessToken(studentUser);

        // Create sessions - 6 sessions to test recentSessions limit of 5
        session1 = createAndSaveSession(cs101, sec1, fac1, term1,
                LocalDate.of(2025, 8, 18), LocalTime.of(9, 0), LocalTime.of(10, 0),
                "Introduction", SessionStatus.COMPLETED);
        session2 = createAndSaveSession(cs101, sec1, fac1, term1,
                LocalDate.of(2025, 8, 19), LocalTime.of(9, 0), LocalTime.of(10, 0),
                "Basics", SessionStatus.COMPLETED);
        session3 = createAndSaveSession(cs101, sec1, fac1, term1,
                LocalDate.of(2025, 8, 20), LocalTime.of(9, 0), LocalTime.of(10, 0),
                "Topic 3", SessionStatus.COMPLETED);
        session4 = createAndSaveSession(cs101, sec1, fac1, term1,
                LocalDate.of(2025, 8, 21), LocalTime.of(9, 0), LocalTime.of(10, 0),
                "Topic 4", SessionStatus.COMPLETED);
        session5 = createAndSaveSession(ee101, sec2, fac1, term1,
                LocalDate.of(2025, 8, 22), LocalTime.of(9, 0), LocalTime.of(10, 0),
                "EE Intro", SessionStatus.COMPLETED);
        session6 = createAndSaveSession(ee101, sec2, fac1, term1,
                LocalDate.of(2025, 8, 23), LocalTime.of(9, 0), LocalTime.of(10, 0),
                "EE Topic 2", SessionStatus.COMPLETED);

        // Create attendance records to populate dashboard stats
        recordRepository.save(new AttendanceRecord(session1, stu1, AttendanceStatus.PRESENT, adminUser));
        recordRepository.save(new AttendanceRecord(session1, stu2, AttendanceStatus.ABSENT, adminUser));
        recordRepository.save(new AttendanceRecord(session1, stu3, AttendanceStatus.PRESENT, adminUser));

        recordRepository.save(new AttendanceRecord(session2, stu1, AttendanceStatus.PRESENT, adminUser));
        recordRepository.save(new AttendanceRecord(session2, stu2, AttendanceStatus.PRESENT, adminUser));

        recordRepository.save(new AttendanceRecord(session3, stu1, AttendanceStatus.ABSENT, adminUser));
        recordRepository.save(new AttendanceRecord(session3, stu2, AttendanceStatus.ABSENT, adminUser));

        recordRepository.save(new AttendanceRecord(session4, stu1, AttendanceStatus.EXCUSED, adminUser));
        recordRepository.save(new AttendanceRecord(session5, stu3, AttendanceStatus.PRESENT, adminUser));
        recordRepository.save(new AttendanceRecord(session6, stu3, AttendanceStatus.ABSENT, adminUser));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void dashboardStats_unauthenticated_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/attendance/dashboard/stats"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void dashboardStats_authenticated_returnsOk() throws Exception {
        mockMvc.perform(get("/api/v1/attendance/dashboard/stats")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.averageAttendance").exists())
                .andExpect(jsonPath("$.totalSessions").exists())
                .andExpect(jsonPath("$.totalRecords").exists())
                .andExpect(jsonPath("$.presentCount").exists())
                .andExpect(jsonPath("$.absentCount").exists())
                .andExpect(jsonPath("$.excusedCount").exists())
                .andExpect(jsonPath("$.atRiskCount").exists())
                .andExpect(jsonPath("$.threshold").exists())
                .andExpect(jsonPath("$.departmentBreakdown").isArray())
                .andExpect(jsonPath("$.recentSessions").isArray());
    }

    @Test
    void institutionWideStatsAndTrend_areDeniedToStudents() throws Exception {
        mockMvc.perform(get("/api/v1/attendance/dashboard/stats")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/attendance/dashboard/trend")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void hodAttendanceQueries_areDepartmentScoped() throws Exception {
        User hod = new User("dashhod", "dashhod@test.com",
                passwordEncoder.encode("hodpass"), UserRole.HOD);
        hod.setFacultyId(fac1.getId());
        String hodToken = jwtService.generateAccessToken(userRepository.save(hod));

        mockMvc.perform(get("/api/v1/attendance/student/" + stu1.getId())
                        .header("Authorization", "Bearer " + hodToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/attendance/student/" + stu3.getId())
                        .header("Authorization", "Bearer " + hodToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/attendance/course/" + ee101.getId() + "/summary")
                        .param("termId", term1.getId().toString())
                        .header("Authorization", "Bearer " + hodToken))
                .andExpect(status().isForbidden());

        MvcResult result = mockMvc.perform(get("/api/v1/attendance/sessions")
                        .header("Authorization", "Bearer " + hodToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode sessions = objectMapper.readTree(result.getResponse().getContentAsString()).path("content");
        assertTrue(sessions.isArray());
        for (JsonNode session : sessions) {
            assertEquals(cs101.getId().toString(), session.path("courseId").asText());
        }
    }

    @Test
    void facultyStudentAttendance_isRestrictedToAssignedCourses() throws Exception {
        assignmentRepository.save(new FacultyCourseAssignment(fac1, cs101, sec1, term1, "2025-26"));
        Enrollment assignedCourseEnrollment = new Enrollment();
        assignedCourseEnrollment.setStudent(stu1);
        assignedCourseEnrollment.setCourse(cs101);
        assignedCourseEnrollment.setAcademicTerm(term1);
        enrollmentRepository.save(assignedCourseEnrollment);
        Enrollment crossCourseEnrollment = new Enrollment();
        crossCourseEnrollment.setStudent(stu1);
        crossCourseEnrollment.setCourse(ee101);
        crossCourseEnrollment.setAcademicTerm(term1);
        enrollmentRepository.save(crossCourseEnrollment);
        recordRepository.save(new AttendanceRecord(session5, stu1, AttendanceStatus.PRESENT, adminUser));

        User facultyAccount = new User("dashfaculty", "dashfaculty@test.com",
                passwordEncoder.encode("facultyPass"), UserRole.FACULTY);
        facultyAccount.setFacultyId(fac1.getId());
        String facultyToken = jwtService.generateAccessToken(userRepository.save(facultyAccount));

        MvcResult result = mockMvc.perform(get("/api/v1/attendance/student/" + stu1.getId())
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode records = objectMapper.readTree(result.getResponse().getContentAsString()).path("content");
        assertEquals(4, records.size());
        for (JsonNode record : records) {
            assertNotEquals(session5.getId().toString(), record.path("sessionId").asText());
        }
    }

    @Test
    void studentIntelligenceReportsUnavailableInsteadOfInventingAttendanceSessions() throws Exception {
        Student noAttendanceStudent = createStudent("ENR-NO-ATT", "No", "Attendance", dept, 1, "B");
        noAttendanceStudent.setAttendancePercentage(null);
        noAttendanceStudent = studentRepository.save(noAttendanceStudent);

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(noAttendanceStudent);
        enrollment.setCourse(cs101);
        enrollment.setAcademicTerm(term1);
        enrollmentRepository.save(enrollment);

        var margin = studentIntelligenceService.getCourseAttendanceMargins(noAttendanceStudent.getId()).getFirst();
        assertNull(margin.conductedClasses());
        assertNull(margin.attendedClasses());
        assertNull(margin.attendancePercentage());
        assertNull(margin.absencesAllowedBeforeIneligible());
        assertEquals("UNAVAILABLE", margin.status());

        var recovery = studentIntelligenceService.calculateAttendanceRecovery(noAttendanceStudent.getId(), null);
        assertNull(recovery.classesConducted());
        assertNull(recovery.classesAttended());
        assertNull(recovery.consecutiveClassesNeeded());
        assertNull(recovery.isAchievable());

        var benchmark = studentIntelligenceService.getAttendanceBenchmark(noAttendanceStudent.getId());
        assertNull(benchmark.studentAttendancePercentage());
        assertNull(benchmark.sectionAveragePercentage());
        assertEquals("UNAVAILABLE", benchmark.status());

        User noAttendanceUser = userRepository.save(new User("dashnoatt", "dashnoatt@test.com",
                passwordEncoder.encode("studentpass"), UserRole.STUDENT));
        noAttendanceUser.setStudentId(noAttendanceStudent.getId());
        noAttendanceUser = userRepository.save(noAttendanceUser);
        String noAttendanceToken = jwtService.generateAccessToken(noAttendanceUser);
        mockMvc.perform(get("/api/v1/student/dashboard")
                        .header("Authorization", "Bearer " + noAttendanceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.student.fullName").value("No Attendance"))
                .andExpect(jsonPath("$.overallAttendancePercentage").value(nullValue()))
                .andExpect(jsonPath("$.courseAttendanceMargins[0].status").value("UNAVAILABLE"))
                .andExpect(jsonPath("$.absencesAllowedMargin").value(nullValue()))
                .andExpect(jsonPath("$.creditProgress.completedCredits").exists());
    }

    @Test
    void studentCoursesAndTimetableComeFromOwnActiveEnrollments() throws Exception {
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(stu1);
        enrollment.setCourse(cs101);
        enrollment.setAcademicTerm(term1);
        enrollmentRepository.save(enrollment);

        TimeSlot slot = timeSlotRepository.save(new TimeSlot(
                DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(10, 0), "Period 1", 1, true));
        Classroom room = classroomRepository.save(new Classroom("301-TEST", "Main Block", 3, 60,
                RoomType.LECTURE_HALL, null, true));
        timetableEntryRepository.save(TimetableEntry.builder()
                .academicTerm(term1)
                .section(sec1)
                .course(cs101)
                .faculty(fac1)
                .classroom(room)
                .timeSlot(slot)
                .recurrenceType(RecurrenceType.WEEKLY)
                .status(TimetableEntryStatus.ACTIVE)
                .build());

        mockMvc.perform(get("/api/v1/student/courses")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].code").value("CS101"));

        mockMvc.perform(get("/api/v1/student/timetable")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].courseCode").value("CS101"))
                .andExpect(jsonPath("$[0].dayOfWeek").value("MONDAY"))
                .andExpect(jsonPath("$[0].roomNumber").value("301-TEST"));

        mockMvc.perform(get("/api/v1/student/courses")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    void dashboardStats_containsDepartmentBreakdown() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/attendance/dashboard/stats")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.departmentBreakdown").isArray())
                .andReturn();

        String json = result.getResponse().getContentAsString();
        JsonNode root = objectMapper.readTree(json);
        JsonNode breakdown = root.get("departmentBreakdown");
        assertTrue(breakdown.isArray(), "departmentBreakdown should be an array");
        assertTrue(breakdown.size() >= 1, "departmentBreakdown should have at least one entry");

        for (JsonNode deptNode : breakdown) {
            assertTrue(deptNode.has("departmentCode"), "each item should have departmentCode");
            assertTrue(deptNode.has("departmentName"), "each item should have departmentName");
            assertTrue(deptNode.has("averageAttendance"), "each item should have averageAttendance");
            assertTrue(deptNode.has("totalRecords"), "each item should have totalRecords");
            assertTrue(deptNode.has("presentCount"), "each item should have presentCount");
            assertFalse(deptNode.get("departmentCode").asText().isBlank(), "departmentCode should not be blank");
        }

        // Also verify via jsonPath for first element specifically
        mockMvc.perform(get("/api/v1/attendance/dashboard/stats")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(jsonPath("$.departmentBreakdown[0].departmentCode").exists())
                .andExpect(jsonPath("$.departmentBreakdown[0].departmentName").exists())
                .andExpect(jsonPath("$.departmentBreakdown[0].averageAttendance").exists())
                .andExpect(jsonPath("$.departmentBreakdown[0].totalRecords").exists())
                .andExpect(jsonPath("$.departmentBreakdown[0].presentCount").exists());
    }

    @Test
    void dashboardStats_recentSessionsAreLimited() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/attendance/dashboard/stats")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recentSessions").isArray())
                .andReturn();

        String json = result.getResponse().getContentAsString();
        JsonNode root = objectMapper.readTree(json);
        JsonNode recent = root.get("recentSessions");
        assertTrue(recent.isArray(), "recentSessions should be an array");
        assertTrue(recent.size() <= 5, "recentSessions size should be <= 5 but was " + recent.size());
    }

    @Test
    void dashboardStats_thresholdIsReasonable() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/attendance/dashboard/stats")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.threshold").isNumber())
                .andReturn();

        String json = result.getResponse().getContentAsString();
        JsonNode root = objectMapper.readTree(json);
        double threshold = root.get("threshold").asDouble();
        assertTrue(threshold >= 0 && threshold <= 100,
                "threshold should be between 0 and 100 but was " + threshold);
        // Default is 75 if no policy set
        assertEquals(75.0, threshold, 0.01, "default threshold should be 75");
    }

    @Test
    void dashboardStats_asStudent_returnsOk() throws Exception {
        // Try student1 from V4 seed first, fallback to dashstudent
        String tokenToUse = studentToken;
        try {
            // Attempt to login as student1 via API to get real JWT (as spec suggests)
            String loginBody = objectMapper.writeValueAsString(java.util.Map.of("username", "student1", "password", "student123"));
            MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginBody))
                    .andReturn();
            if (loginResult.getResponse().getStatus() == 200) {
                String loginJson = loginResult.getResponse().getContentAsString();
                JsonNode node = objectMapper.readTree(loginJson);
                if (node.has("accessToken")) {
                    tokenToUse = node.get("accessToken").asText();
                }
            }
        } catch (Exception e) {
            // fallback to pre-generated studentToken
        }

        // If student1 login failed, try faculty1
        if (tokenToUse == null || tokenToUse.isBlank()) {
            try {
                String loginBody = objectMapper.writeValueAsString(java.util.Map.of("username", "faculty1", "password", "faculty123"));
                MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginBody))
                        .andReturn();
                if (loginResult.getResponse().getStatus() == 200) {
                    String loginJson = loginResult.getResponse().getContentAsString();
                    JsonNode node = objectMapper.readTree(loginJson);
                    if (node.has("accessToken")) {
                        tokenToUse = node.get("accessToken").asText();
                    }
                }
            } catch (Exception e) {
                tokenToUse = studentToken;
            }
        }

        if (tokenToUse == null) tokenToUse = studentToken;

        mockMvc.perform(get("/api/v1/attendance/dashboard/stats")
                        .header("Authorization", "Bearer " + tokenToUse))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.averageAttendance").exists())
                .andExpect(jsonPath("$.threshold").exists());
    }

    // ==================== HELPER METHODS (reuse pattern from AttendanceTests) ====================

    private AttendanceSession createAndSaveSession(Course course, Section section, Faculty faculty,
                                                     AcademicTerm term, LocalDate date,
                                                     LocalTime start, LocalTime end,
                                                     String topic, SessionStatus status) {
        AttendanceSession s = new AttendanceSession();
        s.setCourse(course);
        s.setSection(section);
        s.setFaculty(faculty);
        s.setAcademicTerm(term);
        s.setSessionDate(date);
        s.setStartTime(start);
        s.setEndTime(end);
        s.setTopic(topic);
        s.setStatus(status);
        s.setCreatedBy(adminUser);
        return sessionRepository.save(s);
    }

    private AcademicTerm createTerm(String name, String year, int sem, LocalDate start, LocalDate end) {
        AcademicTerm t = new AcademicTerm();
        t.setTermName(name);
        t.setAcademicYear(year);
        t.setSemesterNumber(sem);
        t.setStartDate(start);
        t.setEndDate(end);
        t.setActive(true);
        return termRepository.save(t);
    }

    private Course createCourse(String code, String name, Department dept, int credits, int sem) {
        Course c = new Course();
        c.setCode(code);
        c.setName(name);
        c.setDepartment(dept);
        c.setCredits(credits);
        c.setSemesterOffered(sem);
        return c;
    }

    private Faculty createFaculty(String empId, String first, String last, Department dept) {
        Faculty f = new Faculty();
        f.setEmployeeId(empId);
        f.setFirstName(first);
        f.setLastName(last);
        f.setEmail(empId.toLowerCase() + "@campus.edu");
        f.setPhone("9876543210");
        f.setDepartment(dept);
        f.setDesignation("Professor");
        f.setTeachingHours(18);
        f.setCoursesCount(3);
        f.setWorkload(95);
        f.setStatus(Faculty.FacultyStatus.AVAILABLE);
        return f;
    }

    private Student createStudent(String enrollNo, String first, String last, Department dept, int sem, String sec) {
        Student s = new Student();
        s.setEnrollmentNo(enrollNo);
        s.setFirstName(first);
        s.setLastName(last);
        s.setEmail(enrollNo.toLowerCase() + "@campus.edu");
        s.setPhone("9876543210");
        s.setDepartment(dept);
        s.setSemester(sem);
        s.setSection(sec);
        s.setStatus(Student.StudentStatus.ACTIVE);
        s.setCumulativeGpa(7.5);
        s.setCurrentSemesterGpa(7.8);
        s.setAttendancePercentage(82.0);
        return s;
    }

    private Section createSection(Course course, String name, Faculty faculty, AcademicTerm term) {
        Section s = new Section();
        s.setCourse(course);
        s.setSectionName(name);
        s.setFaculty(faculty);
        s.setMaxCapacity(60);
        s.setCurrentEnrollment(0);
        s.setAcademicTermId(term.getId());
        return s;
    }

    private String basicAuth(String username, String password) {
        return "Basic " + Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
    }
}

