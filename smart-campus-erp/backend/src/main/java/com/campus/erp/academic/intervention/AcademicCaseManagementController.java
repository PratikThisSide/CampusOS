package com.campus.erp.academic.intervention;

import com.campus.erp.academic.intervention.dto.*;
import com.campus.erp.academic.intervention.service.AcademicCaseManagementService;
import com.campus.erp.academic.intervention.service.AcademicInterventionAiRecommendationService;
import com.campus.erp.academic.intervention.service.InterventionAnalyticsService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/academic-cases")
public class AcademicCaseManagementController {

    private final AcademicCaseManagementService caseManagementService;
    private final InterventionAnalyticsService analyticsService;

    public AcademicCaseManagementController(
            AcademicCaseManagementService caseManagementService,
            InterventionAnalyticsService analyticsService
    ) {
        this.caseManagementService = caseManagementService;
        this.analyticsService = analyticsService;
    }

    /**
     * Get paginated and filtered academic cases with role-scoped security.
     */
    @GetMapping
    public ResponseEntity<Page<AcademicCaseDTO>> getFilteredCases(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) UUID studentId,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) InterventionStatus status,
            @RequestParam(required = false) InterventionPriority priority,
            @RequestParam(required = false) InterventionType type,
            @RequestParam(required = false) InterventionHealth health,
            @RequestParam(required = false) UUID facultyId,
            @RequestParam(required = false) Boolean isRecurring,
            @RequestParam(required = false) Boolean recurringOnly,
            @RequestParam(defaultValue = "false") boolean overdueOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 50));
        Boolean recurringFilter = recurringOnly != null ? recurringOnly : isRecurring;
        Page<AcademicCaseDTO> result = caseManagementService.getFilteredCases(
                search, studentId, departmentId, status, priority, type, health, facultyId, recurringFilter, overdueOnly, pageable
        );
        return ResponseEntity.ok(result);
    }

    /**
     * Get unified closed-loop case detail view with role-scoped note visibility.
     */
    @GetMapping("/{id}")
    public ResponseEntity<AcademicCaseDetailDTO> getCaseDetail(@PathVariable UUID id) {
        return ResponseEntity.ok(caseManagementService.getCaseDetail(id));
    }

    /**
     * Get deterministically ranked eligible faculty candidates for assignment.
     */
    @GetMapping("/{id}/candidates")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY')")
    public ResponseEntity<List<FacultyCandidateDTO>> getCandidates(@PathVariable UUID id) {
        return ResponseEntity.ok(caseManagementService.getRankedFacultyCandidates(id));
    }

    /**
     * Recommend faculty assignment using AI advisor with deterministic fallback.
     */
    @RequestMapping(value = "/{id}/recommend-assign", method = {RequestMethod.GET, RequestMethod.POST})
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD')")
    public ResponseEntity<AcademicInterventionAiRecommendationService.AssignmentRecommendationResult> recommendFaculty(
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(caseManagementService.recommendFacultyAssignment(id));
    }

    /**
     * Reopen a closed/resolved case as a new linked follow-up intervention.
     */
    @PostMapping("/{id}/reopen")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY')")
    public ResponseEntity<AcademicCaseDTO> reopenCase(
            @PathVariable UUID id,
            @Valid @RequestBody ReopenInterventionRequest request
    ) {
        return ResponseEntity.ok(caseManagementService.reopenCase(id, request));
    }

    /**
     * Get detailed 6-factor before/after effectiveness analysis.
     */
    @GetMapping("/{id}/effectiveness")
    public ResponseEntity<List<FactorEffectivenessDTO>> getEffectiveness(@PathVariable UUID id) {
        return ResponseEntity.ok(caseManagementService.getFactorEffectiveness(id));
    }

    /**
     * Generate or fetch fact-grounded AI case summary and next step guidance.
     */
    @RequestMapping(value = "/{id}/ai-summary", method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<AiCaseSummaryDTO> getAiSummary(@PathVariable UUID id) {
        return ResponseEntity.ok(caseManagementService.getAiSummary(id));
    }

    /**
     * Add a case note with explicit student visibility or internal restriction.
     */
    @PostMapping("/{id}/notes")
    public ResponseEntity<AcademicCaseDTO> addCaseNote(
            @PathVariable UUID id,
            @Valid @RequestBody CaseNoteRequest request
    ) {
        return ResponseEntity.ok(caseManagementService.addCaseNote(id, request));
    }

    /**
     * Institutional case analytics (HOD/Admin/Principal).
     */
    @GetMapping("/analytics")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD')")
    public ResponseEntity<InterventionAnalyticsDTO> getAnalytics() {
        return ResponseEntity.ok(analyticsService.getAnalytics());
    }

    /**
     * Faculty workload balancing dashboard metrics.
     */
    @GetMapping("/workload")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD')")
    public ResponseEntity<List<FacultyWorkloadDTO>> getFacultyWorkloads() {
        return ResponseEntity.ok(analyticsService.getFacultyWorkloads());
    }
}
