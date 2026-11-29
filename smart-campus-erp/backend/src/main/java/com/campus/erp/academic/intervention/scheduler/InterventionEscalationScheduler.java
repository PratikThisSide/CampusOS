package com.campus.erp.academic.intervention.scheduler;

import com.campus.erp.academic.intervention.AcademicIntervention;
import com.campus.erp.academic.intervention.AcademicInterventionRepository;
import com.campus.erp.academic.intervention.AcademicInterventionService;
import com.campus.erp.academic.intervention.InterventionStatus;
import com.campus.erp.academic.intervention.notification.InterventionNotificationDispatcher;
import com.campus.erp.academic.intervention.policy.InterventionEscalationPolicy;
import com.campus.erp.academic.intervention.policy.InterventionEscalationPolicyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Component
public class InterventionEscalationScheduler {

    private static final Logger log = LoggerFactory.getLogger(InterventionEscalationScheduler.class);

    private final AcademicInterventionRepository interventionRepository;
    private final InterventionEscalationPolicyService policyService;
    private final InterventionNotificationDispatcher dispatcher;
    private final AcademicInterventionService interventionService;

    public record AutomationRunResult(
            int overdueNotified,
            int remindersSent,
            int autoEscalated
    ) {}

    public InterventionEscalationScheduler(
            AcademicInterventionRepository interventionRepository,
            InterventionEscalationPolicyService policyService,
            InterventionNotificationDispatcher dispatcher,
            AcademicInterventionService interventionService
    ) {
        this.interventionRepository = interventionRepository;
        this.policyService = policyService;
        this.dispatcher = dispatcher;
        this.interventionService = interventionService;
    }

    @Scheduled(cron = "${campus.intervention.escalation.cron:0 0 * * * *}")
    public void scheduledRun() {
        log.info("Starting scheduled intervention escalation & overdue automation check...");
        AutomationRunResult result = runAllAutomation();
        log.info("Completed intervention automation: overdue={}, reminders={}, autoEscalated={}",
                result.overdueNotified(), result.remindersSent(), result.autoEscalated());
    }

    public AutomationRunResult runAllAutomation() {
        InterventionEscalationPolicy policy = policyService.getActivePolicy();
        String dateBucket = LocalDate.now().toString();

        int overdueCount = processOverdue(policy, dateBucket);
        int reminderCount = processAcknowledgementReminders(policy, dateBucket);
        int escalatedCount = processEscalations(policy);

        return new AutomationRunResult(overdueCount, reminderCount, escalatedCount);
    }

    private int processOverdue(InterventionEscalationPolicy policy, String dateBucket) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(policy.getOverdueThresholdDays()));
        List<AcademicIntervention> overdue = interventionRepository.findOverdueInterventions(
                cutoff,
                Set.of(InterventionStatus.RESOLVED, InterventionStatus.CANCELLED)
        );

        int count = 0;
        for (AcademicIntervention ai : overdue) {
            boolean escalateToHod = ai.getDueDate() != null &&
                    Instant.now().isAfter(ai.getDueDate().plus(Duration.ofDays(policy.getEscalationDelayDays())));

            var dispatched = dispatcher.dispatchOverdueNotifications(ai, escalateToHod, dateBucket);
            if (!dispatched.isEmpty()) {
                count += dispatched.size();
            }
        }
        return count;
    }

    private int processAcknowledgementReminders(InterventionEscalationPolicy policy, String dateBucket) {
        Instant cutoff = Instant.now().minus(Duration.ofHours(policy.getAckReminderDelayHours()));
        List<AcademicIntervention> unacknowledged = interventionRepository.findUnacknowledgedInterventions(
                InterventionStatus.ASSIGNED,
                cutoff
        );

        int count = 0;
        for (AcademicIntervention ai : unacknowledged) {
            var dispatched = dispatcher.dispatchAcknowledgementReminders(ai, dateBucket);
            if (!dispatched.isEmpty()) {
                count += dispatched.size();
            }
        }
        return count;
    }

    private int processEscalations(InterventionEscalationPolicy policy) {
        if (policy.getEscalationDelayDays() <= 0) {
            return 0;
        }

        Instant cutoff = Instant.now().minus(Duration.ofDays(policy.getEscalationDelayDays()));
        List<AcademicIntervention> overdue = interventionRepository.findOverdueInterventions(
                cutoff,
                Set.of(InterventionStatus.RESOLVED, InterventionStatus.CANCELLED, InterventionStatus.ESCALATED)
        );

        int count = 0;
        for (AcademicIntervention ai : overdue) {
            try {
                interventionService.systemAutoEscalate(
                        ai.getId(),
                        "Automated escalation: intervention overdue beyond " + policy.getEscalationDelayDays() + " days policy threshold"
                );
                count++;
            } catch (Exception e) {
                log.error("Failed to auto-escalate intervention [{}]: {}", ai.getId(), e.getMessage());
            }
        }
        return count;
    }
}
