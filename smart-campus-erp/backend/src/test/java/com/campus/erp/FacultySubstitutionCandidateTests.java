package com.campus.erp;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyCourseAssignment;
import com.campus.erp.faculty.FacultyCourseAssignmentRepository;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.section.Section;
import com.campus.erp.section.SectionRepository;
import com.campus.erp.timetable.*;
import com.campus.erp.timetable.ai.CandidateFacultyDTO;
import com.campus.erp.timetable.ai.FacultySubstitutionService;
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

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class FacultySubstitutionCandidateTests {

    @Autowired private FacultySubstitutionService substitutionService;
    @Autowired private FacultyRepository facultyRepository;
    @Autowired private FacultyCourseAssignmentRepository assignmentRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private CourseRepository courseRepository;
    @Autowired private SectionRepository sectionRepository;
    @Autowired private ClassroomRepository classroomRepository;
    @Autowired private TimeSlotRepository timeSlotRepository;
    @Autowired private AcademicTermRepository termRepository;
    @Autowired private TimetableEntryRepository entryRepository;

    private Department csDept;
    private Department mathDept;
    private Course dsCourse;
    private Section sectionA;
    private Classroom room101;
    private TimeSlot mon9am;
    private AcademicTerm term;
    private Faculty primaryFaculty;
    private Faculty csSubFaculty;
    private Faculty mathSubFaculty;
    private Faculty onLeaveFaculty;
    private TimetableEntry primaryEntry;

    @BeforeEach
    void setup() {
        csDept = departmentRepository.save(new Department("CS", "Computer Science", "CS Building"));
        mathDept = departmentRepository.save(new Department("MATH", "Mathematics", "Science Block"));

        dsCourse = new Course();
        dsCourse.setCode("TST-CS201");
        dsCourse.setName("Data Structures");
        dsCourse.setCredits(4);
        dsCourse.setDepartment(csDept);
        dsCourse = courseRepository.save(dsCourse);

        term = new AcademicTerm();
        term.setTermName("Fall 2026");
        term.setAcademicYear("2026-2027");
        term.setSemesterNumber(1);
        term.setStartDate(LocalDate.of(2026, 8, 1));
        term.setEndDate(LocalDate.of(2026, 12, 15));
        term.setActive(true);
        term = termRepository.save(term);

        sectionA = new Section();
        sectionA.setSectionName("CS-A");
        sectionA.setCourse(dsCourse);
        sectionA.setAcademicTermId(term.getId());
        sectionA.setMaxCapacity(60);
        sectionA.setCurrentEnrollment(45);
        sectionA = sectionRepository.save(sectionA);

        room101 = classroomRepository.save(new Classroom("LH-101", "Main Block", 1, 70, RoomType.LECTURE_HALL, "Projector", true));
        mon9am = timeSlotRepository.save(new TimeSlot(DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(10, 0), "Period 1 (9-10 AM)", 1, true));

        // Primary faculty
        primaryFaculty = new Faculty();
        primaryFaculty.setEmployeeId("FAC_CS_01");
        primaryFaculty.setFirstName("Alan");
        primaryFaculty.setLastName("Turing");
        primaryFaculty.setEmail("alan.turing@campus.edu");
        primaryFaculty.setDepartment(csDept);
        primaryFaculty.setStatus(Faculty.FacultyStatus.AVAILABLE);
        primaryFaculty = facultyRepository.save(primaryFaculty);

        // Qualified CS substitute
        csSubFaculty = new Faculty();
        csSubFaculty.setEmployeeId("FAC_CS_02");
        csSubFaculty.setFirstName("Grace");
        csSubFaculty.setLastName("Hopper");
        csSubFaculty.setEmail("grace.hopper@campus.edu");
        csSubFaculty.setDepartment(csDept);
        csSubFaculty.setStatus(Faculty.FacultyStatus.AVAILABLE);
        csSubFaculty = facultyRepository.save(csSubFaculty);

        // Register course assignment for Grace
        assignmentRepository.save(new FacultyCourseAssignment(csSubFaculty, dsCourse, sectionA, term, "2026-2027"));

        // Math faculty (cross-department)
        mathSubFaculty = new Faculty();
        mathSubFaculty.setEmployeeId("FAC_MATH_01");
        mathSubFaculty.setFirstName("Ada");
        mathSubFaculty.setLastName("Lovelace");
        mathSubFaculty.setEmail("ada.lovelace@campus.edu");
        mathSubFaculty.setDepartment(mathDept);
        mathSubFaculty.setStatus(Faculty.FacultyStatus.AVAILABLE);
        mathSubFaculty = facultyRepository.save(mathSubFaculty);

        // Faculty on leave
        onLeaveFaculty = new Faculty();
        onLeaveFaculty.setEmployeeId("FAC_CS_03");
        onLeaveFaculty.setFirstName("John");
        onLeaveFaculty.setLastName("Backus");
        onLeaveFaculty.setEmail("john.backus@campus.edu");
        onLeaveFaculty.setDepartment(csDept);
        onLeaveFaculty.setStatus(Faculty.FacultyStatus.ON_LEAVE);
        onLeaveFaculty = facultyRepository.save(onLeaveFaculty);

        primaryEntry = entryRepository.save(new TimetableEntry(
                term, sectionA, dsCourse, primaryFaculty, room101, mon9am,
                RecurrenceType.WEEKLY, TimetableEntryStatus.ACTIVE, "Regular class"
        ));
    }

    @Test
    @DisplayName("Should find eligible candidates excluding absent faculty and faculty on leave")
    void testFindEligibleCandidatesExclusions() {
        List<CandidateFacultyDTO> candidates = substitutionService.findEligibleCandidates(primaryEntry, primaryFaculty.getId());

        assertThat(candidates).isNotEmpty();
        assertThat(candidates).noneMatch(c -> c.facultyId().equals(primaryFaculty.getId()));
        assertThat(candidates).noneMatch(c -> c.facultyId().equals(onLeaveFaculty.getId()));
        assertThat(candidates).anyMatch(c -> c.facultyId().equals(csSubFaculty.getId()));
    }

    @Test
    @DisplayName("Should rank qualified course assigned faculty higher than cross-department faculty")
    void testSubjectCompatibilityRanking() {
        List<CandidateFacultyDTO> candidates = substitutionService.findEligibleCandidates(primaryEntry, primaryFaculty.getId());

        assertThat(candidates.size()).isGreaterThanOrEqualTo(2);
        CandidateFacultyDTO top = candidates.get(0);

        assertThat(top.facultyId()).isEqualTo(csSubFaculty.getId());
        assertThat(top.subjectCompatibility()).isEqualTo(1.0);
        assertThat(top.compositeScore()).isGreaterThan(0.8);

        CandidateFacultyDTO mathCand = candidates.stream()
                .filter(c -> c.facultyId().equals(mathSubFaculty.getId()))
                .findFirst()
                .orElse(null);
        assertThat(mathCand).isNotNull();
        assertThat(top.compositeScore()).isGreaterThan(mathCand.compositeScore());
    }

    @Test
    @DisplayName("Should strictly exclude candidate who has a clash in the same time slot")
    void testClashExclusion() {
        Section sectionB = new Section();
        sectionB.setSectionName("CS-B");
        sectionB.setCourse(dsCourse);
        sectionB.setAcademicTermId(term.getId());
        sectionB.setMaxCapacity(60);
        sectionB.setCurrentEnrollment(40);
        sectionB = sectionRepository.save(sectionB);

        Classroom room102 = classroomRepository.save(new Classroom("LH-102", "Main Block", 1, 60, RoomType.LECTURE_HALL, "Projector", true));

        entryRepository.save(new TimetableEntry(
                term, sectionB, dsCourse, csSubFaculty, room102, mon9am,
                RecurrenceType.WEEKLY, TimetableEntryStatus.ACTIVE, "Clashing class"
        ));

        List<CandidateFacultyDTO> candidates = substitutionService.findEligibleCandidates(primaryEntry, primaryFaculty.getId());
        assertThat(candidates).noneMatch(c -> c.facultyId().equals(csSubFaculty.getId()));
    }
}

