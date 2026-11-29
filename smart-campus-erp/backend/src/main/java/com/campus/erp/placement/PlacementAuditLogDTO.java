package com.campus.erp.placement;

import java.time.Instant;
import java.util.UUID;

public class PlacementAuditLogDTO {
    private UUID id;
    private UUID actorUserId;
    private String actorUsername;
    private String entityType;
    private UUID entityId;
    private String action;
    private String oldValue;
    private String newValue;
    private String reason;
    private Instant createdAt;

    public PlacementAuditLogDTO() {}

    public PlacementAuditLogDTO(PlacementAuditLog log) {
        this.id = log.getId();
        this.actorUserId = log.getActorUserId();
        this.actorUsername = log.getActorUsername();
        this.entityType = log.getEntityType();
        this.entityId = log.getEntityId();
        this.action = log.getAction();
        this.oldValue = log.getOldValue();
        this.newValue = log.getNewValue();
        this.reason = log.getReason();
        this.createdAt = log.getCreatedAt();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getActorUserId() { return actorUserId; }
    public void setActorUserId(UUID actorUserId) { this.actorUserId = actorUserId; }

    public String getActorUsername() { return actorUsername; }
    public void setActorUsername(String actorUsername) { this.actorUsername = actorUsername; }

    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType = entityType; }

    public UUID getEntityId() { return entityId; }
    public void setEntityId(UUID entityId) { this.entityId = entityId; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getOldValue() { return oldValue; }
    public void setOldValue(String oldValue) { this.oldValue = oldValue; }

    public String getNewValue() { return newValue; }
    public void setNewValue(String newValue) { this.newValue = newValue; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
