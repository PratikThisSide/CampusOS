package com.campus.erp.academic.intervention;

public enum InterventionHealth {
    ON_TRACK,
    AT_RISK,
    OVERDUE,
    STALLED,
    ESCALATED,
    COMPLETED,
    RESOLVED;

    public boolean isHealthy() {
        return this == ON_TRACK || this == COMPLETED || this == RESOLVED;
    }

    public boolean requiresAttention() {
        return this == AT_RISK || this == OVERDUE || this == STALLED || this == ESCALATED;
    }
}
