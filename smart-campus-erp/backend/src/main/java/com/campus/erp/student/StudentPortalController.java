package com.campus.erp.student;

import com.campus.erp.academic.intervention.AcademicIntervention;
import com.campus.erp.academic.intervention.AcademicInterventionRepository;
import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.UserRole;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.course.CourseDTO;
import com.campus.erp.enrollment.Enrollment;
import com.campus.erp.enrollment.EnrollmentRepository;
import com.campus.erp.exam.GpaSimulationDTO;
import com.campus.erp.exam.GpaSimulationService;
import com.campus.erp.section.SectionRepository;
import com.campus.erp.timetable.TimetableEntryDTO;
import com.campus.erp.timetable.TimetableEntryRepository;
import com.campus.erp.timetable.TimetableEntryStatus;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/student")
@PreAuthorize("hasAnyRole('STUDENT', 'ADMIN', 'PRINCIPAL')")
@org.springframework.transaction.annotation.Transactional(readOnly = true)
public class StudentPortalController {

    private final StudentIntelligenceService intelligenceService;
    private final GpaSimulationService simulationService;
    private final AuthorizationService authService;
    private final StudentRepository studentRepo;
    private final com.campus.erp.exam.ResultPublicationService publicationService;
    private final AcademicInterventionRepository interventionRepo;
    private final StudentAiAssistantService aiAssistantService;
    private final EnrollmentRepository enrollmentRepo;
    private final AcademicTermRepository termRepo;
    private final SectionRepository sectionRepo;
    private final TimetableEntryRepository timetableEntryRepo;

    public StudentPortalController(
            StudentIntelligenceService intelligenceService,
            GpaSimulationService simulationService,
            AuthorizationService authService,
            StudentRepository studentRepo,
            com.campus.erp.exam.ResultPublicationService publicationService,
            AcademicInterventionRepository interventionRepo,
            StudentAiAssistantService aiAssistantService,
            EnrollmentRepository enrollmentRepo,
            AcademicTermRepository termRepo,
            SectionRepository sectionRepo,
            TimetableEntryRepository timetableEntryRepo
    ) {
        this.intelligenceService = intelligenceService;
        this.simulationService = simulationService;
        this.authService = authService;
        this.studentRepo = studentRepo;
        this.publicationService = publicationService;
        this.interventionRepo = interventionRepo;
        this.aiAssistantService = aiAssistantService;
        this.enrollmentRepo = enrollmentRepo;
        this.termRepo = termRepo;
        this.sectionRepo = sectionRepo;
        this.timetableEntryRepo = timetableEntryRepo;
    }

    private UUID resolveTargetStudentId(UUID requestedStudentId) {
        if (authService.getCurrentUserRole() == UserRole.STUDENT) {
            return authService.resolveStudentScope(requestedStudentId);
        }
        if (requestedStudentId != null) {
            return requestedStudentId;
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "studentId is required for staff requests");
    }

    @GetMapping("/dashboard")
    public ResponseEntity<StudentIntelligenceDTO.StudentDashboardOverviewDTO> getDashboard(
            @RequestParam(required = false) UUID studentId
    ) {
        UUID targetStudentId = resolveTargetStudentId(studentId);
        UUID currentUserId = authService.getCurrentUserId();
        return ResponseEntity.ok(intelligenceService.getDashboardOverview(targetStudentId, currentUserId));
    }

    @GetMapping("/results")
    public ResponseEntity<com.campus.erp.exam.StudentTranscriptDTO> getResults(
            @RequestParam(required = false) UUID studentId
    ) {
        UUID targetStudentId = resolveTargetStudentId(studentId);
        return ResponseEntity.ok(publicationService.getStudentTranscript(targetStudentId));
    }

    @GetMapping("/intelligence")
    public ResponseEntity<StudentIntelligenceDTO.StudentIntelligenceSummaryDTO> getIntelligence(
            @RequestParam(required = false) UUID studentId
    ) {
        UUID targetStudentId = resolveTargetStudentId(studentId);
        return ResponseEntity.ok(intelligenceService.getIntelligenceSummary(targetStudentId));
    }

    @GetMapping({"/credits", "/progress"})
    public ResponseEntity<StudentIntelligenceDTO.CreditCompletionTrackerDTO> getCreditCompletion(
            @RequestParam(required = false) UUID studentId
    ) {
        UUID targetStudentId = resolveTargetStudentId(studentId);
        return ResponseEntity.ok(intelligenceService.getCreditCompletion(targetStudentId));
    }

    @GetMapping("/backlogs")
    public ResponseEntity<List<StudentIntelligenceDTO.BacklogItemDTO>> getBacklogPlan(
            @RequestParam(required = false) UUID studentId
    ) {
        UUID targetStudentId = resolveTargetStudentId(studentId);
        return ResponseEntity.ok(intelligenceService.getBacklogPlan(targetStudentId));
    }

