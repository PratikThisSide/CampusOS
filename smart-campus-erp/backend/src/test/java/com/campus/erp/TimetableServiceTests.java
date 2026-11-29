package com.campus.erp;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.section.Section;
import com.campus.erp.section.SectionRepository;
import com.campus.erp.timetable.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class TimetableServiceTests {

    @Autowired private TimetableService timetableService;
    @Autowired private TimetableConflictDetector conflictDetector;
    @Autowired private TimetableAiResolutionService aiResolutionService;
    @Autowired private TimetableEntryRepository entryRepository;
    @Autowired private TimetableConflictRepository conflictRepository;
    @Autowired private ClassroomRepository classroomRepository;
    @Autowired private TimeSlotRepository timeSlotRepository;
    @Autowired private AcademicTermRepository termRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private CourseRepository courseRepository;
    @Autowired private SectionRepository sectionRepository;
    @Autowired private FacultyRepository facultyRepository;

    private AcademicTerm term;
    private Department department;
    private Course course1;
    private Course course2;
    private Section section1;
    private Section section2;
    private Faculty faculty1;
    private Faculty faculty2;
    private Classroom room1;
    private Classroom room2;
    private TimeSlot slotMon1;
    private TimeSlot slotMon2;

    @BeforeEach
    void setUp() {
        Department dept = new Department();
        dept.setCode("TT-CSE");
        dept.setName("Computer Science");
        dept.setDescription("CSE Dept");
        department = departmentRepository.save(dept);

        AcademicTerm t = new AcademicTerm();
        t.setTermName("Fall 2026");
        t.setAcademicYear("2026-2027");
        t.setSemesterNumber(1);
        t.setStartDate(LocalDate.of(2026, 8, 1));
        t.setEndDate(LocalDate.of(2026, 12, 20));
        t.setActive(true);
        term = termRepository.save(t);

        Course c1 = new Course();
        c1.setCode("CS-301");
        c1.setName("Data Structures");
        c1.setDescription("Core CS");
        c1.setCredits(4);
        c1.setDepartment(department);
        c1.setSemesterOffered(3);
        course1 = courseRepository.save(c1);

        Course c2 = new Course();
        c2.setCode("CS-302");
        c2.setName("Database Systems");
        c2.setDescription("Core DB");
        c2.setCredits(4);
        c2.setDepartment(department);
        c2.setSemesterOffered(3);
        course2 = courseRepository.save(c2);

        Faculty f1 = new Faculty();
        f1.setEmployeeId("EMP-TT1");
        f1.setFirstName("Alan");
        f1.setLastName("Turing");
        f1.setEmail("alan@campus.edu");
        f1.setPhone("1234567890");
        f1.setDepartment(department);
        f1.setDesignation("Professor");
        faculty1 = facultyRepository.save(f1);

        Faculty f2 = new Faculty();
        f2.setEmployeeId("EMP-TT2");
        f2.setFirstName("Grace");
        f2.setLastName("Hopper");
        f2.setEmail("grace@campus.edu");
        f2.setPhone("0987654321");
        f2.setDepartment(department);
        f2.setDesignation("Associate Professor");
        faculty2 = facultyRepository.save(f2);

        Section s1 = new Section();
        s1.setCourse(course1);
        s1.setSectionName("TT-5A");
        s1.setFaculty(faculty1);
        s1.setMaxCapacity(50);
        s1.setCurrentEnrollment(45);
        s1.setAcademicTermId(term.getId());
        section1 = sectionRepository.save(s1);

        Section s2 = new Section();
        s2.setCourse(course2);
        s2.setSectionName("TT-5B");
        s2.setFaculty(faculty2);
        s2.setMaxCapacity(50);
        s2.setCurrentEnrollment(45);
        s2.setAcademicTermId(term.getId());
        section2 = sectionRepository.save(s2);

        room1 = classroomRepository.save(Classroom.builder()
                .roomNumber("R-101")
                .building("Block A")
                .floor(1)
                .capacity(60)
                .roomType(RoomType.LECTURE_HALL)
                .isActive(true)
                .build());

        room2 = classroomRepository.save(Classroom.builder()
                .roomNumber("R-102")
                .building("Block A")
                .floor(1)
                .capacity(60)
                .roomType(RoomType.LECTURE_HALL)
                .isActive(true)
                .build());

        slotMon1 = timeSlotRepository.save(TimeSlot.builder()
                .dayOfWeek(DayOfWeek.MONDAY)
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(10, 0))
                .slotLabel("09:00 - 10:00")
                .slotOrder(1)
                .isActive(true)
                .build());

        slotMon2 = timeSlotRepository.save(TimeSlot.builder()
                .dayOfWeek(DayOfWeek.MONDAY)
                .startTime(LocalTime.of(10, 0))
                .endTime(LocalTime.of(11, 0))
                .slotLabel("10:00 - 11:00")
                .slotOrder(2)
                .isActive(true)
                .build());
    }

    @Test
    @DisplayName("Create timetable entry successfully without conflict")
    void testCreateTimetableEntrySuccess() {
        CreateTimetableEntryRequest req = CreateTimetableEntryRequest.builder()
                .academicTermId(term.getId())
                .sectionId(section1.getId())
                .courseId(course1.getId())
                .facultyId(faculty1.getId())
                .classroomId(room1.getId())
                .timeSlotId(slotMon1.getId())
                .recurrenceType(RecurrenceType.WEEKLY)
                .notes("Lecture 1")
                .build();

        TimetableEntryDTO dto = timetableService.createEntry(req);

        assertNotNull(dto);
        assertNotNull(dto.getId());
        assertEquals("CS-301", dto.getCourseCode());
        assertEquals("TT-5A", dto.getSectionName());
        assertEquals("R-101", dto.getRoomNumber());
        assertEquals(DayOfWeek.MONDAY, dto.getDayOfWeek());
    }

    @Test
    @DisplayName("Get Section timetable grid")
    void testGetSectionGrid() {
        timetableService.createEntry(CreateTimetableEntryRequest.builder()
                .academicTermId(term.getId())
                .sectionId(section1.getId())
                .courseId(course1.getId())
                .facultyId(faculty1.getId())
                .classroomId(room1.getId())
                .timeSlotId(slotMon1.getId())
                .build());

        TimetableGridDTO grid = timetableService.getSectionGrid(section1.getId(), term.getId());

        assertNotNull(grid);
        assertEquals("SECTION", grid.getGridType());
        assertEquals(section1.getId(), grid.getTargetId());
        assertEquals(1, grid.getTotalWeeklyClasses());
        assertTrue(grid.getSchedule().containsKey("MONDAY"));
        assertEquals(1, grid.getSchedule().get("MONDAY").size());
    }

    @Test
    @DisplayName("Resolve Room Conflict using AI suggestions")
    void testAiResolutionServiceAndResolution() {
        TimetableEntry e1 = entryRepository.save(TimetableEntry.builder()
                .academicTerm(term)
                .section(section1)
                .course(course1)
                .faculty(faculty1)
                .classroom(room1)
                .timeSlot(slotMon1)
                .status(TimetableEntryStatus.ACTIVE)
                .build());

        TimetableEntry e2 = entryRepository.save(TimetableEntry.builder()
                .academicTerm(term)
                .section(section2)
                .course(course2)
                .faculty(faculty2)
                .classroom(room1) // same room
                .timeSlot(slotMon1) // same slot
                .status(TimetableEntryStatus.ACTIVE)
                .build());

        ClashDetectionSummaryDTO audit = conflictDetector.runFullAudit(term.getId());
        assertEquals(1, audit.getConflictsDetected());
        assertEquals(1, audit.getRoomClashes());

        TimetableConflict conflict = conflictRepository.findAll().get(0);

        var suggestions = aiResolutionService.generateResolutionOptions(conflict.getId());
        assertNotNull(suggestions);
        assertTrue(suggestions.containsKey("suggestions"));
        List<?> list = (List<?>) suggestions.get("suggestions");
        assertFalse(list.isEmpty());

        ResolveConflictRequest resReq = ResolveConflictRequest.builder()
                .action(ResolveConflictRequest.ResolveAction.CHANGE_ROOM)
                .targetEntryId(e2.getId())
                .targetClassroomId(room2.getId())
                .resolutionNotes("AI suggested room reassignment")
                .build();

        TimetableConflictDTO resolved = timetableService.resolveConflict(conflict.getId(), resReq);

        assertEquals(ConflictStatus.RESOLVED, resolved.getStatus());
        assertNotNull(resolved.getResolvedAt());
        assertTrue(resolved.getResolutionDetails().contains("Reallocated"));

        ClashDetectionSummaryDTO audit2 = conflictDetector.runFullAudit(term.getId());
        assertEquals(0, audit2.getConflictsDetected());
    }
}

