package com.campus.erp.academic.risk;

import com.campus.erp.auth.AcademicScopeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/academic-risk")
public class AcademicRiskController {

    private final AcademicRiskAssessmentService riskService;
    private final AcademicScopeService scopeService;

    public AcademicRiskController(
            AcademicRiskAssessmentService riskService,
            AcademicScopeService scopeService
    ) {
        this.riskService = riskService;
        this.scopeService = scopeService;
    }

    /**
     * Calculate and snapshot academic risk for a student.
     */
    @PostMapping("/calculate")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY')")
    public ResponseEntity<AcademicRiskAssessmentDTO> calculateStudentRisk(
            @RequestParam UUID studentId,
            @RequestParam(required = false) UUID termId
    ) {
        scopeService.checkStudentAccess(studentId);
        AcademicRiskAssessmentDTO dto = riskService.calculateStudentRisk(studentId, termId);
        return ResponseEntity.ok(dto);
    }

    /**
     * Retrieve the latest risk assessment for a student.
     */
    @GetMapping("/student/{studentId}/latest")
    public ResponseEntity<AcademicRiskAssessmentDTO> getLatestStudentRisk(
            @PathVariable UUID studentId
    ) {
        scopeService.checkStudentAccess(studentId);
        return riskService.getLatestStudentRisk(studentId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    /**
     * Retrieve historical risk assessments for a student.
     */
    @GetMapping("/student/{studentId}/history")
    public ResponseEntity<Page<AcademicRiskAssessmentDTO>> getStudentRiskHistory(
            @PathVariable UUID studentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        scopeService.checkStudentAccess(studentId);
        Pageable pageable = PageRequest.of(page, Math.min(size, 50));
        Page<AcademicRiskAssessmentDTO> history = riskService.getStudentRiskHistory(studentId, pageable);
        return ResponseEntity.ok(history);
    }

    /**
     * Retrieve specific assessment details by assessment ID.
     */
    @GetMapping("/assessments/{assessmentId}")
    public ResponseEntity<AcademicRiskAssessmentDTO> getAssessmentById(
            @PathVariable UUID assessmentId
    ) {
        AcademicRiskAssessmentDTO dto = riskService.getAssessmentById(assessmentId);
        scopeService.checkStudentAccess(dto.getStudentId());
        return ResponseEntity.ok(dto);
    }

    /**
     * Retrieve aggregate summary of academic risk within user's scope.
     */
    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY')")
    public ResponseEntity<AcademicRiskSummaryDTO> getRiskSummary() {
        AcademicRiskSummaryDTO summary = riskService.getRiskSummary();
        return ResponseEntity.ok(summary);
    }

    /**
     * Retrieve scoped students with risk assessments.
     */
    @GetMapping("/students")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY')")
    public ResponseEntity<Page<AcademicRiskAssessmentDTO>> getScopedStudents(
            @RequestParam(required = false) RiskLevel riskLevel,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100));
        Page<AcademicRiskAssessmentDTO> students = riskService.getScopedStudentRisks(riskLevel, departmentId, pageable);
        return ResponseEntity.ok(students);
    }

    /**
     * Retrieve active academic risk policy.
     */
    @GetMapping("/policy/active")
    public ResponseEntity<RiskPolicyDTO> getActivePolicy() {
        RiskPolicyDTO policy = riskService.getActivePolicy();
        return ResponseEntity.ok(policy);
    }
}
