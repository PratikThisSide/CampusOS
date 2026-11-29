package com.campus.erp.document;

public enum DocumentStatus {
    REQUESTED,
    PROCESSING,
    APPROVED,
    ISSUED,
    REVOKED,
    REJECTED;

    public boolean canTransitionTo(DocumentStatus target) {
        if (this == target) return true;
        return switch (this) {
            case REQUESTED -> target == PROCESSING || target == APPROVED || target == ISSUED || target == REJECTED;
            case PROCESSING -> target == APPROVED || target == ISSUED || target == REJECTED;
            case APPROVED -> target == ISSUED || target == REJECTED;
            case ISSUED -> target == REVOKED;
            case REVOKED, REJECTED -> false; // Terminal states
        };
    }
}