    @GetMapping({"/attendance/benchmark", "/attendance/benchmarks"})
    public ResponseEntity<StudentIntelligenceDTO.AttendanceBenchmarkDTO> getAttendanceBenchmark(
            @RequestParam(required = false) UUID studentId
    ) {
        UUID targetStudentId = resolveTargetStudentId(studentId);
        return ResponseEntity.ok(intelligenceService.getAttendanceBenchmark(targetStudentId));
    }

    @GetMapping({"/cgpa/benchmark", "/results/benchmarks"})
    public ResponseEntity<StudentIntelligenceDTO.CgpaBenchmarkDTO> getCgpaBenchmark(
            @RequestParam(required = false) UUID studentId
    ) {
        UUID targetStudentId = resolveTargetStudentId(studentId);
        return ResponseEntity.ok(intelligenceService.getCgpaBenchmark(targetStudentId));
    }

    @GetMapping({"/attendance", "/attendance/breakdown"})
    public ResponseEntity<Map<String, Object>> getAttendanceBreakdown(
            @RequestParam(required = false) UUID studentId
    ) {
        UUID targetStudentId = resolveTargetStudentId(studentId);
        Student student = studentRepo.findById(targetStudentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + targetStudentId));
        Double overall = student.getAttendancePercentage();
        double threshold = intelligenceService.getMinimumAttendanceThreshold();
        List<StudentIntelligenceDTO.CourseAttendanceMarginDTO> margins = intelligenceService.getCourseAttendanceMargins(targetStudentId);
        String status = overall == null ? "UNAVAILABLE" : (overall >= threshold + 5.0 ? "SAFE" : (overall >= threshold ? "BORDERLINE" : "CRITICAL"));
        Map<String, Object> resp = new HashMap<>();
        resp.put("overallAttendance", overall);
        resp.put("minimumThreshold", threshold);
        resp.put("status", status);
        resp.put("courseMargins", margins);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/attendance/margins")
    public ResponseEntity<List<StudentIntelligenceDTO.CourseAttendanceMarginDTO>> getAttendanceMargins(
            @RequestParam(required = false) UUID studentId
    ) {
        UUID targetStudentId = resolveTargetStudentId(studentId);
        return ResponseEntity.ok(intelligenceService.getCourseAttendanceMargins(targetStudentId));
    }

    @GetMapping("/attendance/recovery")
    public ResponseEntity<StudentIntelligenceDTO.AttendanceRecoveryResultDTO> calculateRecovery(
            @RequestParam(required = false) UUID studentId,
            @RequestParam(required = false) Double targetPercentage
    ) {
        UUID targetStudentId = resolveTargetStudentId(studentId);
        return ResponseEntity.ok(intelligenceService.calculateAttendanceRecovery(targetStudentId, targetPercentage));
    }

    @GetMapping({"/cgpa-simulation/options", "/academic/simulation-options"})
    public ResponseEntity<List<GpaSimulationDTO.CourseSimulationOption>> getSimulationOptions(
            @RequestParam(required = false) UUID studentId
    ) {
        UUID targetStudentId = resolveTargetStudentId(studentId);
        return ResponseEntity.ok(simulationService.getActiveCourseOptions(targetStudentId));
    }

    @PostMapping({"/academic/simulate-gpa", "/cgpa-simulation/simulate"})
    public ResponseEntity<GpaSimulationDTO.GpaSimulationResponse> simulateSemesterGpa(
            @RequestParam(required = false) UUID studentId,
            @Valid @RequestBody GpaSimulationDTO.GpaSimulationRequest request
    ) {
        UUID targetStudentId = resolveTargetStudentId(studentId);
        return ResponseEntity.ok(simulationService.simulateSemesterGpa(targetStudentId, request));
    }

    @PostMapping("/academic/simulate-improvement")
    public ResponseEntity<GpaSimulationDTO.GradeImprovementResponse> simulateGradeImprovement(
            @RequestParam(required = false) UUID studentId,
            @Valid @RequestBody GpaSimulationDTO.GradeImprovementRequest request
    ) {
        UUID targetStudentId = resolveTargetStudentId(studentId);
        return ResponseEntity.ok(simulationService.simulateGradeImprovement(targetStudentId, request));
    }

    @GetMapping({"/risk", "/intelligence/risk"})
    public ResponseEntity<StudentAiAssistantService.ExplainableRiskResponse> getRisk(
            @RequestParam(required = false) UUID studentId
    ) {
        UUID targetStudentId = resolveTargetStudentId(studentId);
        return ResponseEntity.ok(aiAssistantService.explainAcademicRisk(targetStudentId));
    }

    @GetMapping({"/career", "/placement"})
    public ResponseEntity<StudentIntelligenceDTO.PlacementReadinessPercentileDTO> getCareer(
            @RequestParam(required = false) UUID studentId
    ) {
        UUID targetStudentId = resolveTargetStudentId(studentId);
        return ResponseEntity.ok(intelligenceService.getPlacementReadiness(targetStudentId));
    }

