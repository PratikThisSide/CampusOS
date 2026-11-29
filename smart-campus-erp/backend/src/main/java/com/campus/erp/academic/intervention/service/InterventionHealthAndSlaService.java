package com.campus.erp.academic.intervention.service;

import com.campus.erp.academic.intervention.AcademicIntervention;
import com.campus.erp.academic.intervention.AcademicInterventionRepository;
import com.campus.erp.academic.intervention.InterventionHealth;
import com.campus.erp.academic.intervention.InterventionStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class InterventionHealthAndSlaService {

    private static final Logger log = LoggerFactory.getLogger(InterventionHealthAndSlaService.class);

    private final AcademicInterventionRepository interventionRepository;

    private static final Set<InterventionStatus> TERMINAL_STATUSES = Set.of(
            InterventionStatus.RESOLVED,
            InterventionStatus.CANCELLED
    );

    public record SlaMetrics(
            Long timeToAcknowledgeHours,
            Long timeToStartHours,
            Long timeToCompletionHours,
            Long overdueDurationHours,
            String acknowledgementSlaStatus, // ON_TIME, DUE_SOON, OVERDUE
            String startSlaStatus,
            String completionSlaStatus
    ) {}

    public InterventionHealthAndSlaService(AcademicInterventionRepository interventionRepository) {
        this.interventionRepository = interventionRepository;
    }

    /**
     * Initializes default SLA deadlines when an intervention is assigned or created.
     */
    public void initializeSlas(AcademicIntervention intervention) {
        Instant now = Instant.now();
        if (intervention.getAckSlaDueAt() == null) {
            intervention.setAckSlaDueAt(now.plus(Duration.ofHours(48)));
        }
        if (intervention.getStartSlaDueAt() == null) {
            intervention.setStartSlaDueAt(now.plus(Duration.ofHours(72)));
        }
        if (intervention.getCompletionSlaDueAt() == null) {
            intervention.setCompletionSlaDueAt(intervention.getDueDate() != null ? intervention.getDueDate() : now.plus(Duration.ofDays(14)));
        }
    }

    /**
     * Computes the deterministic health of an intervention.
     */
    public InterventionHealth calculateHealth(AcademicIntervention intervention) {
        if (intervention == null) return InterventionHealth.ON_TRACK;

        InterventionStatus status = intervention.getStatus();
        if (status == InterventionStatus.RESOLVED) {
            return InterventionHealth.RESOLVED;
        }
        if (status == InterventionStatus.COMPLETED || status == InterventionStatus.REASSESSED) {
            return InterventionHealth.COMPLETED;
        }
        if (status == InterventionStatus.CANCELLED) {
            return InterventionHealth.RESOLVED;
        }
        if (status == InterventionStatus.ESCALATED) {
            return InterventionHealth.ESCALATED;
        }

        Instant now = Instant.now();

        // 1. Check if overdue
        if (intervention.isOverdue()) {
            return InterventionHealth.OVERDUE;
        }

        // 2. Check if stalled (in progress for > 7 days without update, or assigned > 5 days with no ack)
        if (status == InterventionStatus.IN_PROGRESS) {
            Instant started = intervention.getStartedAt();
            Instant updated = intervention.getUpdatedAt();
            Instant lastActivity = updated != null ? updated : started;
            if (lastActivity != null && Duration.between(lastActivity, now).toDays() >= 7) {
                return InterventionHealth.STALLED;
            }
        } else if (status == InterventionStatus.ASSIGNED) {
            Instant assigned = intervention.getAssignedAt();
            if (assigned != null && Duration.between(assigned, now).toDays() >= 5) {
                return InterventionHealth.STALLED;
            }
        }

        // 3. Check if at-risk (within 24 hours of ACK SLA and unacknowledged, or within 48 hours of due date)
        if (intervention.getAckSlaDueAt() != null && intervention.getAcknowledgedAt() == null) {
            long hoursToAck = Duration.between(now, intervention.getAckSlaDueAt()).toHours();
            if (hoursToAck <= 24) {
                return InterventionHealth.AT_RISK;
            }
        }

        if (intervention.getCompletionSlaDueAt() != null) {
            long hoursToComplete = Duration.between(now, intervention.getCompletionSlaDueAt()).toHours();
            if (hoursToComplete <= 48) {
                return InterventionHealth.AT_RISK;
            }
        }

        return InterventionHealth.ON_TRACK;
    }

    /**
     * Computes SLA metrics and performance durations.
     */
    public SlaMetrics computeSlaMetrics(AcademicIntervention intervention) {
        if (intervention == null) {
            return new SlaMetrics(null, null, null, null, "UNKNOWN", "UNKNOWN", "UNKNOWN");
        }

        Instant now = Instant.now();
        Instant assignedAt = intervention.getAssignedAt();

        Long timeToAckHours = null;
        if (assignedAt != null && intervention.getAcknowledgedAt() != null) {
            timeToAckHours = Duration.between(assignedAt, intervention.getAcknowledgedAt()).toHours();
        }

        Long timeToStartHours = null;
        if (assignedAt != null && intervention.getStartedAt() != null) {
            timeToStartHours = Duration.between(assignedAt, intervention.getStartedAt()).toHours();
        }

        Long timeToCompHours = null;
        if (assignedAt != null && intervention.getCompletedAt() != null) {
            timeToCompHours = Duration.between(assignedAt, intervention.getCompletedAt()).toHours();
        }

        Long overdueDurationHours = null;
        Instant due = intervention.getCompletionSlaDueAt() != null ? intervention.getCompletionSlaDueAt() : intervention.getDueDate();
        if (due != null && now.isAfter(due) && !intervention.getStatus().isTerminal()) {
            overdueDurationHours = Duration.between(due, now).toHours();
        }

        String ackStatus = evaluateSlaStatus(intervention.getAckSlaDueAt(), intervention.getAcknowledgedAt(), now);
        String startStatus = evaluateSlaStatus(intervention.getStartSlaDueAt(), intervention.getStartedAt(), now);
        String compStatus = evaluateSlaStatus(due, intervention.getCompletedAt(), now);

        return new SlaMetrics(
                timeToAckHours,
                timeToStartHours,
                timeToCompHours,
                overdueDurationHours,
                ackStatus,
                startStatus,
                compStatus
        );
    }

    private String evaluateSlaStatus(Instant slaDueAt, Instant completedAt, Instant now) {
        if (slaDueAt == null) return "NOT_SET";
        if (completedAt != null) {
            return completedAt.isBefore(slaDueAt) || completedAt.equals(slaDueAt) ? "ON_TIME" : "OVERDUE";
        }
        if (now.isAfter(slaDueAt)) {
            return "OVERDUE";
        }
        long hoursRemaining = Duration.between(now, slaDueAt).toHours();
        if (hoursRemaining <= 24) {
            return "DUE_SOON";
        }
        return "ON_TIME";
    }

    /**
     * Periodic or on-demand scan to update health for all active interventions.
     */
    public int refreshAllActiveInterventionHealth() {
        List<AcademicIntervention> active = interventionRepository.findAllActive(TERMINAL_STATUSES);
        int updated = 0;
        for (AcademicIntervention ai : active) {
            InterventionHealth newHealth = calculateHealth(ai);
            if (ai.getHealth() != newHealth) {
                ai.setHealth(newHealth);
                interventionRepository.save(ai);
                updated++;
            }
        }
        return updated;
    }
}
