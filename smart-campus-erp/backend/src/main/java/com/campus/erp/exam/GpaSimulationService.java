package com.campus.erp.exam;

import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.enrollment.Enrollment;
import com.campus.erp.enrollment.EnrollmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class GpaSimulationService {

    private final AcademicResultCalculationService calculationService;
    private final GradingService gradingService;
    private final CourseRepository courseRepo;
    private final ExamResultRepository examResultRepo;
    private final EnrollmentRepository enrollmentRepo;
    private final AuthorizationService authorizationService;

    public GpaSimulationService(
            AcademicResultCalculationService calculationService,
            GradingService gradingService,
            CourseRepository courseRepo,
            ExamResultRepository examResultRepo,
            EnrollmentRepository enrollmentRepo,
            AuthorizationService authorizationService
    ) {
        this.calculationService = calculationService;
        this.gradingService = gradingService;
        this.courseRepo = courseRepo;
        this.examResultRepo = examResultRepo;
        this.enrollmentRepo = enrollmentRepo;
        this.authorizationService = authorizationService;
    }

    /** Returns only courses the target student is enrolled in for an active term. */
    public List<GpaSimulationDTO.CourseSimulationOption> getActiveCourseOptions(UUID studentId) {
        authorizationService.checkStudentAccess(studentId);
        return getActiveSimulationCourses(studentId).values().stream()
                .map(course -> new GpaSimulationDTO.CourseSimulationOption(
                        course.getCode(),
                        course.getName(),
                        course.getCredits()
                ))
                .toList();
    }

    private Map<String, Course> getActiveSimulationCourses(UUID studentId) {
        Map<String, Course> courses = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Enrollment enrollment : enrollmentRepo.findByStudentId(studentId)) {
            if (enrollment.getStatus() != Enrollment.EnrollmentStatus.ENROLLED
                    || enrollment.getAcademicTerm() == null
                    || !Boolean.TRUE.equals(enrollment.getAcademicTerm().getActive())) {
                continue;
            }

            Course course = enrollment.getCourse();
            if (course == null || course.getCode() == null || course.getCredits() == null || course.getCredits() <= 0) {
                continue;
            }
            courses.putIfAbsent(course.getCode().toUpperCase(Locale.ROOT), course);
        }
        return courses;
    }

    /**
     * Ephemeral semester SGPA & cumulative CGPA projection based on student simulation inputs.
     * Guarantees zero mutation to database records.
     */
    public GpaSimulationDTO.GpaSimulationResponse simulateSemesterGpa(UUID studentId, GpaSimulationDTO.GpaSimulationRequest request) {
        authorizationService.checkStudentAccess(studentId);
        if (request == null || request.courses() == null || request.courses().isEmpty()) {
            throw new IllegalArgumentException("At least one subject must be provided for GPA simulation");
        }

        Map<String, Course> activeCourses = getActiveSimulationCourses(studentId);
        if (activeCourses.isEmpty()) {
            throw new IllegalArgumentException("No courses are currently available for simulation");
        }

        Set<String> seenCourses = new HashSet<>();
        List<GpaSimulationDTO.CourseSimulationBreakdown> breakdown = new ArrayList<>();
        BigDecimal semesterWeightedPoints = BigDecimal.ZERO;
        int semesterCredits = 0;

        for (GpaSimulationDTO.CourseSimulationItem item : request.courses()) {
            if (item == null || item.courseCode() == null || item.courseCode().isBlank()) {
                throw new IllegalArgumentException("Course code is required for GPA simulation");
            }

            String courseCode = item.courseCode().trim().toUpperCase(Locale.ROOT);
            if (!seenCourses.add(courseCode)) {
                throw new IllegalArgumentException("Duplicate subject in simulation: " + item.courseCode());
            }

            Course course = activeCourses.get(courseCode);
            if (course == null) {
                throw new IllegalArgumentException("Course is not an active enrollment for this student: " + courseCode);
            }

            Double expectedMarks = item.expectedMarks();
            if (expectedMarks == null || !Double.isFinite(expectedMarks) || expectedMarks < 0.0 || expectedMarks > 100.0) {
                throw new IllegalArgumentException("Expected marks must be between 0 and 100 for " + item.courseCode());
            }

            int officialCr = course.getCredits();
            int appliedCr = officialCr;

            GradingPolicy policy = gradingService.resolveGradingPolicy(expectedMarks, ResultStatus.PASS);
            BigDecimal gradePoint = BigDecimal.valueOf(policy.getGradePoint()).setScale(2, RoundingMode.HALF_UP);
            BigDecimal weightedPoints = BigDecimal.valueOf(appliedCr).multiply(gradePoint);

            semesterWeightedPoints = semesterWeightedPoints.add(weightedPoints);
            semesterCredits += appliedCr;

            breakdown.add(new GpaSimulationDTO.CourseSimulationBreakdown(
                    course.getCode(),
                    course.getName(),
                    officialCr,
                    appliedCr,
                    expectedMarks,
                    policy.getGrade(),
                    Boolean.TRUE.equals(policy.getIsPassing()),
                    gradePoint,
                    weightedPoints.setScale(2, RoundingMode.HALF_UP)
            ));
        }

        if (!seenCourses.equals(activeCourses.keySet())) {
            throw new IllegalArgumentException("Scenario must include every active course and no other courses");
        }

        BigDecimal projectedSgpa = semesterCredits > 0 ?
                semesterWeightedPoints.divide(BigDecimal.valueOf(semesterCredits), 2, RoundingMode.HALF_UP) :
                BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        // Fetch authoritative underlying totals
        AcademicResultCalculationService.AuthoritativeTotals totals = calculationService.getAuthoritativeTotals(studentId);
        BigDecimal prevPoints = totals.exactWeightedPoints();
        BigDecimal prevCredits = totals.exactCredits();
        BigDecimal currentCgpa = totals.cgpa();

        BigDecimal projectedTotalPoints = prevPoints.add(semesterWeightedPoints);
        BigDecimal projectedTotalCredits = prevCredits.add(BigDecimal.valueOf(semesterCredits));

        BigDecimal projectedCgpa = projectedTotalCredits.compareTo(BigDecimal.ZERO) > 0 ?
                projectedTotalPoints.divide(projectedTotalCredits, 2, RoundingMode.HALF_UP) :
                BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        BigDecimal cgpaDelta = projectedCgpa.subtract(currentCgpa).setScale(2, RoundingMode.HALF_UP);

        return new GpaSimulationDTO.GpaSimulationResponse(
                currentCgpa,
                projectedSgpa,
                projectedCgpa,
                cgpaDelta,
                prevCredits.intValue(),
                semesterCredits,
                projectedTotalCredits.intValue(),
                breakdown
        );
    }

    /**
     * Ephemeral grade improvement simulation (e.g. CA$ attempt).
     */
    public GpaSimulationDTO.GradeImprovementResponse simulateGradeImprovement(UUID studentId, GpaSimulationDTO.GradeImprovementRequest request) {
        if (request == null || request.courseCode() == null || request.expectedMarks() == null) {
            throw new IllegalArgumentException("Course code and expected marks are required");
        }

        if (request.expectedMarks() < 0.0 || request.expectedMarks() > 100.0) {
            throw new IllegalArgumentException("Expected marks must be between 0 and 100");
        }

        Course course = courseRepo.findByCode(request.courseCode().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with code: " + request.courseCode()));

        AcademicResultCalculationService.AuthoritativeTotals totals = calculationService.getAuthoritativeTotals(studentId);
        BigDecimal currentCgpa = totals.cgpa();

        // Check if student has an existing exam result for this course
        List<ExamResult> existingResults = examResultRepo.findPublishedResultsByStudentId(studentId).stream()
                .filter(r -> r.getExam().getCourse().getId().equals(course.getId()))
                .toList();

        String currentGrade = "B";
        BigDecimal currentGp = new BigDecimal("6.00");
        int courseCredits = course.getCredits() != null ? course.getCredits() : 3;

        if (!existingResults.isEmpty()) {
            ExamResult last = existingResults.get(existingResults.size() - 1);
            if (last.getGrade() != null) currentGrade = last.getGrade();
            if (last.getGradePoint() != null) currentGp = BigDecimal.valueOf(last.getGradePoint()).setScale(2, RoundingMode.HALF_UP);
        }

        GradingPolicy newPolicy = gradingService.resolveGradingPolicy(request.expectedMarks(), ResultStatus.PASS);
        BigDecimal newGp = BigDecimal.valueOf(newPolicy.getGradePoint()).setScale(2, RoundingMode.HALF_UP);

        // Compute improvement delta in cumulative points
        BigDecimal cr = BigDecimal.valueOf(courseCredits);
        BigDecimal pointDelta = cr.multiply(newGp.subtract(currentGp));

        BigDecimal revisedTotalPoints = totals.exactWeightedPoints().add(pointDelta);
        BigDecimal projectedCgpa = totals.exactCredits().compareTo(BigDecimal.ZERO) > 0 ?
                revisedTotalPoints.divide(totals.exactCredits(), 2, RoundingMode.HALF_UP) :
                currentCgpa;

        BigDecimal cgpaDelta = projectedCgpa.subtract(currentCgpa).setScale(2, RoundingMode.HALF_UP);

        return new GpaSimulationDTO.GradeImprovementResponse(
                course.getCode(),
                course.getName(),
                courseCredits,
                currentGrade,
                currentGp,
                newPolicy.getGrade(),
                newGp,
                currentCgpa,
                projectedCgpa,
                cgpaDelta,
                "CA$"
        );
    }
}
