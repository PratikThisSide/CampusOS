package com.campus.erp.academic.intervention;

import java.util.UUID;

public class InterventionActionRequest {

    private String notes;
    private String reason;
    private UUID reassessmentId;

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public UUID getReassessmentId() { return reassessmentId; }
    public void setReassessmentId(UUID reassessmentId) { this.reassessmentId = reassessmentId; }
}
