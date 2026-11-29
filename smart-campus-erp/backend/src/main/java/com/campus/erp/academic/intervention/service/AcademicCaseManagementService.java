package com.campus.erp.academic.intervention.service;

import com.campus.erp.academic.intervention.*;
import com.campus.erp.academic.intervention.dto.*;
import com.campus.erp.academic.risk.AcademicRiskAssessment;
import com.campus.erp.academic.risk.AcademicRiskAssessmentDTO;
import com.campus.erp.auth.AcademicScopeService;
import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@Transactional
public class AcademicCaseManagementService {

    private final AcademicInterventionRepository interventionRepository;
    private final InterventionEventRepository eventRepository;
    private final AcademicScopeService scopeService;
    private final AuthorizationService authService;
    private final UserRepository userRepository;
    private final InterventionEffectivenessService effectivenessService;
    private final RecurringRiskDetectionService recurringRiskService;
    private final SmartFacultyAssignmentService facultyAssignmentService;
    private final AcademicInterventionAiRecommendationService aiRecommendationService;
    private final AcademicCaseSummaryAiService caseSummaryAiService;
    private final InterventionHealthAndSlaService healthAndSlaService;
    private final org.springframework.context.ApplicationEventPublisher eventPublisher;

    private static final Set<InterventionStatus> TERMINAL_STATUSES = Set.of(
            InterventionStatus.RESOLVED,
            InterventionStatus.CANCELLED
    );

