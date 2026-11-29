package com.campus.erp.academic.intervention.service;

import com.campus.erp.academic.intervention.*;
import com.campus.erp.academic.intervention.dto.ReopenInterventionRequest;
import com.campus.erp.academic.risk.AcademicRiskAssessment;
import com.campus.erp.academic.risk.AcademicRiskAssessmentRepository;
import com.campus.erp.academic.risk.RiskLevel;
import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.*;

@Service
@Transactional
public class RecurringRiskDetectionService {

    private static final Logger log = LoggerFactory.getLogger(RecurringRiskDetectionService.class);

    private final AcademicInterventionRepository interventionRepository;
    private final InterventionEventRepository eventRepository;
    private final AcademicRiskAssessmentRepository riskAssessmentRepository;
    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;
    private final UserRepository userRepository;
    private final AuthorizationService authService;
    private final InterventionPriorityEngine priorityEngine;
    private final org.springframework.context.ApplicationEventPublisher eventPublisher;

    private static final Set<InterventionStatus> TERMINAL_STATUSES = Set.of(
            InterventionStatus.RESOLVED,
            InterventionStatus.CANCELLED
    );

    public record RecurrenceDetectionResult(
            boolean recurrenceDetected,
            AcademicIntervention previousIntervention,
            String recurrenceReason,
            Integer intervalDays,
            InterventionPriority recommendedPriority
    ) {}

