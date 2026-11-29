package com.campus.erp;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.ai.tool.*;
import com.campus.erp.auth.*;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.section.Section;
import com.campus.erp.section.SectionRepository;
import com.campus.erp.timetable.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class TimetableAiToolTests {

    @Autowired private GetTimetableScheduleTool scheduleTool;
    @Autowired private DetectTimetableClashesTool clashesTool;
    @Autowired private ToolRegistry toolRegistry;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private AcademicTermRepository termRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private CourseRepository courseRepository;
    @Autowired private SectionRepository sectionRepository;
    @Autowired private FacultyRepository facultyRepository;
    @Autowired private ClassroomRepository classroomRepository;
    @Autowired private TimeSlotRepository timeSlotRepository;
    @Autowired private TimetableEntryRepository entryRepository;

    private User adminUser;
    private Section section;
    private Course course;
    private Faculty faculty;

    @BeforeEach
    void setUp() {
        adminUser = userRepository.findByUsername("timetable_ai_admin").orElseGet(() ->
                userRepository.save(new User("timetable_ai_admin", "aiadmin@campus.edu", passwordEncoder.encode("pass"), UserRole.ADMIN)));

        Department dept = new Department();
        dept.setCode("TOOL-CSE");
        dept.setName("CSE AI Tool");
        dept.setDescription("Desc");
        dept = departmentRepository.save(dept);

        AcademicTerm term = new AcademicTerm();
        term.setTermName("Fall 2026");
        term.setAcademicYear("2026-2027");
        term.setSemesterNumber(1);
        term.setStartDate(LocalDate.of(2026, 8, 1));
        term.setEndDate(LocalDate.of(2026, 12, 20));
        term.setActive(true);
        term = termRepository.save(term);

        Course c = new Course();
        c.setCode("TOOL-101");
        c.setName("Artificial Intelligence");
        c.setDescription("AI Course");
        c.setCredits(4);
        c.setDepartment(dept);
        c.setSemesterOffered(3);
        course = courseRepository.save(c);

        Faculty f = new Faculty();
        f.setEmployeeId("EMP-TOOL");
        f.setFirstName("Ada");
        f.setLastName("Lovelace");
        f.setEmail("ada@campus.edu");
        f.setPhone("1113335555");
        f.setDepartment(dept);
        f.setDesignation("Professor");
        faculty = facultyRepository.save(f);

        Section s = new Section();
        s.setCourse(course);
        s.setSectionName("TOOL-5A");
        s.setFaculty(faculty);
        s.setMaxCapacity(60);
        s.setCurrentEnrollment(50);
        s.setAcademicTermId(term.getId());
        section = sectionRepository.save(s);

        Classroom room = classroomRepository.save(Classroom.builder().roomNumber("TL-101").building("Block T").floor(1).capacity(80).roomType(RoomType.LECTURE_HALL).isActive(true).build());
        TimeSlot slot = timeSlotRepository.save(TimeSlot.builder().dayOfWeek(DayOfWeek.THURSDAY).startTime(LocalTime.of(14, 0)).endTime(LocalTime.of(15, 0)).slotLabel("14:00 - 15:00").slotOrder(5).isActive(true).build());

        entryRepository.save(TimetableEntry.builder().academicTerm(term).section(section).course(course).faculty(faculty).classroom(room).timeSlot(slot).status(TimetableEntryStatus.ACTIVE).build());
    }

    @Test
    @DisplayName("ToolRegistry contains both timetable AI tools")
    void testToolRegistryContainsTimetableTools() {
        assertTrue(toolRegistry.get("getTimetableSchedule").isPresent());
        assertTrue(toolRegistry.get("detectTimetableClashes").isPresent());
    }

    @Test
    @DisplayName("GetTimetableScheduleTool returns active class schedule")
    void testGetTimetableScheduleTool() {
        ToolContext ctx = new ToolContext(new SecurityUser(adminUser));
        ObjectNode args = objectMapper.createObjectNode()
                .put("sectionName", "TOOL-5A")
                .put("dayOfWeek", "THURSDAY");

        ToolResult result = scheduleTool.execute(ctx, args);

        assertEquals(ToolResult.Status.SUCCESS, result.status());
        assertNotNull(result.data());
        JsonNode data = objectMapper.valueToTree(result.data());
        assertEquals(1, data.get("totalClasses").asInt());
        JsonNode first = data.get("schedule").get(0);
        assertEquals("TOOL-101", first.get("courseCode").asText());
        assertEquals("THURSDAY", first.get("dayOfWeek").asText());
    }

    @Test
    @DisplayName("DetectTimetableClashesTool executes audit successfully")
    void testDetectTimetableClashesTool() {
        ToolContext ctx = new ToolContext(new SecurityUser(adminUser));
        ObjectNode args = objectMapper.createObjectNode();

        ToolResult result = clashesTool.execute(ctx, args);

        assertEquals(ToolResult.Status.SUCCESS, result.status());
        assertNotNull(result.data());
        JsonNode data = objectMapper.valueToTree(result.data());
        assertTrue(data.has("totalEntriesAudited"));
        assertTrue(data.has("conflictsDetected"));
    }
}

