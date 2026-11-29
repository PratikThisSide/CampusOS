package com.campus.erp.academic.risk;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "academic_risk_factor_evidences", indexes = {
    @Index(name = "idx_factor_evidence_assessment", columnList = "assessment_id")
})
public class RiskFactorEvidence {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assessment_id", nullable = false)
    private AcademicRiskAssessment assessment;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "factor_type", nullable = false, length = 30)
    private RiskFactorType factorType;

    @NotNull
    @Column(name = "factor_name", nullable = false, length = 100)
    private String factorName;

    @NotNull
    @Column(name = "observed_value", nullable = false)
    private String observedValue;

    @NotNull
    @Min(0)
    @Column(name = "points_contributed", nullable = false)
    private Double pointsContributed;

    @NotNull
    @Column(name = "max_possible_points", nullable = false)
    private Double maxPossiblePoints;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RiskFactorSeverity severity;

    @NotNull
    @Column(columnDefinition = "TEXT", nullable = false)
    private String reason;

    @Column(name = "metadata_json", columnDefinition = "TEXT")
    private String metadataJson;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    public RiskFactorEvidence() {}

    public RiskFactorEvidence(RiskFactorType factorType, String factorName, String observedValue,
                              Double pointsContributed, Double maxPossiblePoints,
                              RiskFactorSeverity severity, String reason, String metadataJson) {
        this.factorType = factorType;
        this.factorName = factorName;
        this.observedValue = observedValue;
        this.pointsContributed = pointsContributed;
        this.maxPossiblePoints = maxPossiblePoints;
        this.severity = severity;
        this.reason = reason;
        this.metadataJson = metadataJson;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public AcademicRiskAssessment getAssessment() { return assessment; }
    public void setAssessment(AcademicRiskAssessment assessment) { this.assessment = assessment; }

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
}
