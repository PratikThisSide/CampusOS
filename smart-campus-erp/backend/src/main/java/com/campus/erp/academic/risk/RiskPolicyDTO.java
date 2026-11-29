package com.campus.erp.academic.risk;

import java.time.LocalDate;
import java.util.UUID;

public class RiskPolicyDTO {
    private UUID id;
    private String policyVersion;
    private String name;
    private String description;
    private boolean active;
    private LocalDate effectiveDate;

    private Double cgpaWeight;
    private Double sgpaTrajectoryWeight;
    private Double backlogWeight;
    private Double creditProgressWeight;
    private Double progressionStatusWeight;
    private Double deteriorationWeight;

    private Double cgpaCriticalThreshold;
    private Double cgpaWarningThreshold;
    private Double sgpaCriticalDrop;
    private Double sgpaWarningDrop;
    private Integer backlogCriticalCount;
    private Integer backlogWarningCount;
    private Double creditCriticalRatio;
    private Double creditWarningRatio;

    private Double lowRiskMax;
    private Double moderateRiskMax;
    private Double highRiskMax;
    private Double criticalRiskMin;

    public static RiskPolicyDTO fromEntity(RiskPolicy p) {
        if (p == null) return null;
        RiskPolicyDTO dto = new RiskPolicyDTO();
        dto.id = p.getId();
        dto.policyVersion = p.getPolicyVersion();
        dto.name = p.getName();
        dto.description = p.getDescription();
        dto.active = p.isActive();
        dto.effectiveDate = p.getEffectiveDate();

        dto.cgpaWeight = p.getCgpaWeight();
        dto.sgpaTrajectoryWeight = p.getSgpaTrajectoryWeight();
        dto.backlogWeight = p.getBacklogWeight();
        dto.creditProgressWeight = p.getCreditProgressWeight();
        dto.progressionStatusWeight = p.getProgressionStatusWeight();
        dto.deteriorationWeight = p.getDeteriorationWeight();

        dto.cgpaCriticalThreshold = p.getCgpaCriticalThreshold();
        dto.cgpaWarningThreshold = p.getCgpaWarningThreshold();
        dto.sgpaCriticalDrop = p.getSgpaCriticalDrop();
        dto.sgpaWarningDrop = p.getSgpaWarningDrop();
        dto.backlogCriticalCount = p.getBacklogCriticalCount();
        dto.backlogWarningCount = p.getBacklogWarningCount();
        dto.creditCriticalRatio = p.getCreditCriticalRatio();
        dto.creditWarningRatio = p.getCreditWarningRatio();

        dto.lowRiskMax = p.getLowRiskMax();
        dto.moderateRiskMax = p.getModerateRiskMax();
        dto.highRiskMax = p.getHighRiskMax();
        dto.criticalRiskMin = p.getCriticalRiskMin();
        return dto;
    }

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
}