    @GetMapping({"/interventions", "/support"})
    public ResponseEntity<List<Map<String, Object>>> getInterventions(
            @RequestParam(required = false) UUID studentId
    ) {
        UUID targetStudentId = resolveTargetStudentId(studentId);
        List<AcademicIntervention> list = interventionRepo.findByStudentIdOrderByCreatedAtDesc(targetStudentId);
        List<Map<String, Object>> result = list.stream().map(i -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", i.getId());
            m.put("title", i.getTitle() != null ? i.getTitle() : i.getInterventionType().name());
            m.put("interventionType", i.getInterventionType().name());
            m.put("notes", i.getResolutionNotes() != null ? i.getResolutionNotes() : i.getDescription());
            m.put("facultyName", i.getAssignedFaculty() != null ? i.getAssignedFaculty().getFullName() : null);
            m.put("status", i.getStatus().name());
            m.put("dueDate", i.getDueDate());
            return m;
        }).toList();
        return ResponseEntity.ok(result);
    }

    @GetMapping({"/interventions/outcomes", "/support/outcomes"})
    public ResponseEntity<StudentIntelligenceDTO.InterventionOutcomeStatsDTO> getInterventionOutcomes(
            @RequestParam(required = false) UUID studentId
    ) {
        UUID targetStudentId = resolveTargetStudentId(studentId);
        return ResponseEntity.ok(intelligenceService.getInterventionOutcomeStats(targetStudentId));
    }

    @GetMapping("/profile")
    public ResponseEntity<StudentDTO> getProfile(
            @RequestParam(required = false) UUID studentId
    ) {
        UUID targetStudentId = resolveTargetStudentId(studentId);
        Student student = studentRepo.findById(targetStudentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + targetStudentId));
        return ResponseEntity.ok(StudentDTO.from(student));
    }

    @GetMapping("/study-slots")
    public ResponseEntity<List<StudentIntelligenceDTO.StudySlotSuggestionDTO>> getStudySlots(
            @RequestParam(required = false) UUID studentId
    ) {
        UUID targetStudentId = resolveTargetStudentId(studentId);
        return ResponseEntity.ok(intelligenceService.getStudySuggestions(targetStudentId));
    }

    @GetMapping("/documents")
    public ResponseEntity<List<StudentIntelligenceDTO.DocumentExpiryItemDTO>> getDocuments(
            @RequestParam(required = false) UUID studentId
    ) {
        UUID targetStudentId = resolveTargetStudentId(studentId);
        return ResponseEntity.ok(intelligenceService.getDocumentExpiries(targetStudentId));
    }

    @GetMapping("/fees")
    public ResponseEntity<StudentIntelligenceDTO.FeeDueCountdownDTO> getFees(
            @RequestParam(required = false) UUID studentId
    ) {
        UUID targetStudentId = resolveTargetStudentId(studentId);
        return ResponseEntity.ok(intelligenceService.getFeeStatus(targetStudentId));
    }

    @GetMapping("/courses")
    public ResponseEntity<List<CourseDTO>> getSemesterCourses(
            @RequestParam(required = false) UUID studentId
    ) {
        UUID targetStudentId = resolveTargetStudentId(studentId);
        AcademicTerm activeTerm = getActiveTerm();
        if (activeTerm == null) return ResponseEntity.ok(List.of());

        List<CourseDTO> courses = enrollmentRepo
                .findByStudentIdAndAcademicTermIdAndStatus(targetStudentId, activeTerm.getId(), Enrollment.EnrollmentStatus.ENROLLED)
                .stream()
                .map(Enrollment::getCourse)
                .filter(java.util.Objects::nonNull)
                .map(CourseDTO::from)
                .toList();
        return ResponseEntity.ok(courses);
    }

    @GetMapping("/timetable")
    public ResponseEntity<List<TimetableEntryDTO>> getStudentTimetable(
            @RequestParam(required = false) UUID studentId
    ) {
        UUID targetStudentId = resolveTargetStudentId(studentId);
        Student student = studentRepo.findById(targetStudentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + targetStudentId));
        AcademicTerm activeTerm = getActiveTerm();
        if (activeTerm == null || student.getSection() == null || student.getSection().isBlank()) {
            return ResponseEntity.ok(List.of());
        }

        List<TimetableEntryDTO> schedule = enrollmentRepo
                .findByStudentIdAndAcademicTermIdAndStatus(targetStudentId, activeTerm.getId(), Enrollment.EnrollmentStatus.ENROLLED)
                .stream()
                .map(enrollment -> sectionRepo.findByCourseIdAndSectionNameAndAcademicTermId(
                        enrollment.getCourse().getId(), student.getSection(), activeTerm.getId()))
                .flatMap(java.util.Optional::stream)
                .flatMap(section -> timetableEntryRepo.findBySectionAndTermWithDetails(
                        section.getId(), activeTerm.getId(), TimetableEntryStatus.ACTIVE).stream())
                .map(TimetableEntryDTO::fromEntity)
                .toList();
        return ResponseEntity.ok(schedule);
    }

    private AcademicTerm getActiveTerm() {
        return termRepo.findByActive(true).stream().findFirst().orElse(null);
    }
}
