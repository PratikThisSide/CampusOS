package com.campus.erp.academic.risk;

import java.time.Instant;
import java.util.UUID;

public class RiskFactorEvidenceDTO {
    private UUID id;
    private RiskFactorType factorType;
    private String factorName;
    private String observedValue;
    private Double pointsContributed;
    private Double maxPossiblePoints;
    private RiskFactorSeverity severity;
    private String reason;
    private String metadataJson;
    private Instant createdAt;

    public static RiskFactorEvidenceDTO fromEntity(RiskFactorEvidence e) {
        if (e == null) return null;
        RiskFactorEvidenceDTO dto = new RiskFactorEvidenceDTO();
        dto.id = e.getId();
        dto.factorType = e.getFactorType();
        dto.factorName = e.getFactorName();
        dto.observedValue = e.getObservedValue();
        dto.pointsContributed = e.getPointsContributed();
        dto.maxPossiblePoints = e.getMaxPossiblePoints();
        dto.severity = e.getSeverity();
        dto.reason = e.getReason();
        dto.metadataJson = e.getMetadataJson();
        dto.createdAt = e.getCreatedAt();
        return dto;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public RiskFactorType getFactorType() { return factorType; }
    public void setFactorType(RiskFactorType factorType) { this.factorType = factorType; }
    public String getFactorName() { return factorName; }
    public void setFactorName(String factorName) { this.factorName = factorName; }
    public String getObservedValue() { return observedValue; }
    public void setObservedValue(String observedValue) { this.observedValue = observedValue; }
    public Double getPointsContributed() { return pointsContributed; }
    public void setPointsContributed(Double pointsContributed) { this.pointsContributed = pointsContributed; }
    public Double getMaxPossiblePoints() { return maxPossiblePoints; }
    public void setMaxPossiblePoints(Double maxPossiblePoints) { this.maxPossiblePoints = maxPossiblePoints; }
    public RiskFactorSeverity getSeverity() { return severity; }
    public void setSeverity(RiskFactorSeverity severity) { this.severity = severity; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getMetadataJson() { return metadataJson; }
    public void setMetadataJson(String metadataJson) { this.metadataJson = metadataJson; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
