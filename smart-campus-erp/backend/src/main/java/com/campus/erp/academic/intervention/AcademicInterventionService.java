package com.campus.erp.academic.intervention;

import com.campus.erp.academic.risk.AcademicRiskAssessment;
import com.campus.erp.academic.risk.AcademicRiskAssessmentRepository;
import com.campus.erp.academic.risk.RiskFactorEvidence;
import com.campus.erp.academic.risk.RiskLevel;
import com.campus.erp.auth.*;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@Transactional
public class AcademicInterventionService {

    private final AcademicInterventionRepository interventionRepository;
    private final InterventionEventRepository eventRepository;
    private final AcademicRiskAssessmentRepository riskAssessmentRepository;
    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;
    private final UserRepository userRepository;
    private final AcademicScopeService scopeService;
    private final AuthorizationService authService;
    private final org.springframework.context.ApplicationEventPublisher eventPublisher;

    private static final Set<InterventionStatus> TERMINAL_STATUSES = Set.of(
            InterventionStatus.RESOLVED,
            InterventionStatus.CANCELLED
    );

    public AcademicInterventionService(
            AcademicInterventionRepository interventionRepository,
            InterventionEventRepository eventRepository,
            AcademicRiskAssessmentRepository riskAssessmentRepository,
            StudentRepository studentRepository,
            FacultyRepository facultyRepository,
            UserRepository userRepository,
            AcademicScopeService scopeService,
            AuthorizationService authService,
            org.springframework.context.ApplicationEventPublisher eventPublisher
    ) {
        this.interventionRepository = interventionRepository;
        this.eventRepository = eventRepository;
        this.riskAssessmentRepository = riskAssessmentRepository;
        this.studentRepository = studentRepository;
        this.facultyRepository = facultyRepository;
        this.userRepository = userRepository;
        this.scopeService = scopeService;
        this.authService = authService;
        this.eventPublisher = eventPublisher;
    }

    // =========================================================================
    // 1. RECOMMENDATION RULES (Deterministic, 0 AI)
    // =========================================================================

