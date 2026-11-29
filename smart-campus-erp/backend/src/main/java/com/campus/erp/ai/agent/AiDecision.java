package com.campus.erp.ai.agent;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ai_decisions")
public class AiDecision {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "event_id", nullable = false)
    private UUID eventId;

    @Enumerated(EnumType.STRING)
    @Column(name = "decision_type", nullable = false)
    private AiDecisionType decisionType;

    @Column(nullable = false, length = 500)
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String reasoning;

    @Column
    private Double confidence;

    @Enumerated(EnumType.STRING)
    @Column(name = "autonomy_level", nullable = false)
    private AiAutonomyLevel autonomyLevel;

    @Column(name = "handler_name", nullable = false)
    private String handlerName;

    @Column(name = "ai_provider_used")
    private String aiProviderUsed;

    @Column(name = "ai_model_used")
    private String aiModelUsed;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public AiDecision() {}

    public AiDecision(UUID eventId, AiDecisionType decisionType, String summary, String reasoning, Double confidence, AiAutonomyLevel autonomyLevel, String handlerName) {
        this.eventId = eventId;
        this.decisionType = decisionType;
        this.summary = summary;
        this.reasoning = reasoning;
        this.confidence = confidence;
        this.autonomyLevel = autonomyLevel;
        this.handlerName = handlerName;
    }

    public AiDecision(UUID eventId, AiDecisionType decisionType, String summary, String reasoning, Double confidence, AiAutonomyLevel autonomyLevel, String handlerName, String aiProviderUsed, String aiModelUsed) {
        this(eventId, decisionType, summary, reasoning, confidence, autonomyLevel, handlerName);
        this.aiProviderUsed = aiProviderUsed;
        this.aiModelUsed = aiModelUsed;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getEventId() { return eventId; }
    public void setEventId(UUID eventId) { this.eventId = eventId; }
    public AiDecisionType getDecisionType() { return decisionType; }
    public void setDecisionType(AiDecisionType decisionType) { this.decisionType = decisionType; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getReasoning() { return reasoning; }
    public void setReasoning(String reasoning) { this.reasoning = reasoning; }
    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }
    public AiAutonomyLevel getAutonomyLevel() { return autonomyLevel; }
    public void setAutonomyLevel(AiAutonomyLevel autonomyLevel) { this.autonomyLevel = autonomyLevel; }
    public String getHandlerName() { return handlerName; }
    public void setHandlerName(String handlerName) { this.handlerName = handlerName; }
    public String getAiProviderUsed() { return aiProviderUsed; }
    public void setAiProviderUsed(String aiProviderUsed) { this.aiProviderUsed = aiProviderUsed; }
    public String getAiModelUsed() { return aiModelUsed; }
    public void setAiModelUsed(String aiModelUsed) { this.aiModelUsed = aiModelUsed; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
