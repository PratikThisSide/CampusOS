package com.campus.erp.academic.intervention;

public enum InterventionStatus {
    RECOMMENDED,
    ASSIGNED,
    ACKNOWLEDGED,
    IN_PROGRESS,
    COMPLETED,
    REASSESSED,
    RESOLVED,
    ESCALATED,
    CANCELLED;

    public boolean isTerminal() {
        return this == RESOLVED || this == CANCELLED;
    }
}
