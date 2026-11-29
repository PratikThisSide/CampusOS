package com.campus.erp.academic.intervention;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

import com.campus.erp.academic.intervention.policy.InterventionEscalationPolicy;
import com.campus.erp.academic.intervention.policy.InterventionEscalationPolicyService;
import com.campus.erp.academic.intervention.scheduler.InterventionEscalationScheduler;

@RestController
@RequestMapping("/api/v1/academic-interventions")
public class AcademicInterventionController {

    private final AcademicInterventionService interventionService;
    private final InterventionEscalationScheduler escalationScheduler;
    private final InterventionEscalationPolicyService policyService;
    private final com.campus.erp.auth.AuthorizationService authService;

    public AcademicInterventionController(
            AcademicInterventionService interventionService,
            InterventionEscalationScheduler escalationScheduler,
            InterventionEscalationPolicyService policyService,
            com.campus.erp.auth.AuthorizationService authService
    ) {
        this.interventionService = interventionService;
        this.escalationScheduler = escalationScheduler;
        this.policyService = policyService;
        this.authService = authService;
    }

    /**
     * Get deterministic intervention recommendations for a student based on their latest risk assessment.
     */
    @GetMapping("/recommend/{studentId}")
    public ResponseEntity<List<InterventionRecommendationDTO>> getRecommendations(
            @PathVariable UUID studentId
    ) {
        authService.checkStudentAccess(studentId);
        return ResponseEntity.ok(interventionService.getRecommendations(studentId));
    }

