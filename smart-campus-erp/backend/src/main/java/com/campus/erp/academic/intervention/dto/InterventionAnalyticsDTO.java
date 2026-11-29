package com.campus.erp.academic.intervention.dto;

import com.campus.erp.academic.intervention.InterventionHealth;
import com.campus.erp.academic.intervention.InterventionOutcome;
import com.campus.erp.academic.intervention.InterventionPriority;
import com.campus.erp.academic.intervention.InterventionStatus;
import com.campus.erp.academic.intervention.InterventionType;

import java.util.Map;

public record InterventionAnalyticsDTO(
        long totalCases,
        long activeCases,
        long overdueCases,
        long stalledCases,
        long escalatedCases,
        long recurringCases,
        long resolvedCases,
        double averageResolutionTimeDays,
        double averageRiskScoreImprovement,
        double successRatePercentage,
        double recurrenceRatePercentage,
        Map<InterventionType, Long> byType,
        Map<InterventionStatus, Long> byStatus,
        Map<InterventionPriority, Long> byPriority,
        Map<InterventionHealth, Long> byHealth,
        Map<InterventionOutcome, Long> byOutcome,
        Map<String, Long> byDepartment
) {}
