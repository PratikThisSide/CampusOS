package com.campus.erp.exam;

import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/results/workflow")
public class AcademicResultsWorkflowController {

    private final ResultWorkflowService workflowService;
    private final AcademicAnomalyRepository anomalyRepo;
    private final AcademicProgressionService progressionService;
    private final TranscriptVersioningService transcriptService;
    private final AcademicPerformanceAiService performanceAiService;
    private final StudentRepository studentRepo;
    private final AuthorizationService authService;
    private final UserRepository userRepo;
    private final com.campus.erp.auth.AcademicScopeService academicScopeService;

    public AcademicResultsWorkflowController(
            ResultWorkflowService workflowService,
            AcademicAnomalyRepository anomalyRepo,
            AcademicProgressionService progressionService,
            TranscriptVersioningService transcriptService,
            AcademicPerformanceAiService performanceAiService,
            StudentRepository studentRepo,
            AuthorizationService authService,
            UserRepository userRepo,
            com.campus.erp.auth.AcademicScopeService academicScopeService
    ) {
        this.workflowService = workflowService;
        this.anomalyRepo = anomalyRepo;
        this.progressionService = progressionService;
        this.transcriptService = transcriptService;
        this.performanceAiService = performanceAiService;
        this.studentRepo = studentRepo;
        this.authService = authService;
        this.userRepo = userRepo;
        this.academicScopeService = academicScopeService;
    }

    @PostMapping("/action")
    @PreAuthorize("hasAnyRole('FACULTY', 'HOD', 'ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ExamDTO> executeAction(@Valid @RequestBody ResultWorkflowActionRequest request) {
        ExamDTO dto = workflowService.executeWorkflowAction(request);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/anomalies")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL')")
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public ResponseEntity<List<AcademicAnomalyDTO>> getAnomalies(
            @RequestParam(required = false) UUID examId,
            @RequestParam(required = false) UUID courseId,
            @RequestParam(required = false) AcademicAnomaly.AnomalyStatus status
    ) {
        List<AcademicAnomaly> list;
        if (examId != null) {
            list = anomalyRepo.findByExamId(examId);
        } else if (courseId != null) {
            list = anomalyRepo.findByCourseId(courseId);
        } else if (status != null) {
            list = anomalyRepo.findByStatusWithDetails(status);
        } else {
            list = anomalyRepo.findAllWithDetails();
        }
        return ResponseEntity.ok(list.stream().map(AcademicAnomalyDTO::fromEntity).toList());
    }

    @PostMapping("/anomalies/{id}/resolve")
    @PreAuthorize("hasAnyRole('HOD', 'ADMIN', 'PRINCIPAL')")
    @org.springframework.transaction.annotation.Transactional
    public ResponseEntity<AcademicAnomalyDTO> resolveAnomaly(
            @PathVariable UUID id,
            @RequestParam(required = false) String notes
    ) {
        AcademicAnomaly anomaly = anomalyRepo.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Academic anomaly not found: " + id));
        if (anomaly.getCourse() == null) {
            throw new AccessDeniedException("Access denied: anomaly has no verifiable course scope");
        }
        academicScopeService.checkCourseAccess(anomaly.getCourse().getId());

        User currentUser = null;
        try {
            currentUser = userRepo.findById(authService.getCurrentUserId()).orElse(null);
        } catch (Exception ignored) {}

        anomaly.setStatus(AcademicAnomaly.AnomalyStatus.RESOLVED);
        anomaly.setResolvedBy(currentUser);
        anomaly.setResolutionNotes(notes != null ? notes : "Resolved following administrative verification.");

        AcademicAnomaly saved = anomalyRepo.save(anomaly);
        return ResponseEntity.ok(AcademicAnomalyDTO.fromEntity(saved));
    }

    @GetMapping("/progression/{studentId}")
    public ResponseEntity<List<AcademicProgressionDTO>> getProgression(@PathVariable UUID studentId) {
        enforceStudentObjectIsolation(studentId);
        return ResponseEntity.ok(progressionService.getStudentProgressionHistory(studentId));
    }

    @PostMapping("/progression/evaluate")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL')")
    public ResponseEntity<AcademicProgressionDTO> evaluateProgression(
            @RequestParam UUID studentId,
            @RequestParam UUID academicTermId
    ) {
        academicScopeService.checkStudentAccess(studentId);
        AcademicProgressionDTO dto = progressionService.evaluateAndPersistProgression(studentId, academicTermId);
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/transcripts/generate")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL')")
    public ResponseEntity<TranscriptVersionDTO> generateTranscript(
            @RequestParam UUID studentId,
            @RequestParam(required = false) String reason
    ) {
        academicScopeService.checkStudentAccess(studentId);
        User user = null;
        try {
            user = userRepo.findById(authService.getCurrentUserId()).orElse(null);
        } catch (Exception ignored) {}
        TranscriptVersionDTO dto = transcriptService.generateOfficialTranscript(studentId, user, reason);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/transcripts/versions/{studentId}")
    public ResponseEntity<List<TranscriptVersionDTO>> getTranscriptVersions(@PathVariable UUID studentId) {
        enforceStudentObjectIsolation(studentId);
        return ResponseEntity.ok(transcriptService.getStudentTranscriptVersions(studentId));
    }

    @GetMapping("/student/{studentId}/insights")
    public ResponseEntity<AcademicPerformanceAiService.StudentAcademicInsightDTO> getStudentAcademicInsights(
            @PathVariable UUID studentId
    ) {
        enforceStudentObjectIsolation(studentId);

        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));

        Optional<AcademicProgressionDTO> latestOpt = progressionService.getLatestStudentProgression(studentId);

        int semester = student.getSemester() != null ? student.getSemester() : 1;
        double sgpa = 7.0;
        double cgpa = latestOpt.map(AcademicProgressionDTO::cumulativeCgpa).orElse(7.0);
        int backlogs = latestOpt.map(AcademicProgressionDTO::activeBacklogsCount).orElse(0);
        int credits = latestOpt.map(AcademicProgressionDTO::totalEarnedCredits).orElse(20);

        AcademicPerformanceAiService.StudentAcademicInsightDTO insights =
                performanceAiService.analyzeStudentPerformance(semester, sgpa, cgpa, backlogs, credits, "NORMAL");

        return ResponseEntity.ok(insights);
    }

    private void enforceStudentObjectIsolation(UUID requestedStudentId) {
        academicScopeService.checkStudentAccess(requestedStudentId);
    }
}