    /**
     * Create a new academic intervention. Prohibits duplicate active interventions of same type.
     */
    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY')")
    public ResponseEntity<AcademicInterventionDTO> createIntervention(
            @Valid @RequestBody CreateInterventionRequest request
    ) {
        AcademicInterventionDTO created = interventionService.createIntervention(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Get an intervention by ID with scope validation.
     */
    @GetMapping("/{id}")
    public ResponseEntity<AcademicInterventionDTO> getInterventionById(
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(interventionService.getInterventionById(id));
    }

    /**
     * Get all interventions for a student. Enforces student self-access isolation.
     */
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<AcademicInterventionDTO>> getStudentInterventions(
            @PathVariable UUID studentId
    ) {
        return ResponseEntity.ok(interventionService.getStudentInterventions(studentId));
    }

    /**
     * Paginated and filtered intervention query.
     */
    @GetMapping
    public ResponseEntity<Page<AcademicInterventionDTO>> getFilteredInterventions(
            @RequestParam(required = false) UUID studentId,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) InterventionStatus status,
            @RequestParam(required = false) InterventionPriority priority,
            @RequestParam(required = false) InterventionType type,
            @RequestParam(required = false) UUID facultyId,
            @RequestParam(defaultValue = "false") boolean overdueOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 50));
        Page<AcademicInterventionDTO> result = interventionService.getFilteredInterventions(
                studentId, departmentId, status, priority, type, facultyId, overdueOnly, pageable
        );
        return ResponseEntity.ok(result);
    }

    /**
     * Get dashboard summary metrics for interventions.
     */
    @GetMapping("/summary")
    public ResponseEntity<InterventionSummaryDTO> getInterventionSummary() {
        return ResponseEntity.ok(interventionService.getInterventionSummary());
    }

    /**
     * Retrieve audit history events for an intervention.
     */
    @GetMapping("/{id}/events")
    public ResponseEntity<List<InterventionEventDTO>> getInterventionEvents(
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(interventionService.getInterventionAuditHistory(id));
    }

    /**
     * Assign intervention to faculty.
     */
    @PostMapping("/{id}/assign")
    public ResponseEntity<AcademicInterventionDTO> assignIntervention(
            @PathVariable UUID id,
            @Valid @RequestBody AssignInterventionRequest request
    ) {
        return ResponseEntity.ok(interventionService.assignIntervention(id, request));
    }

    /**
     * Student or mentor acknowledges an assigned intervention.
     */
    @PostMapping("/{id}/acknowledge")
    public ResponseEntity<AcademicInterventionDTO> acknowledgeIntervention(
            @PathVariable UUID id,
            @RequestBody(required = false) InterventionActionRequest request
    ) {
        String notes = request != null ? request.getNotes() : null;
        return ResponseEntity.ok(interventionService.acknowledgeIntervention(id, notes));
    }

    /**
     * Start the intervention (moves to IN_PROGRESS).
     */
    @PostMapping("/{id}/start")
    public ResponseEntity<AcademicInterventionDTO> startIntervention(
            @PathVariable UUID id,
            @RequestBody(required = false) InterventionActionRequest request
    ) {
        String notes = request != null ? request.getNotes() : null;
        return ResponseEntity.ok(interventionService.startIntervention(id, notes));
    }

    /**
     * Add progress notes to an active intervention.
     */
    @PostMapping("/{id}/progress")
    public ResponseEntity<AcademicInterventionDTO> addProgress(
            @PathVariable UUID id,
            @RequestBody InterventionActionRequest request
    ) {
        String notes = request != null ? request.getNotes() : "";
        return ResponseEntity.ok(interventionService.addProgress(id, notes));
    }

    /**
     * Complete an intervention.
     */
    @PostMapping("/{id}/complete")
    public ResponseEntity<AcademicInterventionDTO> completeIntervention(
            @PathVariable UUID id,
            @RequestBody(required = false) InterventionActionRequest request
    ) {
        String resolutionNotes = request != null ? request.getNotes() : null;
        return ResponseEntity.ok(interventionService.completeIntervention(id, resolutionNotes));
    }

    /**
     * Escalate an intervention to higher authority.
     */
    @PostMapping("/{id}/escalate")
    public ResponseEntity<AcademicInterventionDTO> escalateIntervention(
            @PathVariable UUID id,
            @RequestBody InterventionActionRequest request
    ) {
        String reason = request != null && request.getReason() != null ? request.getReason() : (request != null ? request.getNotes() : "Escalated for administrative review");
        return ResponseEntity.ok(interventionService.escalateIntervention(id, reason));
    }

    /**
     * Reassess intervention against a newer academic risk assessment.
     */
    @PostMapping("/{id}/reassess")
    public ResponseEntity<AcademicInterventionDTO> reassessIntervention(
            @PathVariable UUID id,
            @RequestBody(required = false) InterventionActionRequest request
    ) {
        UUID reassessmentId = request != null ? request.getReassessmentId() : null;
        String notes = request != null ? request.getNotes() : null;
        return ResponseEntity.ok(interventionService.reassessIntervention(id, reassessmentId, notes));
    }

    /**
     * Mark an intervention as RESOLVED (terminal state).
     */
    @PostMapping("/{id}/resolve")
    public ResponseEntity<AcademicInterventionDTO> resolveIntervention(
            @PathVariable UUID id,
            @RequestBody(required = false) InterventionActionRequest request
    ) {
        String notes = request != null ? request.getNotes() : null;
        return ResponseEntity.ok(interventionService.resolveIntervention(id, notes));
    }

    /**
     * Cancel an intervention (terminal state).
     */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<AcademicInterventionDTO> cancelIntervention(
            @PathVariable UUID id,
            @RequestBody(required = false) InterventionActionRequest request
    ) {
        String reason = request != null && request.getReason() != null ? request.getReason() : "Cancelled by administrator";
        return ResponseEntity.ok(interventionService.cancelIntervention(id, reason));
    }

    /**
     * Trigger background escalation & overdue automation on demand (ADMIN/PRINCIPAL only).
     */
    @PostMapping("/scheduler/trigger")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL')")
    public ResponseEntity<InterventionEscalationScheduler.AutomationRunResult> triggerScheduler() {
        return ResponseEntity.ok(escalationScheduler.runAllAutomation());
    }

    /**
     * Get the active intervention escalation policy.
     */
    @GetMapping("/policy")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD')")
    public ResponseEntity<InterventionEscalationPolicy> getActivePolicy() {
        return ResponseEntity.ok(policyService.getActivePolicy());
    }

    /**
     * Get all versioned escalation policies.
     */
    @GetMapping("/policies")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL')")
    public ResponseEntity<List<InterventionEscalationPolicy>> getAllPolicies() {
        return ResponseEntity.ok(policyService.getAllPolicies());
    }

    /**
     * Activate a specific policy version.
     */
    @PostMapping("/policies/{version}/activate")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL')")
    public ResponseEntity<InterventionEscalationPolicy> activatePolicy(@PathVariable String version) {
        return ResponseEntity.ok(policyService.activatePolicy(version));
    }
}
