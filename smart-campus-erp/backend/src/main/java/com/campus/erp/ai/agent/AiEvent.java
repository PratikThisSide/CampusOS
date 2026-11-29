package com.campus.erp.ai.agent;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ai_events", indexes = {
    @Index(name = "idx_ai_events_idempotency", columnList = "idempotency_key", unique = true),
    @Index(name = "idx_ai_events_status", columnList = "status"),
    @Index(name = "idx_ai_events_created_at", columnList = "created_at")
})
public class AiEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private AiEventType eventType;

    @Column(name = "source_module", nullable = false)
    private String sourceModule;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AiEventSeverity severity = AiEventSeverity.INFO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AiEventStatus status = AiEventStatus.PENDING;

    @Column(name = "actor_id")
    private UUID actorId;

    @Column(name = "actor_username")
    private String actorUsername;

    @Column(name = "actor_role")
    private String actorRole;

    @Column(name = "target_entity_type")
    private String targetEntityType;

    @Column(name = "target_entity_id")
    private UUID targetEntityId;

    @Column(name = "idempotency_key", nullable = false, unique = true)
    private String idempotencyKey;

    @Column(columnDefinition = "TEXT")
    private String metadata;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    public AiEvent() {}

    public AiEvent(AiEventType eventType, String sourceModule, AiEventSeverity severity, String idempotencyKey) {
        this.eventType = eventType;
        this.sourceModule = sourceModule;
        this.severity = severity != null ? severity : AiEventSeverity.INFO;
        this.idempotencyKey = idempotencyKey;
    }

    public AiEvent(AiEventType eventType, String sourceModule, AiEventSeverity severity, String targetEntityType, UUID targetEntityId, String idempotencyKey, String metadata) {
        this(eventType, sourceModule, severity, idempotencyKey);
        this.targetEntityType = targetEntityType;
        this.targetEntityId = targetEntityId;
        this.metadata = metadata;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public AiEventType getEventType() { return eventType; }
    public void setEventType(AiEventType eventType) { this.eventType = eventType; }
    public String getSourceModule() { return sourceModule; }
    public void setSourceModule(String sourceModule) { this.sourceModule = sourceModule; }
    public AiEventSeverity getSeverity() { return severity; }
    public void setSeverity(AiEventSeverity severity) { this.severity = severity; }
    public AiEventStatus getStatus() { return status; }
    public void setStatus(AiEventStatus status) { this.status = status; }
    public UUID getActorId() { return actorId; }
    public void setActorId(UUID actorId) { this.actorId = actorId; }
    public String getActorUsername() { return actorUsername; }
    public void setActorUsername(String actorUsername) { this.actorUsername = actorUsername; }
    public String getActorRole() { return actorRole; }
    public void setActorRole(String actorRole) { this.actorRole = actorRole; }
    public String getTargetEntityType() { return targetEntityType; }
    public void setTargetEntityType(String targetEntityType) { this.targetEntityType = targetEntityType; }
    public UUID getTargetEntityId() { return targetEntityId; }
    public void setTargetEntityId(UUID targetEntityId) { this.targetEntityId = targetEntityId; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
    public String getMetadata() { return metadata; }
    public void setMetadata(String metadata) { this.metadata = metadata; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getProcessedAt() { return processedAt; }
    public void setProcessedAt(LocalDateTime processedAt) { this.processedAt = processedAt; }
}
