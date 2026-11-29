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
public class TimetableConflictTests {

    @Autowired private TimetableConflictDetector conflictDetector;
    @Autowired private TimetableEntryRepository entryRepository;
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
    private Classroom smallRoom;
    private Classroom largeRoom;
    private TimeSlot slotTue1;

    @BeforeEach
    void setUp() {
        Department dept = new Department();
        dept.setCode("CONF-CSE");
        dept.setName("CSE Conflict");
        dept.setDescription("Test");
        department = departmentRepository.save(dept);

        AcademicTerm t = new AcademicTerm();
        t.setTermName("Spring 2027");
        t.setAcademicYear("2026-2027");
        t.setSemesterNumber(2);
        t.setStartDate(LocalDate.of(2027, 1, 1));
        t.setEndDate(LocalDate.of(2027, 5, 30));
        t.setActive(true);
        term = termRepository.save(t);

        Course c1 = new Course();
        c1.setCode("CONF-101");
        c1.setName("Algorithms");
        c1.setDescription("Algo");
        c1.setCredits(4);
        c1.setDepartment(department);
        c1.setSemesterOffered(4);
        course1 = courseRepository.save(c1);

        Course c2 = new Course();
        c2.setCode("CONF-102");
        c2.setName("Operating Systems");
        c2.setDescription("OS");
        c2.setCredits(4);
        c2.setDepartment(department);
        c2.setSemesterOffered(4);
        course2 = courseRepository.save(c2);

        Faculty f1 = new Faculty();
        f1.setEmployeeId("EMP-CF1");
        f1.setFirstName("Donald");
        f1.setLastName("Knuth");
        f1.setEmail("knuth@campus.edu");
        f1.setPhone("1112223334");
        f1.setDepartment(department);
        f1.setDesignation("Professor");
        faculty1 = facultyRepository.save(f1);

        Faculty f2 = new Faculty();
        f2.setEmployeeId("EMP-CF2");
        f2.setFirstName("Ken");
        f2.setLastName("Thompson");
        f2.setEmail("ken@campus.edu");
        f2.setPhone("5556667778");
        f2.setDepartment(department);
        f2.setDesignation("Professor");
        faculty2 = facultyRepository.save(f2);

        Section s1 = new Section();
        s1.setCourse(course1);
        s1.setSectionName("CF-1A");
        s1.setFaculty(faculty1);
        s1.setMaxCapacity(60);
        s1.setCurrentEnrollment(60);
        s1.setAcademicTermId(term.getId());
        section1 = sectionRepository.save(s1);

        Section s2 = new Section();
        s2.setCourse(course2);
        s2.setSectionName("CF-1B");
        s2.setFaculty(faculty2);
        s2.setMaxCapacity(60);
        s2.setCurrentEnrollment(60);
        s2.setAcademicTermId(term.getId());
        section2 = sectionRepository.save(s2);

        smallRoom = classroomRepository.save(Classroom.builder().roomNumber("SR-1").building("B1").floor(1).capacity(30).roomType(RoomType.LAB).isActive(true).build());
        largeRoom = classroomRepository.save(Classroom.builder().roomNumber("LR-1").building("B1").floor(1).capacity(100).roomType(RoomType.LECTURE_HALL).isActive(true).build());

        slotTue1 = timeSlotRepository.save(TimeSlot.builder().dayOfWeek(DayOfWeek.TUESDAY).startTime(LocalTime.of(9, 0)).endTime(LocalTime.of(10, 0)).slotLabel("09:00 - 10:00").slotOrder(1).isActive(true).build());
    }

    @Test
    @DisplayName("Detect Faculty Double-Booking Clash")
    void testDetectFacultyClash() {
        entryRepository.save(TimetableEntry.builder().academicTerm(term).section(section1).course(course1).faculty(faculty1).classroom(largeRoom).timeSlot(slotTue1).status(TimetableEntryStatus.ACTIVE).build());
        entryRepository.save(TimetableEntry.builder().academicTerm(term).section(section2).course(course2).faculty(faculty1).classroom(largeRoom).timeSlot(slotTue1).status(TimetableEntryStatus.ACTIVE).build());

        ClashDetectionSummaryDTO summary = conflictDetector.runFullAudit(term.getId());
        assertEquals(1, summary.getFacultyClashes());
        assertTrue(summary.getConflicts().stream().anyMatch(c -> c.getConflictType() == ConflictType.FACULTY_CLASH));
    }

    @Test
    @DisplayName("Detect Section Overlap Clash")
    void testDetectSectionClash() {
        entryRepository.save(TimetableEntry.builder().academicTerm(term).section(section1).course(course1).faculty(faculty1).classroom(largeRoom).timeSlot(slotTue1).status(TimetableEntryStatus.ACTIVE).build());
        entryRepository.save(TimetableEntry.builder().academicTerm(term).section(section1).course(course2).faculty(faculty2).classroom(largeRoom).timeSlot(slotTue1).status(TimetableEntryStatus.ACTIVE).build());

        ClashDetectionSummaryDTO summary = conflictDetector.runFullAudit(term.getId());
        assertEquals(1, summary.getSectionClashes());
        assertTrue(summary.getConflicts().stream().anyMatch(c -> c.getConflictType() == ConflictType.SECTION_CLASH));
    }

    @Test
    @DisplayName("Detect Room Capacity Overflow")
    void testDetectCapacityOverflow() {
        TimetableEntry e = entryRepository.save(TimetableEntry.builder().academicTerm(term).section(section1).course(course1).faculty(faculty1).classroom(smallRoom).timeSlot(slotTue1).status(TimetableEntryStatus.ACTIVE).build());

        List<TimetableConflict> clashes = conflictDetector.validateEntry(e, null);
        assertFalse(clashes.isEmpty());
        assertEquals(ConflictType.CAPACITY_OVERFLOW, clashes.get(0).getConflictType());
    }
}

