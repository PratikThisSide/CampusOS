package com.campus.erp.timetable.ai;

import com.campus.erp.ai.agent.AiAutonomyLevel;
import jakarta.persistence.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "timetable_ai_configurations")
public class TimetableAiConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "automation_enabled", nullable = false)
    private boolean automationEnabled = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "autonomy_level", nullable = false, length = 30)
    private AiAutonomyLevel autonomyLevel = AiAutonomyLevel.AUTO_EXECUTE_LOW_RISK;

    @Column(name = "min_confidence_threshold", nullable = false, columnDefinition = "NUMERIC(3,2)")
    private Double minConfidenceThreshold = 0.75;

    @Column(name = "require_approval_for", length = 255)
    private String requireApprovalFor = "EXAM_PERIOD,CROSS_DEPARTMENT";

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @Column(name = "updated_by", length = 100)
    private String updatedBy = "SYSTEM";

    public TimetableAiConfig() {}

    public UUID getId() { return id; }
    public boolean isAutomationEnabled() { return automationEnabled; }
    public AiAutonomyLevel getAutonomyLevel() { return autonomyLevel; }
    public Double getMinConfidenceThreshold() { return minConfidenceThreshold; }
    public String getRequireApprovalFor() { return requireApprovalFor; }
    public Instant getUpdatedAt() { return updatedAt; }
    public String getUpdatedBy() { return updatedBy; }

    public void setAutomationEnabled(boolean automationEnabled) { this.automationEnabled = automationEnabled; }
    public void setAutonomyLevel(AiAutonomyLevel autonomyLevel) { this.autonomyLevel = autonomyLevel; }
    public void setMinConfidenceThreshold(Double minConfidenceThreshold) { this.minConfidenceThreshold = minConfidenceThreshold; }
    public void setRequireApprovalFor(String requireApprovalFor) { this.requireApprovalFor = requireApprovalFor; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }
}
