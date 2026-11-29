package com.campus.erp.academic.intervention;

public enum InterventionOutcome {
    IMPROVED,
    STABLE,
    DETERIORATED,
    UNRESOLVED,
    FAILED,
    INSUFFICIENT_DATA;

    public boolean isPositive() {
        return this == IMPROVED;
    }

    public boolean isNegative() {
        return this == DETERIORATED || this == FAILED;
    }
}
