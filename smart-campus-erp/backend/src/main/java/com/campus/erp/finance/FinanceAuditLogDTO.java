package com.campus.erp.finance;

import java.time.Instant;
import java.util.UUID;

public class FinanceAuditLogDTO {

    private UUID id;
    private String actorUsername;
    private String entityType;
    private UUID entityId;
    private String action;
    private String oldValue;
    private String newValue;
    private String reason;
    private Instant createdAt;

    public FinanceAuditLogDTO() {}

    public FinanceAuditLogDTO(UUID id, String actorUsername, String entityType, UUID entityId, String action, String oldValue, String newValue, String reason, Instant createdAt) {
        this.id = id;
        this.actorUsername = actorUsername;
        this.entityType = entityType;
        this.entityId = entityId;
        this.action = action;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.reason = reason;
        this.createdAt = createdAt;
    }

    public static FinanceAuditLogDTO fromEntity(FinanceAuditLog fal) {
        if (fal == null) return null;
        return new FinanceAuditLogDTO(
            fal.getId(),
            fal.getActor() != null ? fal.getActor().getUsername() : "SYSTEM",
            fal.getEntityType(),
            fal.getEntityId(),
            fal.getAction(),
            fal.getOldValue(),
            fal.getNewValue(),
            fal.getReason(),
            fal.getCreatedAt()
        );
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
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
