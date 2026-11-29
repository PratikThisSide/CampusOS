package com.campus.erp.academic.intervention;

import com.campus.erp.academic.risk.RiskLevel;

public enum InterventionPriority {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL;

    public static InterventionPriority fromRiskLevel(RiskLevel riskLevel) {
        if (riskLevel == null) return LOW;
        return switch (riskLevel) {
            case LOW -> LOW;
            case MODERATE -> MEDIUM;
            case HIGH -> HIGH;
            case CRITICAL -> CRITICAL;
        };
    }
}
