package com.campus.erp.academic.intervention;

import java.util.UUID;

public class InterventionRecommendationDTO {

    private InterventionType interventionType;
    private InterventionPriority priority;
    private String title;
    private String reason;
    private boolean mandatory;
    private boolean alreadyActive;
    private UUID existingInterventionId;

    public InterventionRecommendationDTO() {}

    public InterventionRecommendationDTO(
            InterventionType interventionType,
            InterventionPriority priority,
            String title,
            String reason,
            boolean mandatory,
            boolean alreadyActive,
            UUID existingInterventionId
    ) {
        this.interventionType = interventionType;
        this.priority = priority;
        this.title = title;
        this.reason = reason;
        this.mandatory = mandatory;
        this.alreadyActive = alreadyActive;
        this.existingInterventionId = existingInterventionId;
    }

    public InterventionType getInterventionType() { return interventionType; }
    public void setInterventionType(InterventionType interventionType) { this.interventionType = interventionType; }
    public InterventionPriority getPriority() { return priority; }
    public void setPriority(InterventionPriority priority) { this.priority = priority; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public boolean isMandatory() { return mandatory; }
    public void setMandatory(boolean mandatory) { this.mandatory = mandatory; }
    public boolean isAlreadyActive() { return alreadyActive; }
    public void setAlreadyActive(boolean alreadyActive) { this.alreadyActive = alreadyActive; }
    public UUID getExistingInterventionId() { return existingInterventionId; }
    public void setExistingInterventionId(UUID existingInterventionId) { this.existingInterventionId = existingInterventionId; }
}