    public RecurringRiskDetectionService(
            AcademicInterventionRepository interventionRepository,
            InterventionEventRepository eventRepository,
            AcademicRiskAssessmentRepository riskAssessmentRepository,
            StudentRepository studentRepository,
            FacultyRepository facultyRepository,
            UserRepository userRepository,
            AuthorizationService authService,
            InterventionPriorityEngine priorityEngine,
            org.springframework.context.ApplicationEventPublisher eventPublisher
    ) {
        this.interventionRepository = interventionRepository;
        this.eventRepository = eventRepository;
        this.riskAssessmentRepository = riskAssessmentRepository;
        this.studentRepository = studentRepository;
        this.facultyRepository = facultyRepository;
        this.userRepository = userRepository;
        this.authService = authService;
        this.priorityEngine = priorityEngine;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Checks if a new risk assessment indicates a recurrence of an issue resolved by a previous intervention.
     */
    @Transactional(readOnly = true)
    public RecurrenceDetectionResult detectRecurrence(UUID studentId, InterventionType type, AcademicRiskAssessment currentAssessment) {
        List<AcademicIntervention> resolved = interventionRepository.findResolvedByStudentIdAndType(studentId, type);
        if (resolved.isEmpty() || currentAssessment == null) {
            return new RecurrenceDetectionResult(false, null, null, null, null);
        }

        AcademicIntervention lastResolved = resolved.get(0);

        // Check if student currently in elevated risk (MODERATE, HIGH, CRITICAL)
        if (currentAssessment.getRiskLevel() == RiskLevel.LOW) {
            return new RecurrenceDetectionResult(false, lastResolved, null, null, null);
        }

        Instant resolvedAt = lastResolved.getUpdatedAt();
        long daysSince = resolvedAt != null ? Math.max(1, Duration.between(resolvedAt, Instant.now()).toDays()) : 30;

        String reason = String.format("Recurring risk pattern detected for type %s. Previous intervention %s was resolved %d days ago, but student's risk escalated to %s (Score: %.1f).",
                type, lastResolved.getId(), daysSince, currentAssessment.getRiskLevel(), currentAssessment.getRiskScore());

        var prioResult = priorityEngine.calculatePriority(currentAssessment, false, false, true, Instant.now());

        return new RecurrenceDetectionResult(true, lastResolved, reason, (int) daysSince, prioResult.priority());
    }

    /**
     * Creates a NEW follow-up intervention linked to a previous terminal intervention.
     * STRICT INVARIANT: The original intervention is NEVER mutated!
     */
    public AcademicIntervention createLinkedFollowUp(UUID previousInterventionId, ReopenInterventionRequest req) {
        AcademicIntervention previous = interventionRepository.findById(previousInterventionId)
                .orElseThrow(() -> new IllegalArgumentException("Previous intervention not found: " + previousInterventionId));

        if (!previous.getStatus().isTerminal()) {
            throw new IllegalStateException("Cannot create follow-up for non-terminal intervention (Current status: " + previous.getStatus() + ")");
        }

        Student student = previous.getStudent();
        InterventionType type = previous.getInterventionType();

        // Idempotency: Verify there is no other active intervention of this type
        boolean activeExists = interventionRepository.existsByStudentIdAndInterventionTypeAndStatusNotIn(
                student.getId(),
                type,
                TERMINAL_STATUSES
        );
        if (activeExists) {
            throw new IllegalStateException("An active intervention of type " + type + " already exists for student " + student.getEnrollmentNo());
        }

        AcademicRiskAssessment latestAssessment = riskAssessmentRepository.findFirstByStudentIdOrderByAssessedAtDesc(student.getId())
                .orElse(previous.getSourceAssessment());

        Instant resolvedAt = previous.getUpdatedAt();
        long intervalDays = resolvedAt != null ? Math.max(1, Duration.between(resolvedAt, Instant.now()).toDays()) : 0;

        var priorityResult = priorityEngine.calculatePriority(latestAssessment, false, previous.getOutcome() == InterventionOutcome.FAILED, true, Instant.now());

        User currentUser = getCurrentUserOrNull();

        AcademicIntervention followUp = new AcademicIntervention();
        followUp.setStudent(student);
        followUp.setSourceAssessment(latestAssessment);
        followUp.setInterventionType(type);
        followUp.setPreviousIntervention(previous);
        followUp.setIsRecurring(true);
        followUp.setRecurrenceReason(req.recurrenceReason());
        followUp.setRecurrenceIntervalDays((int) intervalDays);

        String title = req.title() != null && !req.title().isBlank()
                ? req.title()
                : "Recurring Follow-up: " + previous.getTitle();
        followUp.setTitle(title);
        followUp.setDescription("Linked follow-up for prior intervention " + previous.getId() + ". Recurrence reason: " + req.recurrenceReason());

        followUp.setInitialRiskScore(latestAssessment.getRiskScore());
        followUp.setInitialRiskLevel(latestAssessment.getRiskLevel());
        followUp.setPriority(priorityResult.priority());
        followUp.setHealth(InterventionHealth.ON_TRACK);
        followUp.setStatus(InterventionStatus.RECOMMENDED);

        Instant now = Instant.now();
        Instant due = req.dueDate() != null ? req.dueDate() : now.plus(Duration.ofDays(14));
        followUp.setDueDate(due);
        followUp.setAckSlaDueAt(now.plus(Duration.ofHours(48)));
        followUp.setStartSlaDueAt(now.plus(Duration.ofHours(72)));
        followUp.setCompletionSlaDueAt(due);

        if (req.assignedFacultyId() != null) {
            Faculty faculty = facultyRepository.findById(req.assignedFacultyId())
                    .orElseThrow(() -> new IllegalArgumentException("Faculty not found: " + req.assignedFacultyId()));
            followUp.setAssignedFaculty(faculty);
            followUp.setAssignedBy(currentUser);
            followUp.setAssignedAt(now);
            followUp.setStatus(InterventionStatus.ASSIGNED);
        }

        AcademicIntervention saved = interventionRepository.save(followUp);

        // Record audit event for the NEW intervention
        InterventionEvent event = new InterventionEvent(
                saved,
                currentUser,
                currentUser != null && currentUser.getRole() != null ? currentUser.getRole().name() : "SYSTEM",
                currentUser != null ? currentUser.getUsername() : "SYSTEM",
                null,
                saved.getStatus(),
                "RECURRENCE_FOLLOWUP_CREATED",
                "Created linked follow-up for prior intervention " + previous.getId() + ". Reason: " + req.recurrenceReason(),
                NoteVisibility.INTERNAL
        );
        eventRepository.save(event);

        log.info("Created recurring follow-up intervention [{}] linked to prior terminal [{}] for student [{}]",
                saved.getId(), previous.getId(), student.getEnrollmentNo());

        return saved;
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
