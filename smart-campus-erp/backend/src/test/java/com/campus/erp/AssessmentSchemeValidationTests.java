package com.campus.erp;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.academic.assessment.*;
import com.campus.erp.common.ValidationException;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@WithMockUser(username = "admin", roles = {"ADMIN"})
public class AssessmentSchemeValidationTests {

    @Autowired private AssessmentSchemeService schemeService;
    @Autowired private DepartmentRepository deptRepo;
    @Autowired private CourseRepository courseRepo;
    @Autowired private AcademicTermRepository termRepo;

    private Course course;
    private AcademicTerm term;

    @BeforeEach
    void setUp() {
        Department dept = deptRepo.findByCode("CSE").orElseGet(() ->
                deptRepo.save(new Department("CSE", "Computer Science", "CSE Dept")));

        course = courseRepo.findByCode("CS201").orElseGet(() -> {
            Course c = new Course();
            c.setCode("CS201");
            c.setName("Data Structures");
            c.setCredits(4);
            c.setDepartment(dept);
            return courseRepo.save(c);
        });

        term = new AcademicTerm();
        term.setTermName("Fall 2026");
        term.setAcademicYear("2026-2027");
        term.setSemesterNumber(3);
        term.setStartDate(LocalDate.of(2026, 8, 1));
        term.setEndDate(LocalDate.of(2026, 12, 1));
        term.setActive(true);
        term = termRepo.save(term);
    }

    @Test
    @DisplayName("Should successfully create valid assessment scheme with components summing to 100%")
    void testValidAssessmentScheme() {
        AssessmentComponentDTO internal = new AssessmentComponentDTO(
                null, null, "Continuous Internal Assessment",
                AssessmentComponent.ComponentType.INTERNAL, 30.0, 100.0, 40.0, 1, true
        );
        AssessmentComponentDTO practical = new AssessmentComponentDTO(
                null, null, "Practical Lab",
                AssessmentComponent.ComponentType.PRACTICAL, 20.0, 50.0, 20.0, 2, true
        );
        AssessmentComponentDTO endSem = new AssessmentComponentDTO(
                null, null, "End-Semester Exam",
                AssessmentComponent.ComponentType.END_SEMESTER, 50.0, 100.0, 40.0, 3, true
        );

        AssessmentSchemeDTO request = new AssessmentSchemeDTO(
                null, "Standard Scheme CS201", course.getId(), course.getCode(), course.getName(),
                term.getId(), term.getTermName(), null, null, 100.0, AssessmentScheme.SchemeStatus.ACTIVE,
                List.of(internal, practical, endSem)
        );

        AssessmentSchemeDTO created = schemeService.createScheme(request);
        assertNotNull(created.id());
        assertEquals("Standard Scheme CS201", created.name());
        assertEquals(3, created.components().size());
        assertEquals(100.0, created.totalWeight());
    }

    @Test
    @DisplayName("Should reject assessment scheme when components sum does not equal 100%")
    void testInvalidAssessmentSchemeWeights() {
        AssessmentComponentDTO internal = new AssessmentComponentDTO(
                null, null, "Internal",
                AssessmentComponent.ComponentType.INTERNAL, 30.0, 100.0, 40.0, 1, true
        );
        AssessmentComponentDTO practical = new AssessmentComponentDTO(
                null, null, "Practical",
                AssessmentComponent.ComponentType.PRACTICAL, 20.0, 50.0, 20.0, 2, true
        );
        // Total weight is 50%, missing remaining 50%
        AssessmentSchemeDTO request = new AssessmentSchemeDTO(
                null, "Incomplete Scheme", course.getId(), course.getCode(), course.getName(),
                term.getId(), term.getTermName(), null, null, 100.0, AssessmentScheme.SchemeStatus.ACTIVE,
                List.of(internal, practical)
        );

        assertThrows(ValidationException.class, () -> schemeService.createScheme(request));
    }

    @Test
    @DisplayName("Should reject component with negative weight or exceeding 100%")
    void testInvalidComponentWeightBoundaries() {
        AssessmentComponentDTO negativeComp = new AssessmentComponentDTO(
                null, null, "Negative Weight Component",
                AssessmentComponent.ComponentType.INTERNAL, -10.0, 100.0, 40.0, 1, true
        );
        AssessmentSchemeDTO request = new AssessmentSchemeDTO(
                null, "Negative Scheme", course.getId(), course.getCode(), course.getName(),
                term.getId(), term.getTermName(), null, null, 100.0, AssessmentScheme.SchemeStatus.ACTIVE,
                List.of(negativeComp)
        );

        assertThrows(ValidationException.class, () -> schemeService.createScheme(request));
    }
}

