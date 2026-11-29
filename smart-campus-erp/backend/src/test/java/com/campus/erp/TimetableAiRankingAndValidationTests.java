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
import com.campus.erp.timetable.ai.*;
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
public class TimetableAiRankingAndValidationTests {

    @Autowired private TimetableAiRankingService rankingService;
    @Autowired private TimetableSubstitutionValidator validator;
    @Autowired private FacultyRepository facultyRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private CourseRepository courseRepository;
    @Autowired private SectionRepository sectionRepository;
    @Autowired private ClassroomRepository classroomRepository;
    @Autowired private TimeSlotRepository timeSlotRepository;
    @Autowired private AcademicTermRepository termRepository;
    @Autowired private TimetableEntryRepository entryRepository;

    private TimetableEntry entry;
    private Faculty candidateFaculty;
    private Faculty onLeaveFaculty;

    @BeforeEach
    void setup() {
        Department dept = departmentRepository.save(new Department("CIVIL", "Civil Engineering", "Civil Block"));

        Course course = new Course();
        course.setCode("CE101");
        course.setName("Structural Mechanics");
        course.setCredits(3);
        course.setDepartment(dept);
        course = courseRepository.save(course);

        AcademicTerm term = new AcademicTerm();
        term.setTermName("Fall 2026");
        term.setAcademicYear("2026-2027");
        term.setSemesterNumber(1);
        term.setStartDate(LocalDate.of(2026, 8, 1));
        term.setEndDate(LocalDate.of(2026, 12, 15));
        term.setActive(true);
        term = termRepository.save(term);

        Section section = new Section();
        section.setSectionName("CE-A");
        section.setCourse(course);
        section.setAcademicTermId(term.getId());
        section.setMaxCapacity(50);
        section.setCurrentEnrollment(35);
        section = sectionRepository.save(section);

        Classroom room = classroomRepository.save(new Classroom("CR-201", "Civil Block", 2, 50, RoomType.LECTURE_HALL, "Whiteboard", true));
        TimeSlot slot = timeSlotRepository.save(new TimeSlot(DayOfWeek.TUESDAY, LocalTime.of(10, 0), LocalTime.of(11, 0), "Period 2 (10-11 AM)", 2, true));

        Faculty origFaculty = new Faculty();
        origFaculty.setEmployeeId("FAC_CE_01");
        origFaculty.setFirstName("Robert");
        origFaculty.setLastName("Hooke");
        origFaculty.setEmail("robert.hooke@campus.edu");
        origFaculty.setDepartment(dept);
        origFaculty.setStatus(Faculty.FacultyStatus.AVAILABLE);
        origFaculty = facultyRepository.save(origFaculty);

        candidateFaculty = new Faculty();
        candidateFaculty.setEmployeeId("FAC_CE_02");
        candidateFaculty.setFirstName("Thomas");
        candidateFaculty.setLastName("Young");
        candidateFaculty.setEmail("thomas.young@campus.edu");
        candidateFaculty.setDepartment(dept);
        candidateFaculty.setStatus(Faculty.FacultyStatus.AVAILABLE);
        candidateFaculty = facultyRepository.save(candidateFaculty);

        onLeaveFaculty = new Faculty();
        onLeaveFaculty.setEmployeeId("FAC_CE_03");
        onLeaveFaculty.setFirstName("Isambard");
        onLeaveFaculty.setLastName("Brunel");
        onLeaveFaculty.setEmail("brunel@campus.edu");
        onLeaveFaculty.setDepartment(dept);
        onLeaveFaculty.setStatus(Faculty.FacultyStatus.ON_LEAVE);
        onLeaveFaculty = facultyRepository.save(onLeaveFaculty);

        entry = entryRepository.save(new TimetableEntry(
                term, section, course, origFaculty, room, slot,
                RecurrenceType.WEEKLY, TimetableEntryStatus.ACTIVE, "Regular class"
        ));
    }

    @Test
    @DisplayName("Should rank candidates gracefully with deterministic fallback when AI is in fallback mode")
    void testRankingWithDeterministicFallback() {
        CandidateFacultyDTO c1 = new CandidateFacultyDTO(
                candidateFaculty.getId(), candidateFaculty.getEmployeeId(), candidateFaculty.getFullName(),
                candidateFaculty.getEmail(), null, "Civil", 0.85, 4, 18, 0.22, 0.82, true, "Department match"
        );

        AiSubstitutionRankingResponse ranking = rankingService.rankCandidates(entry, List.of(c1), "Sudden illness");

        assertThat(ranking.selectedFacultyId()).isEqualTo(candidateFaculty.getId());
        assertThat(ranking.confidence()).isGreaterThan(0.5);
        assertThat(ranking.reason()).isNotEmpty();
    }

    @Test
    @DisplayName("Validator should pass for valid clash-free active substitute faculty")
    void testValidationPasses() {
        TimetableSubstitutionValidationResult result = validator.validateSubstitution(entry, candidateFaculty.getId());

        assertThat(result.valid()).isTrue();
        assertThat(result.violations()).isEmpty();
        assertThat(result.checksPassed()).isNotEmpty();
    }

    @Test
    @DisplayName("Validator should reject faculty who is on leave")
    void testValidationRejectsOnLeave() {
        TimetableSubstitutionValidationResult result = validator.validateSubstitution(entry, onLeaveFaculty.getId());

        assertThat(result.valid()).isFalse();
        assertThat(result.violations()).anyMatch(v -> v.contains("inactive or on leave"));
    }
}

