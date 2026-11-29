package com.campus.erp.academic.intervention.service;

import com.campus.erp.academic.intervention.InterventionPriority;
import com.campus.erp.academic.risk.AcademicRiskAssessment;
import com.campus.erp.academic.risk.RiskFactorEvidence;
import com.campus.erp.academic.risk.RiskFactorType;
import com.campus.erp.academic.risk.RiskLevel;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Component
public class InterventionPriorityEngine {

    public record PriorityCalculationResult(
            InterventionPriority priority,
            double weightedScore,
            String calculationRationale
    ) {}

    /**
     * Deterministic priority calculation based on:
     * - risk level / score
     * - deterioration trend
     * - active backlogs count
     * - progression status
     * - overdue status
     * - previous failed interventions
     */
    public PriorityCalculationResult calculatePriority(
            AcademicRiskAssessment assessment,
            boolean isOverdue,
            boolean hasPreviousFailure,
            boolean isRecurring,
            Instant createdAt
    ) {
        if (assessment == null) {
            return new PriorityCalculationResult(InterventionPriority.MEDIUM, 50.0, "Default medium priority for unassessed case");
        }

        double score = assessment.getRiskScore() != null ? assessment.getRiskScore() : 50.0;
        RiskLevel level = assessment.getRiskLevel() != null ? assessment.getRiskLevel() : RiskLevel.MODERATE;

        int backlogCount = 0;
        boolean hasDeterioration = false;
        boolean hasProgressionBlock = false;

        List<RiskFactorEvidence> evidences = assessment.getFactorEvidences();
        if (evidences != null) {
            for (RiskFactorEvidence ev : evidences) {
                if (ev.getFactorType() == RiskFactorType.ACTIVE_BACKLOGS) {
                    try {
                        backlogCount = Integer.parseInt(ev.getObservedValue().replaceAll("[^0-9]", ""));
                    } catch (Exception ignored) {
                        if (ev.getPointsContributed() != null && ev.getPointsContributed() > 0) {
                            backlogCount = 1;
                        }
                    }
                } else if (ev.getFactorType() == RiskFactorType.PERFORMANCE_DETERIORATION || ev.getFactorType() == RiskFactorType.SGPA_TRAJECTORY) {
                    if (ev.getPointsContributed() != null && ev.getPointsContributed() > 3.0) {
                        hasDeterioration = true;
                    }
                } else if (ev.getFactorType() == RiskFactorType.PROGRESSION_STATUS) {
                    if (ev.getPointsContributed() != null && ev.getPointsContributed() > 5.0) {
                        hasProgressionBlock = true;
                    }
                }
            }
        }

        double priorityWeight = score * 0.50; // Base: 50% from risk score (0-50 pts)

        // Level bonus
        switch (level) {
            case CRITICAL -> priorityWeight += 25.0;
            case HIGH -> priorityWeight += 15.0;
            case MODERATE -> priorityWeight += 5.0;
            case LOW -> priorityWeight += 0.0;
        }

        // Backlog penalty (up to 10 pts)
        if (backlogCount >= 3) priorityWeight += 10.0;
        else if (backlogCount >= 1) priorityWeight += 5.0;

        // Deterioration penalty (up to 8 pts)
        if (hasDeterioration) priorityWeight += 8.0;

        // Progression block (up to 7 pts)
        if (hasProgressionBlock) priorityWeight += 7.0;

        // Overdue status (10 pts)
        if (isOverdue) priorityWeight += 10.0;

        // Previous failed intervention (10 pts)
        if (hasPreviousFailure) priorityWeight += 10.0;

        // Recurring risk pattern (8 pts)
        if (isRecurring) priorityWeight += 8.0;

        // Age factor: if case created > 14 days ago without completion
        if (createdAt != null) {
            long daysOld = Duration.between(createdAt, Instant.now()).toDays();
            if (daysOld >= 14) priorityWeight += 5.0;
        }

        InterventionPriority finalPriority;
        if (priorityWeight >= 75.0 || level == RiskLevel.CRITICAL) {
            finalPriority = InterventionPriority.CRITICAL;
        } else if (priorityWeight >= 55.0 || level == RiskLevel.HIGH) {
            finalPriority = InterventionPriority.HIGH;
        } else if (priorityWeight >= 30.0 || level == RiskLevel.MODERATE) {
            finalPriority = InterventionPriority.MEDIUM;
        } else {
            finalPriority = InterventionPriority.LOW;
        }

        StringBuilder rationale = new StringBuilder();
        rationale.append("Calculated Priority: ").append(finalPriority)
                .append(" (Weighted Index: ").append(String.format("%.1f", priorityWeight))
                .append(", RiskLevel: ").append(level)
                .append(", Score: ").append(score).append(")");
        if (backlogCount > 0) rationale.append(", Backlogs: ").append(backlogCount);
        if (hasDeterioration) rationale.append(", Deteriorating trend detected");
        if (isOverdue) rationale.append(", SLA Overdue");
        if (hasPreviousFailure) rationale.append(", Prior intervention failure");
        if (isRecurring) rationale.append(", Recurring risk pattern");

        return new PriorityCalculationResult(finalPriority, priorityWeight, rationale.toString());
    }
}
