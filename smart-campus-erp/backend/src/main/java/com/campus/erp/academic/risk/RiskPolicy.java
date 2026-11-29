package com.campus.erp.academic.risk;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "academic_risk_policies")
public class RiskPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "policy_version", nullable = false, unique = true, length = 20)
    private String policyVersion;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private boolean active = false;

    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    // Factor Weights (sum to 100.0)
    @Column(name = "cgpa_weight", nullable = false)
    private Double cgpaWeight = 25.0;

    @Column(name = "sgpa_trajectory_weight", nullable = false)
    private Double sgpaTrajectoryWeight = 20.0;

    @Column(name = "backlog_weight", nullable = false)
    private Double backlogWeight = 20.0;

    @Column(name = "credit_progress_weight", nullable = false)
    private Double creditProgressWeight = 15.0;

    @Column(name = "progression_status_weight", nullable = false)
    private Double progressionStatusWeight = 10.0;

    @Column(name = "deterioration_weight", nullable = false)
    private Double deteriorationWeight = 10.0;

    // Thresholds
    @Column(name = "cgpa_critical_threshold", nullable = false)
    private Double cgpaCriticalThreshold = 5.0;

    @Column(name = "cgpa_warning_threshold", nullable = false)
    private Double cgpaWarningThreshold = 6.5;

    @Column(name = "sgpa_critical_drop", nullable = false)
    private Double sgpaCriticalDrop = 1.5;

    @Column(name = "sgpa_warning_drop", nullable = false)
    private Double sgpaWarningDrop = 0.75;

    @Column(name = "backlog_critical_count", nullable = false)
    private Integer backlogCriticalCount = 3;

    @Column(name = "backlog_warning_count", nullable = false)
    private Integer backlogWarningCount = 1;

    @Column(name = "credit_critical_ratio", nullable = false)
    private Double creditCriticalRatio = 0.75;

    @Column(name = "credit_warning_ratio", nullable = false)
    private Double creditWarningRatio = 0.90;

    // Score Cutoffs
    @Column(name = "low_risk_max", nullable = false)
    private Double lowRiskMax = 24.99;

    @Column(name = "moderate_risk_max", nullable = false)
    private Double moderateRiskMax = 49.99;

    @Column(name = "high_risk_max", nullable = false)
    private Double highRiskMax = 74.99;

    @Column(name = "critical_risk_min", nullable = false)
    private Double criticalRiskMin = 75.00;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    public RiskPolicy() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getPolicyVersion() { return policyVersion; }
    public void setPolicyVersion(String policyVersion) { this.policyVersion = policyVersion; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDate getEffectiveDate() { return effectiveDate; }
    public void setEffectiveDate(LocalDate effectiveDate) { this.effectiveDate = effectiveDate; }

    public Double getCgpaWeight() { return cgpaWeight; }
    public void setCgpaWeight(Double cgpaWeight) { this.cgpaWeight = cgpaWeight; }

    public Double getSgpaTrajectoryWeight() { return sgpaTrajectoryWeight; }
    public void setSgpaTrajectoryWeight(Double sgpaTrajectoryWeight) { this.sgpaTrajectoryWeight = sgpaTrajectoryWeight; }

    public Double getBacklogWeight() { return backlogWeight; }
    public void setBacklogWeight(Double backlogWeight) { this.backlogWeight = backlogWeight; }

    public Double getCreditProgressWeight() { return creditProgressWeight; }
    public void setCreditProgressWeight(Double creditProgressWeight) { this.creditProgressWeight = creditProgressWeight; }

    public Double getProgressionStatusWeight() { return progressionStatusWeight; }
    public void setProgressionStatusWeight(Double progressionStatusWeight) { this.progressionStatusWeight = progressionStatusWeight; }

    public Double getDeteriorationWeight() { return deteriorationWeight; }
    public void setDeteriorationWeight(Double deteriorationWeight) { this.deteriorationWeight = deteriorationWeight; }

    public Double getCgpaCriticalThreshold() { return cgpaCriticalThreshold; }
    public void setCgpaCriticalThreshold(Double cgpaCriticalThreshold) { this.cgpaCriticalThreshold = cgpaCriticalThreshold; }

    public Double getCgpaWarningThreshold() { return cgpaWarningThreshold; }
    public void setCgpaWarningThreshold(Double cgpaWarningThreshold) { this.cgpaWarningThreshold = cgpaWarningThreshold; }

    public Double getSgpaCriticalDrop() { return sgpaCriticalDrop; }
    public void setSgpaCriticalDrop(Double sgpaCriticalDrop) { this.sgpaCriticalDrop = sgpaCriticalDrop; }

    public Double getSgpaWarningDrop() { return sgpaWarningDrop; }
    public void setSgpaWarningDrop(Double sgpaWarningDrop) { this.sgpaWarningDrop = sgpaWarningDrop; }

    public Integer getBacklogCriticalCount() { return backlogCriticalCount; }
    public void setBacklogCriticalCount(Integer backlogCriticalCount) { this.backlogCriticalCount = backlogCriticalCount; }

    public Integer getBacklogWarningCount() { return backlogWarningCount; }
    public void setBacklogWarningCount(Integer backlogWarningCount) { this.backlogWarningCount = backlogWarningCount; }

    public Double getCreditCriticalRatio() { return creditCriticalRatio; }
    public void setCreditCriticalRatio(Double creditCriticalRatio) { this.creditCriticalRatio = creditCriticalRatio; }

    public Double getCreditWarningRatio() { return creditWarningRatio; }
    public void setCreditWarningRatio(Double creditWarningRatio) { this.creditWarningRatio = creditWarningRatio; }

    public Double getLowRiskMax() { return lowRiskMax; }
    public void setLowRiskMax(Double lowRiskMax) { this.lowRiskMax = lowRiskMax; }

    public Double getModerateRiskMax() { return moderateRiskMax; }
    public void setModerateRiskMax(Double moderateRiskMax) { this.moderateRiskMax = moderateRiskMax; }

    public Double getHighRiskMax() { return highRiskMax; }
    public void setHighRiskMax(Double highRiskMax) { this.highRiskMax = highRiskMax; }

    public Double getCriticalRiskMin() { return criticalRiskMin; }
    public void setCriticalRiskMin(Double criticalRiskMin) { this.criticalRiskMin = criticalRiskMin; }

    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
