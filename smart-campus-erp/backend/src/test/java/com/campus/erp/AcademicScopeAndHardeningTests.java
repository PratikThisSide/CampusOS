package com.campus.erp;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.auth.*;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.enrollment.Enrollment;
import com.campus.erp.enrollment.EnrollmentRepository;
import com.campus.erp.exam.PdfTranscriptService;
import com.campus.erp.exam.StudentTranscriptDTO;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyCourseAssignment;
import com.campus.erp.faculty.FacultyCourseAssignmentRepository;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.section.Section;
import com.campus.erp.section.SectionRepository;
import com.campus.erp.student.*;
import com.campus.erp.academic.assessment.AssessmentMarksService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class AcademicScopeAndHardeningTests {

    @Autowired
    private AcademicScopeService scopeService;

    @Autowired
    private AssessmentMarksService assessmentMarksService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private StudentRepository studentRepo;

    @Autowired
    private DepartmentRepository deptRepo;

    @Autowired
    private CourseRepository courseRepo;

    @Autowired
    private SectionRepository sectionRepo;

    @Autowired
    private FacultyRepository facultyRepo;

    @Autowired
    private FacultyCourseAssignmentRepository assignmentRepo;

    @Autowired
    private AcademicTermRepository termRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private EnrollmentRepository enrollmentRepo;

    @Autowired
    private PdfTranscriptService pdfTranscriptService;

    private Department dept;
    private Course course;
    private Section section;
    private AcademicTerm term;
    private Faculty faculty;
    private Student student1;
    private Student student2;
    private User adminUser;
    private User facultyUser;
    private User student1User;
    private User student2User;

    @BeforeEach
    void setup() {
        dept = new Department();
        dept.setName("Computer Science & Engineering");
        dept.setCode("CSE");
        dept = deptRepo.save(dept);

        term = new AcademicTerm();
        term.setTermName("Fall 2026");
        term.setAcademicYear("2026-2027");
        term.setStartDate(LocalDate.now().minusMonths(1));
        term.setEndDate(LocalDate.now().plusMonths(3));
        term.setActive(true); term.setSemesterNumber(5);
        term = termRepo.save(term);

        course = new Course();
        course.setCode("CS301");
        course.setName("Operating Systems");
        course.setCredits(4);
        course.setDepartment(dept);
        course = courseRepo.save(course);

        faculty = new Faculty();
        faculty.setEmployeeId("FAC-" + UUID.randomUUID().toString().substring(0, 5));
        faculty.setFirstName("Vikram");
        faculty.setLastName("Seth");
        faculty.setEmail("vikram.seth" + UUID.randomUUID().toString().substring(0, 4) + "@test.edu");
        faculty.setDepartment(dept);
        faculty = facultyRepo.save(faculty);

        section = new Section();
        section.setSectionName("CSE-A");
        section.setCourse(course);
        section.setAcademicTermId(term.getId());
        section.setFaculty(faculty);
        section = sectionRepo.save(section);

        student1 = new Student();
        student1.setEnrollmentNo("STU-SCOPE-1" + UUID.randomUUID().toString().substring(0, 4));
        student1.setFirstName("Aarav");
        student1.setLastName("Sharma");
        student1.setEmail("aarav" + UUID.randomUUID().toString().substring(0, 4) + "@test.edu");
        student1.setDepartment(dept);
        student1.setSemester(5);
        student1.setSection("CSE-A");
        student1.setCumulativeGpa(8.5);
        student1.setAttendancePercentage(90.0);
        student1 = studentRepo.save(student1);

        student2 = new Student();
        student2.setEnrollmentNo("STU-SCOPE-2" + UUID.randomUUID().toString().substring(0, 4));
        student2.setFirstName("Priya");
        student2.setLastName("Patel");
        student2.setEmail("priya" + UUID.randomUUID().toString().substring(0, 4) + "@test.edu");
        student2.setDepartment(dept);
        student2.setSemester(5);
        student2.setSection("CSE-B"); // Different section
        student2.setCumulativeGpa(7.8);
        student2.setAttendancePercentage(82.0);
        student2 = studentRepo.save(student2);

        FacultyCourseAssignment fca = new FacultyCourseAssignment(faculty, course, section, term, "2026-2027");
        assignmentRepo.save(fca);

        adminUser = new User("admin_test_" + UUID.randomUUID(), "adm@test.edu", "pass", UserRole.ADMIN);
        adminUser = userRepo.save(adminUser);

        facultyUser = new User("fac_test_" + UUID.randomUUID(), "fac@test.edu", "pass", UserRole.FACULTY);
        facultyUser.setFacultyId(faculty.getId());
        facultyUser = userRepo.save(facultyUser);

        student1User = new User("stu1_test_" + UUID.randomUUID(), "s1@test.edu", "pass", UserRole.STUDENT);
        student1User.setStudentId(student1.getId());
        student1User = userRepo.save(student1User);

        student2User = new User("stu2_test_" + UUID.randomUUID(), "s2@test.edu", "pass", UserRole.STUDENT);
        student2User.setStudentId(student2.getId());
        student2User = userRepo.save(student2User);
    }

    private void authenticate(User user) {
        SecurityUser su = new SecurityUser(user);
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(su, null, su.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    @DisplayName("Admin has universal object-level access")
    void testAdminAccess() {
        authenticate(adminUser);
        assertDoesNotThrow(() -> scopeService.checkStudentAccess(student1.getId()));
        assertDoesNotThrow(() -> scopeService.checkStudentAccess(student2.getId()));
        assertNull(scopeService.getAccessibleStudentIds(), "Admin accessible student IDs should be null/unrestricted");
    }

    @Test
    @DisplayName("Student can only access own profile and is denied access to other students")
    void testStudentScopeIsolation() {
        authenticate(student1User);
        assertDoesNotThrow(() -> scopeService.checkStudentAccess(student1.getId()));

        assertThrows(AccessDeniedException.class, () -> {
            scopeService.checkStudentAccess(student2.getId());
        }, "Student 1 must NOT be able to access Student 2");
    }

    @Test
    @DisplayName("Faculty can access only assigned course scope")
    void testFacultyCourseScopeIsolation() {
        authenticate(facultyUser);
        assertDoesNotThrow(() -> scopeService.checkCourseAccess(course.getId()));
        assertThrows(AccessDeniedException.class, () -> scopeService.checkCourseAccess(UUID.randomUUID()));
    }

    @Test
    @DisplayName("Faculty assessment-mark reads require both student and course scope")
    void testFacultyAssessmentMarkReadsRequireCourseAssignment() {
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student1);
        enrollment.setCourse(course);
        enrollment.setAcademicTerm(term);
        enrollmentRepo.save(enrollment);

        Department otherDepartment = new Department();
        otherDepartment.setCode("OTHER" + UUID.randomUUID().toString().substring(0, 5));
        otherDepartment.setName("Other department");
        otherDepartment = deptRepo.save(otherDepartment);
        Course otherCourse = new Course();
        otherCourse.setCode("OTHER" + UUID.randomUUID().toString().substring(0, 5));
        otherCourse.setName("Other department course");
        otherCourse.setCredits(3);
        otherCourse.setDepartment(otherDepartment);
        otherCourse = courseRepo.save(otherCourse);

        authenticate(facultyUser);
        assertDoesNotThrow(() -> assessmentMarksService.getStudentCourseMarks(
                student1.getId(), course.getId(), term.getId()));
        UUID unauthorizedCourseId = otherCourse.getId();
        assertThrows(AccessDeniedException.class, () -> assessmentMarksService.getStudentCourseMarks(
                student1.getId(), unauthorizedCourseId, term.getId()));
    }

    @Test
    @DisplayName("HOD course access is limited to the linked department")
    void testHodCourseScopeIsolation() {
        User hodUser = new User("hod_test_" + UUID.randomUUID(), "hod@test.edu", "pass", UserRole.HOD);
        hodUser.setFacultyId(faculty.getId());
        hodUser = userRepo.save(hodUser);

        Department otherDepartment = new Department();
        otherDepartment.setCode("OTHER" + UUID.randomUUID().toString().substring(0, 5));
        otherDepartment.setName("Other department");
        otherDepartment = deptRepo.save(otherDepartment);
        Course otherCourse = new Course();
        otherCourse.setCode("OTHER" + UUID.randomUUID().toString().substring(0, 5));
        otherCourse.setName("Other department course");
        otherCourse.setCredits(3);
        otherCourse.setDepartment(otherDepartment);
        otherCourse = courseRepo.save(otherCourse);

        authenticate(hodUser);
        assertDoesNotThrow(() -> scopeService.checkCourseAccess(course.getId()));
        UUID otherCourseId = otherCourse.getId();
        assertThrows(AccessDeniedException.class, () -> scopeService.checkCourseAccess(otherCourseId));
    }

    @Test
    @DisplayName("HOD student summary aggregates only the linked department")
    void testHodStudentSummaryIsDepartmentScoped() {
        Department otherDepartment = new Department();
        otherDepartment.setCode("OTHER" + UUID.randomUUID().toString().substring(0, 5));
        otherDepartment.setName("Other department");
        otherDepartment = deptRepo.save(otherDepartment);

        Student outsideStudent = new Student();
        outsideStudent.setEnrollmentNo("STU-OUT-" + UUID.randomUUID().toString().substring(0, 6));
        outsideStudent.setFirstName("Outside");
        outsideStudent.setLastName("Department");
        outsideStudent.setEmail("outside" + UUID.randomUUID().toString().substring(0, 6) + "@test.edu");
        outsideStudent.setDepartment(otherDepartment);
        outsideStudent.setSemester(1);
        outsideStudent.setSection("A");
        outsideStudent.setAttendancePercentage(40.0);
        studentRepo.save(outsideStudent);

        User hodUser = new User("hod_summary_" + UUID.randomUUID(), "hod-summary@test.edu", "pass", UserRole.HOD);
        hodUser.setFacultyId(faculty.getId());
        authenticate(userRepo.save(hodUser));

        StudentSummaryDTO summary = studentService.getSummary();
        assertEquals(2, summary.totalStudents());
        assertEquals(86.0, summary.averageAttendance(), 0.01);
        assertEquals(0, summary.atRiskCount());
    }

    @Test
    @DisplayName("Student self-update endpoint only modifies whitelisted fields")
    void testStudentSelfUpdateWhitelist() {
        authenticate(student1User);
        StudentSelfUpdateRequest req = new StudentSelfUpdateRequest(
                "9876543210",
                "123 Campus Avenue",
                "Father: 9876543211",
                LocalDate.of(2003, 5, 15),
                "MALE",
                "https://photos.campus.edu/aarav.jpg"
        );

        StudentDTO updated = studentService.updateMyProfile(req);
        assertEquals("9876543210", updated.phone());
        // Verify academic/administrative fields remain uncorrupted
        assertEquals(student1.getEnrollmentNo(), updated.enrollmentNo());
        assertEquals(5, updated.semester());
        assertEquals("CSE-A", updated.section());
        assertEquals(8.5, updated.cumulativeGpa());
    }

    @Test
    @DisplayName("PDF Transcript generation creates valid non-empty byte array")
    void testPdfTranscriptGeneration() {
        StudentTranscriptDTO dto = new StudentTranscriptDTO();
        dto.setStudentId(student1.getId());
        dto.setEnrollmentNo(student1.getEnrollmentNo());
        dto.setStudentName("Aarav Sharma");
        dto.setDepartmentName("Computer Science & Engineering");
        dto.setCurrentSemester(5);
        dto.setCumulativeGpa(8.5);
        dto.setOverallStanding(com.campus.erp.exam.AcademicStanding.GOOD);

        byte[] pdfBytes = pdfTranscriptService.generateTranscriptPdf(dto);
        assertNotNull(pdfBytes);
        assertTrue(pdfBytes.length > 500, "PDF bytes must not be empty");

        // Verify PDF Magic Bytes (%PDF-)
        String header = new String(pdfBytes, 0, 5);
        assertEquals("%PDF-", header);
    }

    @Test
    @DisplayName("Student hierarchy grouping organizes Department -> Semester -> Section")
    void testStudentHierarchy() {
        authenticate(adminUser);
        List<DepartmentHierarchyDTO> hierarchy = studentService.getHierarchy();
        assertNotNull(hierarchy);
        assertFalse(hierarchy.isEmpty(), "Hierarchy must contain departments");

        DepartmentHierarchyDTO cse = hierarchy.stream()
                .filter(d -> "CSE".equals(d.getDepartmentCode()))
                .findFirst()
                .orElse(null);
        assertNotNull(cse, "CSE department must exist in hierarchy");
        assertTrue(cse.getTotalStudents() >= 2);
    }
}

