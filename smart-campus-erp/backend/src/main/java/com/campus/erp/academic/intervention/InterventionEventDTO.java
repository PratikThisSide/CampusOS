package com.campus.erp.academic.intervention;

import java.time.Instant;
import java.util.UUID;

public class InterventionEventDTO {

    private UUID id;
    private UUID interventionId;
    private UUID actorId;
    private String actorRole;
    private String actorName;
    private InterventionStatus fromStatus;
    private InterventionStatus toStatus;
    private String action;
    private String notes;
    private NoteVisibility visibility;
    private Instant createdAt;

    public static InterventionEventDTO fromEntity(InterventionEvent e) {
        if (e == null) return null;
        InterventionEventDTO dto = new InterventionEventDTO();
        dto.id = e.getId();
        if (e.getIntervention() != null) {
            dto.interventionId = e.getIntervention().getId();
        }
        if (e.getActor() != null) {
            dto.actorId = e.getActor().getId();
        }
        dto.actorRole = e.getActorRole();
        dto.actorName = e.getActorName();
        dto.fromStatus = e.getFromStatus();
        dto.toStatus = e.getToStatus();
        dto.action = e.getAction();
        dto.notes = e.getNotes();
        dto.visibility = e.getVisibility();
        dto.createdAt = e.getCreatedAt();
        return dto;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getInterventionId() { return interventionId; }
    public void setInterventionId(UUID interventionId) { this.interventionId = interventionId; }
    public UUID getActorId() { return actorId; }
    public void setActorId(UUID actorId) { this.actorId = actorId; }
    public String getActorRole() { return actorRole; }
    public void setActorRole(String actorRole) { this.actorRole = actorRole; }
    public String getActorName() { return actorName; }
    public void setActorName(String actorName) { this.actorName = actorName; }
    public InterventionStatus getFromStatus() { return fromStatus; }
    public void setFromStatus(InterventionStatus fromStatus) { this.fromStatus = fromStatus; }
    public InterventionStatus getToStatus() { return toStatus; }
    public void setToStatus(InterventionStatus toStatus) { this.toStatus = toStatus; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public NoteVisibility getVisibility() { return visibility; }
    public void setVisibility(NoteVisibility visibility) { this.visibility = visibility; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
