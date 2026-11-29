package com.campus.erp;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.auth.JwtService;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.section.Section;
import com.campus.erp.section.SectionRepository;
import com.campus.erp.timetable.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class TimetableControllerTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtService jwtService;
    @Autowired private AcademicTermRepository termRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private CourseRepository courseRepository;
    @Autowired private SectionRepository sectionRepository;
    @Autowired private FacultyRepository facultyRepository;
    @Autowired private ClassroomRepository classroomRepository;
    @Autowired private TimeSlotRepository timeSlotRepository;
    @Autowired private TimetableEntryRepository entryRepository;

    private String adminToken;
    private String studentToken;
    private Section section;
    private Course course;
    private Faculty faculty;
    private Classroom classroom;
    private TimeSlot timeSlot;
    private AcademicTerm term;

    @BeforeEach
    void setUp() {
        User admin = userRepository.findByUsername("timetable_admin").orElseGet(() ->
                userRepository.save(new User("timetable_admin", "ttadmin@campus.edu", passwordEncoder.encode("pass"), UserRole.ADMIN)));
        adminToken = "Bearer " + jwtService.generateAccessToken(admin);

        User student = userRepository.findByUsername("timetable_student").orElseGet(() ->
                userRepository.save(new User("timetable_student", "ttstudent@campus.edu", passwordEncoder.encode("pass"), UserRole.STUDENT)));
        studentToken = "Bearer " + jwtService.generateAccessToken(student);

        Department dept = new Department();
        dept.setCode("CTRL-CSE");
        dept.setName("CSE Ctrl");
        dept.setDescription("Desc");
        dept = departmentRepository.save(dept);

        AcademicTerm t = new AcademicTerm();
        t.setTermName("Fall Term");
        t.setAcademicYear("2026-2027");
        t.setSemesterNumber(1);
        t.setStartDate(LocalDate.of(2026, 8, 1));
        t.setEndDate(LocalDate.of(2026, 12, 20));
        t.setActive(true);
        term = termRepository.save(t);

        Course c = new Course();
        c.setCode("CTRL-101");
        c.setName("Networks");
        c.setDescription("Net");
        c.setCredits(4);
        c.setDepartment(dept);
        c.setSemesterOffered(3);
        course = courseRepository.save(c);

        Faculty f = new Faculty();
        f.setEmployeeId("EMP-CTRL");
        f.setFirstName("Tim");
        f.setLastName("Berners");
        f.setEmail("tim@campus.edu");
        f.setPhone("9998887776");
        f.setDepartment(dept);
        f.setDesignation("Professor");
        faculty = facultyRepository.save(f);

        Section s = new Section();
        s.setCourse(course);
        s.setSectionName("CTRL-5A");
        s.setFaculty(faculty);
        s.setMaxCapacity(50);
        s.setCurrentEnrollment(40);
        s.setAcademicTermId(term.getId());
        section = sectionRepository.save(s);

        classroom = classroomRepository.save(Classroom.builder()
                .roomNumber("C-201")
                .building("Block C")
                .floor(2)
                .capacity(70)
                .roomType(RoomType.LECTURE_HALL)
                .isActive(true)
                .build());

        timeSlot = timeSlotRepository.save(TimeSlot.builder()
                .dayOfWeek(DayOfWeek.WEDNESDAY)
                .startTime(LocalTime.of(11, 0))
                .endTime(LocalTime.of(12, 0))
                .slotLabel("11:00 - 12:00")
                .slotOrder(3)
                .isActive(true)
                .build());
    }

    @Test
    @DisplayName("GET /api/v1/timetable/classrooms returns classrooms list")
    void testGetClassrooms() throws Exception {
        mockMvc.perform(get("/api/v1/timetable/classrooms")
                        .header("Authorization", studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("GET /api/v1/timetable/time-slots returns slots list")
    void testGetTimeSlots() throws Exception {
        mockMvc.perform(get("/api/v1/timetable/time-slots")
                        .header("Authorization", studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("GET /api/v1/timetable/grid returns section schedule")
    void testGetSectionGrid() throws Exception {
        mockMvc.perform(get("/api/v1/timetable/grid")
                        .param("sectionId", section.getId().toString())
                        .header("Authorization", studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gridType").value("SECTION"))
                .andExpect(jsonPath("$.targetTitle").value("Section CTRL-5A"));
    }

    @Test
    @DisplayName("POST /api/v1/timetable/entries creates entry (Admin)")
    void testCreateEntryAdmin() throws Exception {
        CreateTimetableEntryRequest req = CreateTimetableEntryRequest.builder()
                .academicTermId(term.getId())
                .sectionId(section.getId())
                .courseId(course.getId())
                .facultyId(faculty.getId())
                .classroomId(classroom.getId())
                .timeSlotId(timeSlot.getId())
                .notes("API test slot")
                .build();

        mockMvc.perform(post("/api/v1/timetable/entries")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.courseCode").value("CTRL-101"))
                .andExpect(jsonPath("$.roomNumber").value("C-201"));
    }

    @Test
    @DisplayName("POST /api/v1/timetable/entries is forbidden for Students")
    void testCreateEntryStudentForbidden() throws Exception {
        CreateTimetableEntryRequest req = CreateTimetableEntryRequest.builder()
                .academicTermId(term.getId())
                .sectionId(section.getId())
                .courseId(course.getId())
                .facultyId(faculty.getId())
                .classroomId(classroom.getId())
                .timeSlotId(timeSlot.getId())
                .build();

        mockMvc.perform(post("/api/v1/timetable/entries")
                        .header("Authorization", studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /api/v1/timetable/conflicts/detect triggers full audit")
    void testDetectConflicts() throws Exception {
        mockMvc.perform(post("/api/v1/timetable/conflicts/detect")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEntriesAudited").isNumber());
    }
}

