package com.campus.erp;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.ai.agent.*;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyCourseAssignment;
import com.campus.erp.faculty.FacultyCourseAssignmentRepository;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.notification.NotificationRepository;
import com.campus.erp.section.Section;
import com.campus.erp.section.SectionRepository;
import com.campus.erp.timetable.*;
import com.campus.erp.timetable.ai.TimetableAiConfigDTO;
import com.campus.erp.timetable.ai.TimetableAiConfigService;
import com.campus.erp.timetable.ai.TimetableAiRollbackService;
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
public class TimetableAutonomousExecutionAndRollbackTests {

    @Autowired private TimetableConflictAutomationHandler handler;
    @Autowired private TimetableAiConfigService configService;
    @Autowired private TimetableAiRollbackService rollbackService;
    @Autowired private TimetableEntryRepository entryRepository;
    @Autowired private FacultyRepository facultyRepository;
    @Autowired private FacultyCourseAssignmentRepository assignmentRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private CourseRepository courseRepository;
    @Autowired private SectionRepository sectionRepository;
    @Autowired private ClassroomRepository classroomRepository;
    @Autowired private TimeSlotRepository timeSlotRepository;
    @Autowired private AcademicTermRepository termRepository;
    @Autowired private AiActionRepository actionRepository;
    @Autowired private NotificationRepository notificationRepository;

    private TimetableEntry entry;
    private Faculty primaryFaculty;
    private Faculty substituteFaculty;

    @BeforeEach
    void setup() {
        Department dept = departmentRepository.save(new Department("EE", "Electrical Engineering", "EE Wing"));

        Course course = new Course();
        course.setCode("EE301");
        course.setName("Signals and Systems");
        course.setCredits(4);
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
        section.setSectionName("EE-A");
        section.setCourse(course);
        section.setAcademicTermId(term.getId());
        section.setMaxCapacity(60);
        section.setCurrentEnrollment(48);
        section = sectionRepository.save(section);

        Classroom room = classroomRepository.save(new Classroom("EE-101", "EE Wing", 1, 60, RoomType.LECTURE_HALL, "Projector", true));
        TimeSlot slot = timeSlotRepository.save(new TimeSlot(DayOfWeek.WEDNESDAY, LocalTime.of(11, 0), LocalTime.of(12, 0), "Period 3 (11-12 AM)", 3, true));

        primaryFaculty = new Faculty();
        primaryFaculty.setEmployeeId("FAC_EE_01");
        primaryFaculty.setFirstName("Nikola");
        primaryFaculty.setLastName("Tesla");
        primaryFaculty.setEmail("nikola.tesla@campus.edu");
        primaryFaculty.setDepartment(dept);
        primaryFaculty.setStatus(Faculty.FacultyStatus.AVAILABLE);
        primaryFaculty = facultyRepository.save(primaryFaculty);

        substituteFaculty = new Faculty();
        substituteFaculty.setEmployeeId("FAC_EE_02");
        substituteFaculty.setFirstName("Michael");
        substituteFaculty.setLastName("Faraday");
        substituteFaculty.setEmail("michael.faraday@campus.edu");
        substituteFaculty.setDepartment(dept);
        substituteFaculty.setStatus(Faculty.FacultyStatus.AVAILABLE);
        substituteFaculty = facultyRepository.save(substituteFaculty);

        assignmentRepository.save(new FacultyCourseAssignment(substituteFaculty, course, section, term, "2026-2027"));

        entry = entryRepository.save(new TimetableEntry(
                term, section, course, primaryFaculty, room, slot,
                RecurrenceType.WEEKLY, TimetableEntryStatus.ACTIVE, "Regular class"
        ));

        // Ensure automation is enabled with AUTO_EXECUTE_LOW_RISK
        configService.updateConfig(new TimetableAiConfigDTO(true, AiAutonomyLevel.AUTO_EXECUTE_LOW_RISK, 0.70, "EXAM_PERIOD", "TEST_ADMIN"), "TEST_ADMIN");
    }

    @Test
    @DisplayName("Should autonomously substitute faculty, execute atomic mutation, emit notification, and allow safe rollback")
    void testAutonomousExecutionAndRollbackCycle() {
        AiEvent event = new AiEvent(
                AiEventType.FACULTY_UNAVAILABLE,
                "FACULTY_SERVICE",
                AiEventSeverity.HIGH,
                "FACULTY",
                primaryFaculty.getId(),
                "KEY_ABSENCE_" + System.currentTimeMillis(),
                "{\"reason\":\"Medical leave\"}"
        );

        AiExecutionContext ctx = AiExecutionContext.system();
        AiDecision decision = handler.evaluate(event, ctx);

        assertThat(decision.getDecisionType()).isEqualTo(AiDecisionType.PROPOSE_AUTOMATION);

        // Run execution
        List<AiAction> actions = handler.createProposedActions(event, decision, ctx);
        assertThat(actions).isNotEmpty();

        AiAction execAction = actions.get(0);
        assertThat(execAction.getActionStatus()).isEqualTo(AiActionStatus.EXECUTED);
        assertThat(execAction.getTargetEntityId()).isEqualTo(entry.getId());

        // Verify timetable entry was mutated to substitute faculty
        TimetableEntry updatedEntry = entryRepository.findById(entry.getId()).orElseThrow();
        assertThat(updatedEntry.getFaculty().getId()).isEqualTo(substituteFaculty.getId());

        // Save action to DB to test rollback
        execAction = actionRepository.save(execAction);

        // Perform administrative rollback
        AiActionDTO rolledBack = rollbackService.rollbackSubstitution(execAction.getId(), "Faculty recovered early");

        assertThat(rolledBack.actionStatus()).isEqualTo(AiActionStatus.BLOCKED);

        // Verify timetable entry was reverted back to Nikola Tesla
        TimetableEntry revertedEntry = entryRepository.findById(entry.getId()).orElseThrow();
        assertThat(revertedEntry.getFaculty().getId()).isEqualTo(primaryFaculty.getId());
    }
}