    @Transactional(readOnly = true)
    public List<InterventionRecommendationDTO> getRecommendations(UUID studentId) {
        scopeService.checkStudentAccess(studentId);
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + studentId));

        AcademicRiskAssessment assessment = riskAssessmentRepository.findFirstByStudentIdOrderByAssessedAtDesc(studentId)
                .orElse(null);

        if (assessment == null) {
            return Collections.emptyList();
        }

        List<AcademicIntervention> activeInterventions = interventionRepository.findActiveByStudentId(studentId, TERMINAL_STATUSES);
        Map<InterventionType, AcademicIntervention> activeMap = new EnumMap<>(InterventionType.class);
        for (AcademicIntervention ai : activeInterventions) {
            activeMap.put(ai.getInterventionType(), ai);
        }

        List<InterventionRecommendationDTO> recommendations = new ArrayList<>();
        RiskLevel level = assessment.getRiskLevel();
        InterventionPriority priority = InterventionPriority.fromRiskLevel(level);

        boolean hasBacklogs = false;
        boolean hasDeterioration = false;
        if (assessment.getFactorEvidences() != null) {
            for (RiskFactorEvidence ev : assessment.getFactorEvidences()) {
                if (ev.getFactorType() != null) {
                    switch (ev.getFactorType()) {
                        case ACTIVE_BACKLOGS -> {
                            if (ev.getPointsContributed() != null && ev.getPointsContributed() > 0) hasBacklogs = true;
                        }
                        case PERFORMANCE_DETERIORATION, SGPA_TRAJECTORY -> {
                            if (ev.getPointsContributed() != null && ev.getPointsContributed() > 5.0) hasDeterioration = true;
                        }
                        default -> {}
                    }
                }
            }
        }

        switch (level) {
            case CRITICAL -> {
                addRec(recommendations, InterventionType.HOD_ESCALATION, priority,
                        "Departmental HOD Escalation",
                        "Critical cumulative risk requires immediate departmental intervention & committee review.",
                        true, activeMap);
                addRec(recommendations, InterventionType.ACADEMIC_COUNSELLING, priority,
                        "Intensive Academic Counselling",
                        "Severe academic distress warrants mandatory psychological and academic counselling.",
                        true, activeMap);
                addRec(recommendations, InterventionType.FACULTY_MENTORING, priority,
                        "Emergency Faculty Mentorship",
                        "Dedicated 1-on-1 faculty oversight to establish a crisis recovery roadmap.",
                        true, activeMap);
            }
            case HIGH -> {
                addRec(recommendations, InterventionType.FACULTY_MENTORING, priority,
                        "Assigned Faculty Mentoring",
                        "Student exhibits elevated risk trajectory requiring structured mentor oversight.",
                        true, activeMap);
                if (hasBacklogs) {
                    addRec(recommendations, InterventionType.BACKLOG_RECOVERY, priority,
                            "Structured Backlog Recovery",
                            "Accumulated course arrears require targeted remediation and exam scheduling.",
                            true, activeMap);
                }
                if (hasDeterioration) {
                    addRec(recommendations, InterventionType.ACADEMIC_COUNSELLING, priority,
                            "Academic Guidance Session",
                            "Accelerating grade deterioration signals need for study planning support.",
                            false, activeMap);
                }
            }
            case MODERATE -> {
                addRec(recommendations, InterventionType.FACULTY_MENTORING, priority,
                        "Proactive Faculty Advising",
                        "Early warning signals suggest periodic mentor check-ins.",
                        false, activeMap);
                if (hasBacklogs) {
                    addRec(recommendations, InterventionType.REMEDIAL_CLASS, priority,
                            "Remedial Subject Coaching",
                            "Targeted supplemental tutorial sessions for struggling subjects.",
                            false, activeMap);
                }
            }
            case LOW -> {
                // Low risk students do not have mandatory interventions
            }
        }

        return recommendations;
    }

    private void addRec(
            List<InterventionRecommendationDTO> list,
            InterventionType type,
            InterventionPriority priority,
            String title,
            String reason,
            boolean mandatory,
            Map<InterventionType, AcademicIntervention> activeMap
    ) {
        boolean active = activeMap.containsKey(type);
        UUID existingId = active ? activeMap.get(type).getId() : null;
        list.add(new InterventionRecommendationDTO(type, priority, title, reason, mandatory, active, existingId));
    }

    // =========================================================================
    // 2. CREATION & IDEMPOTENCY
    // =========================================================================

    public AcademicInterventionDTO createIntervention(CreateInterventionRequest req) {
        scopeService.checkStudentAccess(req.getStudentId());

        UserRole role = authService.getCurrentUserRole();
        if (role == UserRole.STUDENT) {
            throw new AccessDeniedException("Access denied: Students cannot create interventions");
        }

        Student student = studentRepository.findById(req.getStudentId())
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + req.getStudentId()));

        // Idempotency Check: Exactly one active intervention of given type per student
        boolean activeExists = interventionRepository.existsByStudentIdAndInterventionTypeAndStatusNotIn(
                req.getStudentId(),
                req.getInterventionType(),
                TERMINAL_STATUSES
        );
        if (activeExists) {
            throw new IllegalStateException("An active intervention of type " + req.getInterventionType() +
                    " already exists for student " + student.getEnrollmentNo() + ". Duplicate active interventions are prohibited.");
        }

        AcademicRiskAssessment sourceAssessment;
        if (req.getSourceAssessmentId() != null) {
            sourceAssessment = riskAssessmentRepository.findById(req.getSourceAssessmentId())
                    .orElseThrow(() -> new IllegalArgumentException("Risk assessment not found: " + req.getSourceAssessmentId()));
        } else {
            sourceAssessment = riskAssessmentRepository.findFirstByStudentIdOrderByAssessedAtDesc(req.getStudentId())
                    .orElseThrow(() -> new IllegalStateException("No risk assessment available for student: " + student.getEnrollmentNo()));
        }

        AcademicIntervention intervention = new AcademicIntervention();
        intervention.setStudent(student);
        intervention.setSourceAssessment(sourceAssessment);
        intervention.setInterventionType(req.getInterventionType());
        intervention.setInitialRiskScore(sourceAssessment.getRiskScore());
        intervention.setInitialRiskLevel(sourceAssessment.getRiskLevel());
        intervention.setPriority(InterventionPriority.fromRiskLevel(sourceAssessment.getRiskLevel()));
        intervention.setStatus(InterventionStatus.RECOMMENDED);
        intervention.setHealth(InterventionHealth.ON_TRACK);
        intervention.setTitle(req.getTitle());
        intervention.setDescription(req.getDescription());

        Instant now = Instant.now();
        Instant due = req.getDueDate() != null ? req.getDueDate() : now.plus(java.time.Duration.ofDays(14));
        intervention.setDueDate(due);
        intervention.setAckSlaDueAt(now.plus(java.time.Duration.ofHours(48)));
        intervention.setStartSlaDueAt(now.plus(java.time.Duration.ofHours(72)));
        intervention.setCompletionSlaDueAt(due);

        User currentUser = getCurrentUserOrNull();

        if (req.getAssignedFacultyId() != null) {
            Faculty faculty = facultyRepository.findById(req.getAssignedFacultyId())
                    .orElseThrow(() -> new IllegalArgumentException("Faculty not found: " + req.getAssignedFacultyId()));
            intervention.setAssignedFaculty(faculty);
            intervention.setAssignedBy(currentUser);
            intervention.setAssignedAt(now);
            intervention.setStatus(InterventionStatus.ASSIGNED);
        }

        AcademicIntervention saved = interventionRepository.save(intervention);

        // Record Initial Creation Audit Event
        recordEvent(
                saved,
                currentUser,
                null,
                saved.getStatus(),
                saved.getStatus() == InterventionStatus.ASSIGNED ? "CREATE_AND_ASSIGN" : "CREATE_RECOMMENDED",
                "Intervention created from risk assessment (Score: " + sourceAssessment.getRiskScore() + ", Level: " + sourceAssessment.getRiskLevel() + ")"
        );

        return AcademicInterventionDTO.fromEntity(saved);
    }

    // =========================================================================
    // 3. WORKFLOW STATE MACHINE ACTIONS
    // =========================================================================

    public AcademicInterventionDTO assignIntervention(UUID interventionId, AssignInterventionRequest req) {
        AcademicIntervention intervention = getInterventionEntity(interventionId);
        validateNonTerminal(intervention);

        UserRole role = authService.getCurrentUserRole();
        if (role == UserRole.STUDENT) {
            throw new AccessDeniedException("Access denied: Students cannot assign interventions");
        }

        Faculty faculty = facultyRepository.findById(req.getFacultyId())
                .orElseThrow(() -> new IllegalArgumentException("Faculty not found: " + req.getFacultyId()));

        // Scope verification for HOD
        if (role == UserRole.HOD) {
            User currentHOD = getCurrentUserOrNull();
            if (currentHOD != null && currentHOD.getFacultyId() != null) {
                Faculty hodFaculty = facultyRepository.findById(currentHOD.getFacultyId()).orElse(null);
                if (hodFaculty != null && hodFaculty.getDepartment() != null) {
                    if (faculty.getDepartment() == null || !faculty.getDepartment().getId().equals(hodFaculty.getDepartment().getId())) {
                        throw new AccessDeniedException("Access denied: HOD can only assign faculty within their department");
                    }
                }
            }
        }

        InterventionStatus fromStatus = intervention.getStatus();
        validateTransition(fromStatus, InterventionStatus.ASSIGNED);

        User currentUser = getCurrentUserOrNull();
        intervention.setAssignedFaculty(faculty);
        intervention.setAssignedBy(currentUser);
        Instant now = Instant.now();
        intervention.setAssignedAt(now);
        if (req.getDueDate() != null) {
            intervention.setDueDate(req.getDueDate());
            intervention.setCompletionSlaDueAt(req.getDueDate());
        } else if (intervention.getCompletionSlaDueAt() == null) {
            intervention.setCompletionSlaDueAt(now.plus(java.time.Duration.ofDays(14)));
        }
        intervention.setAckSlaDueAt(now.plus(java.time.Duration.ofHours(48)));
        intervention.setStartSlaDueAt(now.plus(java.time.Duration.ofHours(72)));
        intervention.setStatus(InterventionStatus.ASSIGNED);
        intervention.setHealth(InterventionHealth.ON_TRACK);

        AcademicIntervention saved = interventionRepository.save(intervention);
        recordEvent(saved, currentUser, fromStatus, InterventionStatus.ASSIGNED, "ASSIGN",
                "Assigned to " + faculty.getFirstName() + " " + faculty.getLastName() + ". Notes: " + req.getNotes());

        return AcademicInterventionDTO.fromEntity(saved);
    }

    public AcademicInterventionDTO acknowledgeIntervention(UUID interventionId, String notes) {
        AcademicIntervention intervention = getInterventionEntity(interventionId);
        validateNonTerminal(intervention);

        User currentUser = getCurrentUserOrNull();
        UserRole role = authService.getCurrentUserRole();

        if (role == UserRole.STUDENT) {
            if (currentUser == null || currentUser.getStudentId() == null ||
                    !currentUser.getStudentId().equals(intervention.getStudent().getId())) {
                throw new AccessDeniedException("Access denied: Students can only acknowledge their own interventions");
            }
        }

        InterventionStatus fromStatus = intervention.getStatus();
        validateTransition(fromStatus, InterventionStatus.ACKNOWLEDGED);

        intervention.setAcknowledgedAt(Instant.now());
        intervention.setAcknowledgedBy(currentUser);
        intervention.setStatus(InterventionStatus.ACKNOWLEDGED);

        AcademicIntervention saved = interventionRepository.save(intervention);
        recordEvent(saved, currentUser, fromStatus, InterventionStatus.ACKNOWLEDGED, "ACKNOWLEDGE", notes);

        return AcademicInterventionDTO.fromEntity(saved);
    }

    public AcademicInterventionDTO startIntervention(UUID interventionId, String notes) {
        AcademicIntervention intervention = getInterventionEntity(interventionId);
        validateNonTerminal(intervention);

        UserRole role = authService.getCurrentUserRole();
        if (role == UserRole.STUDENT) {
            throw new AccessDeniedException("Access denied: Students cannot start interventions");
        }

        InterventionStatus fromStatus = intervention.getStatus();
        validateTransition(fromStatus, InterventionStatus.IN_PROGRESS);

        intervention.setStartedAt(Instant.now());
        intervention.setStatus(InterventionStatus.IN_PROGRESS);
        intervention.setHealth(InterventionHealth.ON_TRACK);

        AcademicIntervention saved = interventionRepository.save(intervention);
        recordEvent(saved, getCurrentUserOrNull(), fromStatus, InterventionStatus.IN_PROGRESS, "START", notes);

        return AcademicInterventionDTO.fromEntity(saved);
    }

    public AcademicInterventionDTO addProgress(UUID interventionId, String progressNotes) {
        AcademicIntervention intervention = getInterventionEntity(interventionId);
        validateNonTerminal(intervention);

        UserRole role = authService.getCurrentUserRole();
        if (role == UserRole.STUDENT) {
            throw new AccessDeniedException("Access denied: Students cannot add progress notes");
        }

        // Must be in active progress
        if (intervention.getStatus() != InterventionStatus.IN_PROGRESS && intervention.getStatus() != InterventionStatus.ASSIGNED) {
            throw new IllegalStateException("Intervention must be in progress to record progress notes (Current: " + intervention.getStatus() + ")");
        }

        AcademicIntervention saved = interventionRepository.save(intervention);
        recordEvent(saved, getCurrentUserOrNull(), intervention.getStatus(), intervention.getStatus(), "PROGRESS_UPDATE", progressNotes);

        return AcademicInterventionDTO.fromEntity(saved);
    }

    public AcademicInterventionDTO completeIntervention(UUID interventionId, String resolutionNotes) {
        AcademicIntervention intervention = getInterventionEntity(interventionId);
        validateNonTerminal(intervention);

        UserRole role = authService.getCurrentUserRole();
        if (role == UserRole.STUDENT) {
            throw new AccessDeniedException("Access denied: Students cannot complete interventions");
        }

        InterventionStatus fromStatus = intervention.getStatus();
        validateTransition(fromStatus, InterventionStatus.COMPLETED);

        User currentUser = getCurrentUserOrNull();
        intervention.setCompletedAt(Instant.now());
        intervention.setCompletedBy(currentUser);
        intervention.setResolutionNotes(resolutionNotes);
        intervention.setStatus(InterventionStatus.COMPLETED);
        intervention.setHealth(InterventionHealth.COMPLETED);

        AcademicIntervention saved = interventionRepository.save(intervention);
        recordEvent(saved, currentUser, fromStatus, InterventionStatus.COMPLETED, "COMPLETE", resolutionNotes);

        return AcademicInterventionDTO.fromEntity(saved);
    }

    public AcademicInterventionDTO escalateIntervention(UUID interventionId, String escalationReason) {
        AcademicIntervention intervention = getInterventionEntity(interventionId);
        validateNonTerminal(intervention);

        UserRole role = authService.getCurrentUserRole();
        if (role == UserRole.STUDENT) {
            throw new AccessDeniedException("Access denied: Students cannot escalate interventions");
        }

        InterventionStatus fromStatus = intervention.getStatus();
        validateTransition(fromStatus, InterventionStatus.ESCALATED);

        User currentUser = getCurrentUserOrNull();
        intervention.setEscalatedAt(Instant.now());
        intervention.setEscalatedBy(currentUser);
        intervention.setEscalationReason(escalationReason);
        intervention.setStatus(InterventionStatus.ESCALATED);
        intervention.setHealth(InterventionHealth.ESCALATED);

        AcademicIntervention saved = interventionRepository.save(intervention);
        recordEvent(saved, currentUser, fromStatus, InterventionStatus.ESCALATED, "ESCALATE", escalationReason);

        return AcademicInterventionDTO.fromEntity(saved);
    }

    public AcademicInterventionDTO systemAutoEscalate(UUID interventionId, String escalationReason) {
        AcademicIntervention intervention = getInterventionEntity(interventionId);
        if (intervention.getStatus().isTerminal() || intervention.getStatus() == InterventionStatus.ESCALATED) {
            return AcademicInterventionDTO.fromEntity(intervention);
        }

        InterventionStatus fromStatus = intervention.getStatus();
        validateTransition(fromStatus, InterventionStatus.ESCALATED);

        intervention.setEscalatedAt(Instant.now());
        intervention.setEscalationReason(escalationReason);
        intervention.setStatus(InterventionStatus.ESCALATED);
        intervention.setHealth(InterventionHealth.ESCALATED);

        AcademicIntervention saved = interventionRepository.save(intervention);
        recordEvent(saved, null, fromStatus, InterventionStatus.ESCALATED, "AUTO_ESCALATE", escalationReason);

        return AcademicInterventionDTO.fromEntity(saved);
    }

    public AcademicInterventionDTO reassessIntervention(UUID interventionId, UUID reassessmentAssessmentId, String notes) {
        AcademicIntervention intervention = getInterventionEntity(interventionId);
        validateNonTerminal(intervention);

        UserRole role = authService.getCurrentUserRole();
        if (role == UserRole.STUDENT) {
            throw new AccessDeniedException("Access denied: Students cannot reassess interventions");
        }

        InterventionStatus fromStatus = intervention.getStatus();
        validateTransition(fromStatus, InterventionStatus.REASSESSED);

        AcademicRiskAssessment reassessment;
        if (reassessmentAssessmentId != null) {
            reassessment = riskAssessmentRepository.findById(reassessmentAssessmentId)
                    .orElseThrow(() -> new IllegalArgumentException("Reassessment risk assessment not found: " + reassessmentAssessmentId));
        } else {
            reassessment = riskAssessmentRepository.findFirstByStudentIdOrderByAssessedAtDesc(intervention.getStudent().getId())
                    .orElseThrow(() -> new IllegalStateException("No subsequent risk assessment found for student"));
        }

        if (!reassessment.getStudent().getId().equals(intervention.getStudent().getId())) {
            throw new IllegalArgumentException("Reassessment belongs to a different student");
        }

        double initialScore = intervention.getInitialRiskScore();
        double reassessScore = reassessment.getRiskScore();
        double delta = Math.round((reassessScore - initialScore) * 100.0) / 100.0;
        double pctChange = initialScore > 0.0
                ? Math.round(((reassessScore - initialScore) / initialScore) * 10000.0) / 100.0
                : 0.0;

        InterventionOutcome outcome;
        if (delta <= -5.0 || isLevelBetter(reassessment.getRiskLevel(), intervention.getInitialRiskLevel())) {
            outcome = InterventionOutcome.IMPROVED;
        } else if (delta >= 5.0 || isLevelWorse(reassessment.getRiskLevel(), intervention.getInitialRiskLevel())) {
            if (reassessment.getRiskLevel() == RiskLevel.CRITICAL) {
                outcome = InterventionOutcome.FAILED;
            } else {
                outcome = InterventionOutcome.DETERIORATED;
            }
        } else {
            outcome = InterventionOutcome.STABLE;
        }

        intervention.setReassessment(reassessment);
        intervention.setReassessmentRiskScore(reassessScore);
        intervention.setReassessmentRiskLevel(reassessment.getRiskLevel());
        intervention.setScoreDelta(delta);
        intervention.setEffectivenessPercentageChange(pctChange);
        intervention.setOutcome(outcome);
        intervention.setStatus(InterventionStatus.REASSESSED);
        intervention.setHealth(InterventionHealth.COMPLETED);

        AcademicIntervention saved = interventionRepository.save(intervention);
        recordEvent(
                saved,
                getCurrentUserOrNull(),
                fromStatus,
                InterventionStatus.REASSESSED,
                "REASSESS",
                "Outcome: " + outcome + " (Before: " + initialScore + ", After: " + reassessScore + ", Delta: " + delta + "). " + (notes != null ? notes : "")
        );

        return AcademicInterventionDTO.fromEntity(saved);
    }

    public AcademicInterventionDTO resolveIntervention(UUID interventionId, String notes) {
        AcademicIntervention intervention = getInterventionEntity(interventionId);
        validateNonTerminal(intervention);

        UserRole role = authService.getCurrentUserRole();
        if (role == UserRole.STUDENT) {
            throw new AccessDeniedException("Access denied: Students cannot resolve interventions");
        }

        InterventionStatus fromStatus = intervention.getStatus();
        validateTransition(fromStatus, InterventionStatus.RESOLVED);

        if (intervention.getOutcome() == null) {
            intervention.setOutcome(InterventionOutcome.STABLE);
        }

        intervention.setStatus(InterventionStatus.RESOLVED);
        intervention.setHealth(InterventionHealth.RESOLVED);

        AcademicIntervention saved = interventionRepository.save(intervention);
        recordEvent(saved, getCurrentUserOrNull(), fromStatus, InterventionStatus.RESOLVED, "RESOLVE", notes);

        return AcademicInterventionDTO.fromEntity(saved);
    }

    public AcademicInterventionDTO cancelIntervention(UUID interventionId, String cancellationReason) {
        AcademicIntervention intervention = getInterventionEntity(interventionId);
        validateNonTerminal(intervention);

        UserRole role = authService.getCurrentUserRole();
        if (role == UserRole.STUDENT) {
            throw new AccessDeniedException("Access denied: Students cannot cancel interventions");
        }

        InterventionStatus fromStatus = intervention.getStatus();
        validateTransition(fromStatus, InterventionStatus.CANCELLED);

        User currentUser = getCurrentUserOrNull();
        intervention.setCancelledAt(Instant.now());
        intervention.setCancelledBy(currentUser);
        intervention.setCancellationReason(cancellationReason);
        intervention.setStatus(InterventionStatus.CANCELLED);

        AcademicIntervention saved = interventionRepository.save(intervention);
        recordEvent(saved, currentUser, fromStatus, InterventionStatus.CANCELLED, "CANCEL", cancellationReason);

        return AcademicInterventionDTO.fromEntity(saved);
    }

    // =========================================================================
    // 4. QUERIES & REPORTING
    // =========================================================================

    @Transactional(readOnly = true)
    public AcademicInterventionDTO getInterventionById(UUID id) {
        AcademicIntervention intervention = getInterventionEntity(id);
        scopeService.checkStudentAccess(intervention.getStudent().getId());
        return AcademicInterventionDTO.fromEntity(intervention);
    }

    @Transactional(readOnly = true)
    public List<AcademicInterventionDTO> getStudentInterventions(UUID studentId) {
        scopeService.checkStudentAccess(studentId);
        return interventionRepository.findByStudentIdOrderByCreatedAtDesc(studentId).stream()
                .map(AcademicInterventionDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<AcademicInterventionDTO> getFilteredInterventions(
            UUID studentId,
            UUID departmentId,
            InterventionStatus status,
            InterventionPriority priority,
            InterventionType type,
            UUID facultyId,
            boolean overdueOnly,
            Pageable pageable
    ) {
        Collection<UUID> scopedStudentIds = scopeService.getAccessibleStudentIds();

        // If faculty scoped, default facultyId to current user's facultyId if null
        if (scopeService.isFacultyScoped() && facultyId == null) {
            User currentUser = getCurrentUserOrNull();
            if (currentUser != null && currentUser.getFacultyId() != null) {
                facultyId = currentUser.getFacultyId();
            }
        }

        Page<AcademicIntervention> page = interventionRepository.findFiltered(
                studentId,
                departmentId,
                status,
                priority,
                type,
                facultyId,
                scopedStudentIds,
                overdueOnly,
                Instant.now(),
                TERMINAL_STATUSES,
                pageable
        );

        return page.map(AcademicInterventionDTO::fromEntity);
    }

    @Transactional(readOnly = true)
    public List<InterventionEventDTO> getInterventionAuditHistory(UUID interventionId) {
        AcademicIntervention intervention = getInterventionEntity(interventionId);
        scopeService.checkStudentAccess(intervention.getStudent().getId());
        UserRole role = authService.getCurrentUserRole();
        if (role == UserRole.STUDENT) {
            return eventRepository.findByInterventionIdAndVisibilityOrderByCreatedAtAsc(interventionId, NoteVisibility.STUDENT_VISIBLE).stream()
                    .map(InterventionEventDTO::fromEntity)
                    .toList();
        }
        return eventRepository.findByInterventionIdOrderByCreatedAtAsc(interventionId).stream()
                .map(InterventionEventDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public InterventionSummaryDTO getInterventionSummary() {
        InterventionSummaryDTO dto = new InterventionSummaryDTO();
        dto.setTotalInterventions(interventionRepository.count());
        dto.setTotalActive(interventionRepository.countActive(TERMINAL_STATUSES));
        dto.setTotalOverdue(interventionRepository.countOverdue(Instant.now(), TERMINAL_STATUSES));

        Map<InterventionStatus, Long> byStatus = new EnumMap<>(InterventionStatus.class);
        for (InterventionStatus s : InterventionStatus.values()) {
            byStatus.put(s, interventionRepository.countByStatus(s));
        }
        dto.setByStatus(byStatus);

        Map<InterventionPriority, Long> byPriority = new EnumMap<>(InterventionPriority.class);
        for (InterventionPriority p : InterventionPriority.values()) {
            byPriority.put(p, interventionRepository.countByPriority(p));
        }
        dto.setByPriority(byPriority);

        return dto;
    }

    // =========================================================================
    // 5. HELPER VALIDATIONS & STATE MACHINE RULES
    // =========================================================================

    private AcademicIntervention getInterventionEntity(UUID id) {
        return interventionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Academic intervention not found: " + id));
    }

    private void validateNonTerminal(AcademicIntervention intervention) {
        if (intervention.getStatus().isTerminal()) {
            throw new IllegalStateException("Cannot modify terminal intervention (Current status: " + intervention.getStatus() + ")");
        }
    }

    private void validateTransition(InterventionStatus from, InterventionStatus to) {
        if (from == to) return; // idempotent same status

        boolean valid = switch (from) {
            case RECOMMENDED -> to == InterventionStatus.ASSIGNED || to == InterventionStatus.CANCELLED;
            case ASSIGNED -> to == InterventionStatus.ACKNOWLEDGED || to == InterventionStatus.IN_PROGRESS ||
                             to == InterventionStatus.ESCALATED || to == InterventionStatus.CANCELLED;
            case ACKNOWLEDGED -> to == InterventionStatus.IN_PROGRESS || to == InterventionStatus.ESCALATED ||
                                 to == InterventionStatus.CANCELLED;
            case IN_PROGRESS -> to == InterventionStatus.COMPLETED || to == InterventionStatus.ESCALATED ||
                                to == InterventionStatus.CANCELLED;
            case ESCALATED -> to == InterventionStatus.ASSIGNED || to == InterventionStatus.IN_PROGRESS ||
                              to == InterventionStatus.RESOLVED || to == InterventionStatus.CANCELLED;
            case COMPLETED -> to == InterventionStatus.REASSESSED || to == InterventionStatus.RESOLVED;
            case REASSESSED -> to == InterventionStatus.RESOLVED;
            case RESOLVED, CANCELLED -> false; // Terminal states cannot transition out
        };

        if (!valid) {
            throw new IllegalStateException("Invalid intervention workflow transition from " + from + " to " + to);
        }
    }

    private void recordEvent(
            AcademicIntervention intervention,
            User actor,
            InterventionStatus from,
            InterventionStatus to,
            String action,
            String notes
    ) {
        recordEvent(intervention, actor, from, to, action, notes, NoteVisibility.INTERNAL);
    }

    private void recordEvent(
            AcademicIntervention intervention,
            User actor,
            InterventionStatus from,
            InterventionStatus to,
            String action,
            String notes,
            NoteVisibility visibility
    ) {
        String actorRole = actor != null && actor.getRole() != null ? actor.getRole().name() : "SYSTEM";
        String actorName = actor != null ? actor.getUsername() : "SYSTEM";

        InterventionEvent event = new InterventionEvent(
                intervention,
                actor,
                actorRole,
                actorName,
                from,
                to,
                action,
                notes,
                visibility != null ? visibility : NoteVisibility.INTERNAL
        );
        InterventionEvent savedEvent = eventRepository.save(event);
        if (eventPublisher != null) {
            eventPublisher.publishEvent(new com.campus.erp.academic.intervention.event.AcademicInterventionTransitionEvent(
                    intervention,
                    savedEvent,
                    action,
                    from,
                    to
            ));
        }
    }

    private User getCurrentUserOrNull() {
        try {
            UUID userId = authService.getCurrentUserId();
            return userRepository.findById(userId).orElse(null);
        } catch (Exception e) {
            return null;
        }
    }

    private boolean isLevelBetter(RiskLevel newLevel, RiskLevel oldLevel) {
        return levelOrdinal(newLevel) < levelOrdinal(oldLevel);
    }

    private boolean isLevelWorse(RiskLevel newLevel, RiskLevel oldLevel) {
        return levelOrdinal(newLevel) > levelOrdinal(oldLevel);
    }

    private int levelOrdinal(RiskLevel level) {
        if (level == null) return 0;
        return switch (level) {
            case LOW -> 1;
            case MODERATE -> 2;
            case HIGH -> 3;
            case CRITICAL -> 4;
        };
    }
}