    public AcademicCaseManagementService(
            AcademicInterventionRepository interventionRepository,
            InterventionEventRepository eventRepository,
            AcademicScopeService scopeService,
            AuthorizationService authService,
            UserRepository userRepository,
            InterventionEffectivenessService effectivenessService,
            RecurringRiskDetectionService recurringRiskService,
            SmartFacultyAssignmentService facultyAssignmentService,
            AcademicInterventionAiRecommendationService aiRecommendationService,
            AcademicCaseSummaryAiService caseSummaryAiService,
            InterventionHealthAndSlaService healthAndSlaService,
            org.springframework.context.ApplicationEventPublisher eventPublisher
    ) {
        this.interventionRepository = interventionRepository;
        this.eventRepository = eventRepository;
        this.scopeService = scopeService;
        this.authService = authService;
        this.userRepository = userRepository;
        this.effectivenessService = effectivenessService;
        this.recurringRiskService = recurringRiskService;
        this.facultyAssignmentService = facultyAssignmentService;
        this.aiRecommendationService = aiRecommendationService;
        this.caseSummaryAiService = caseSummaryAiService;
        this.healthAndSlaService = healthAndSlaService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public Page<AcademicCaseDTO> getFilteredCases(
            String search,
            UUID studentId,
            UUID deptId,
            InterventionStatus status,
            InterventionPriority priority,
            InterventionType type,
            InterventionHealth health,
            UUID facultyId,
            Boolean isRecurring,
            boolean overdueOnly,
            Pageable pageable
    ) {
        Collection<UUID> scopedStudentIds = scopeService.getAccessibleStudentIds();

        // If faculty scoped, ensure facultyId matches current user's facultyId
        if (scopeService.isFacultyScoped() && facultyId == null) {
            User currentUser = getCurrentUserOrNull();
            if (currentUser != null && currentUser.getFacultyId() != null) {
                facultyId = currentUser.getFacultyId();
            }
        }

        Page<AcademicIntervention> page = interventionRepository.findAdvancedFiltered(
                search,
                studentId,
                deptId,
                status,
                priority,
                type,
                health,
                facultyId,
                isRecurring,
                scopedStudentIds,
                overdueOnly,
                Instant.now(),
                TERMINAL_STATUSES,
                pageable
        );

        return page.map(AcademicCaseDTO::fromEntity);
    }

    @Transactional(readOnly = true)
    public AcademicCaseDetailDTO getCaseDetail(UUID id) {
        AcademicIntervention intervention = interventionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Academic intervention case not found: " + id));

        // Strict RBAC scope validation
        checkCaseAccess(intervention);

        boolean isStudent = authService.getCurrentUserRole() == UserRole.STUDENT;

        // Query timeline respecting visibility: students NEVER see INTERNAL notes
        List<InterventionEvent> events;
        if (isStudent) {
            events = eventRepository.findByInterventionIdAndVisibilityOrderByCreatedAtAsc(
                    id, NoteVisibility.STUDENT_VISIBLE
            );
        } else {
            events = eventRepository.findByInterventionIdOrderByCreatedAtAsc(id);
        }

        List<InterventionEventDTO> timeline = events.stream()
                .map(InterventionEventDTO::fromEntity)
                .toList();

        // Factor-level effectiveness breakdown
        List<FactorEffectivenessDTO> factorBreakdown;
        if (intervention.getReassessment() != null) {
            factorBreakdown = effectivenessService.evaluateFactorEffectiveness(
                    intervention.getSourceAssessment(), intervention.getReassessment()
            );
        } else if (intervention.getFactorEffectivenessJson() != null) {
            factorBreakdown = effectivenessService.parseFactorEffectivenessJson(intervention.getFactorEffectivenessJson());
        } else {
            factorBreakdown = Collections.emptyList();
        }

        AcademicRiskAssessmentDTO sourceDTO = AcademicRiskAssessmentDTO.fromEntity(intervention.getSourceAssessment());
        AcademicRiskAssessmentDTO reassessDTO = intervention.getReassessment() != null
                ? AcademicRiskAssessmentDTO.fromEntity(intervention.getReassessment())
                : null;

        // Generate or fetch AI case summary (non-authoritative)
        AiCaseSummaryDTO aiSummary = caseSummaryAiService.generateCaseSummary(intervention, isStudent);

        return new AcademicCaseDetailDTO(
                AcademicInterventionDTO.fromEntity(intervention),
                sourceDTO,
                reassessDTO,
                factorBreakdown,
                timeline,
                aiSummary,
                isStudent
        );
    }

    public AcademicCaseDTO addCaseNote(UUID id, CaseNoteRequest req) {
        AcademicIntervention intervention = interventionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Academic intervention case not found: " + id));

        // Strict scope validation
        checkCaseAccess(intervention);

        User currentUser = getCurrentUserOrNull();
        UserRole role = authService.getCurrentUserRole();

        // Students can only add STUDENT_VISIBLE notes
        NoteVisibility visibility = req.visibility() != null ? req.visibility() : NoteVisibility.INTERNAL;
        if (role == UserRole.STUDENT) {
            visibility = NoteVisibility.STUDENT_VISIBLE;
        }

        InterventionEvent event = new InterventionEvent(
                intervention,
                currentUser,
                role != null ? role.name() : "USER",
                currentUser != null ? currentUser.getUsername() : "USER",
                intervention.getStatus(),
                intervention.getStatus(),
                "NOTE_ADDED",
                req.notes(),
                visibility
        );
        eventRepository.save(event);

        return AcademicCaseDTO.fromEntity(intervention);
    }

    public AcademicCaseDTO reopenCase(UUID id, ReopenInterventionRequest req) {
        AcademicIntervention original = interventionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Academic intervention case not found: " + id));
        checkCaseAccess(original);

        UserRole role = authService.getCurrentUserRole();
        if (role == UserRole.STUDENT) {
            throw new AccessDeniedException("Access denied: Students cannot reopen cases");
        }

        AcademicIntervention followUp = recurringRiskService.createLinkedFollowUp(id, req);
        return AcademicCaseDTO.fromEntity(followUp);
    }

    @Transactional(readOnly = true)
    public List<FacultyCandidateDTO> getRankedFacultyCandidates(UUID id) {
        AcademicIntervention intervention = interventionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Academic intervention case not found: " + id));
        checkCaseAccess(intervention);
        return facultyAssignmentService.getRankedCandidates(intervention.getStudent().getId());
    }

    public AcademicInterventionAiRecommendationService.AssignmentRecommendationResult recommendFacultyAssignment(UUID id) {
        AcademicIntervention intervention = interventionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Academic intervention case not found: " + id));
        checkCaseAccess(intervention);
        return aiRecommendationService.recommendFaculty(intervention);
    }

    public List<FactorEffectivenessDTO> getFactorEffectiveness(UUID id) {
        AcademicIntervention intervention = interventionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Academic intervention case not found: " + id));
        checkCaseAccess(intervention);

        if (intervention.getReassessment() != null) {
            return effectivenessService.evaluateFactorEffectiveness(
                    intervention.getSourceAssessment(), intervention.getReassessment()
            );
        }
        return effectivenessService.parseFactorEffectivenessJson(intervention.getFactorEffectivenessJson());
    }

    public AiCaseSummaryDTO getAiSummary(UUID id) {
        AcademicIntervention intervention = interventionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Academic intervention case not found: " + id));
        checkCaseAccess(intervention);
        boolean isStudent = authService.getCurrentUserRole() == UserRole.STUDENT;
        return caseSummaryAiService.generateCaseSummary(intervention, isStudent);
    }

    private void checkCaseAccess(AcademicIntervention intervention) {
        try {
            UserRole role = authService.getCurrentUserRole();
            if (role == UserRole.FACULTY) {
                UUID userId = authService.getCurrentUserId();
                User user = userRepository.findById(userId).orElse(null);
                if (user != null && user.getFacultyId() != null && intervention.getAssignedFaculty() != null
                        && user.getFacultyId().equals(intervention.getAssignedFaculty().getId())) {
                    return;
                }
            }
        } catch (Exception ignored) {
        }
        scopeService.checkStudentAccess(intervention.getStudent().getId());
    }

    private User getCurrentUserOrNull() {
        try {
            UUID userId = authService.getCurrentUserId();
            return userRepository.findById(userId).orElse(null);
        } catch (Exception e) {
            return null;
        }
    }
}
