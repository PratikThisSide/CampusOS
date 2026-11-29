package com.campus.erp.academic.risk;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.student.Student;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "academic_risk_assessments", indexes = {
    @Index(name = "idx_risk_assessment_student", columnList = "student_id, assessed_at DESC"),
    @Index(name = "idx_risk_assessment_level", columnList = "risk_level"),
    @Index(name = "idx_risk_assessment_term", columnList = "academic_term_id")
})
public class AcademicRiskAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_term_id")
    private AcademicTerm academicTerm;

    @NotNull
    @Min(0)
    @Max(100)
    @Column(name = "risk_score", nullable = false)
    private Double riskScore;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", nullable = false, length = 20)
    private RiskLevel riskLevel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id")
    private RiskPolicy policy;

    @NotNull
    @Column(name = "policy_version", nullable = false, length = 20)
    private String policyVersion;

    @NotNull
    @Column(name = "engine_version", nullable = false, length = 20)
    private String engineVersion = "1.0.0";

    @NotNull
    @Column(name = "assessed_at", nullable = false)
    private Instant assessedAt;

    @Column(name = "previous_score")
    private Double previousScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_level", length = 20)
    private RiskLevel previousLevel;

    @Column(name = "score_delta")
    private Double scoreDelta;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RiskTrend trend = RiskTrend.NEW_ASSESSMENT;

    @Column(name = "summary_notes", columnDefinition = "TEXT")
    private String summaryNotes;

    @OneToMany(mappedBy = "assessment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RiskFactorEvidence> factorEvidences = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    public AcademicRiskAssessment() {}

    public void addEvidence(RiskFactorEvidence evidence) {
        evidence.setAssessment(this);
        this.factorEvidences.add(evidence);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public AcademicTerm getAcademicTerm() { return academicTerm; }
    public void setAcademicTerm(AcademicTerm academicTerm) { this.academicTerm = academicTerm; }

    public Double getRiskScore() { return riskScore; }
    public void setRiskScore(Double riskScore) { this.riskScore = riskScore; }

    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel riskLevel) { this.riskLevel = riskLevel; }

    public RiskPolicy getPolicy() { return policy; }
    public void setPolicy(RiskPolicy policy) { this.policy = policy; }

    public String getPolicyVersion() { return policyVersion; }
    public void setPolicyVersion(String policyVersion) { this.policyVersion = policyVersion; }

    public String getEngineVersion() { return engineVersion; }
    public void setEngineVersion(String engineVersion) { this.engineVersion = engineVersion; }

    public Instant getAssessedAt() { return assessedAt; }
    public void setAssessedAt(Instant assessedAt) { this.assessedAt = assessedAt; }

    public Double getPreviousScore() { return previousScore; }
    public void setPreviousScore(Double previousScore) { this.previousScore = previousScore; }

    public RiskLevel getPreviousLevel() { return previousLevel; }
    public void setPreviousLevel(RiskLevel previousLevel) { this.previousLevel = previousLevel; }

    public Double getScoreDelta() { return scoreDelta; }
    public void setScoreDelta(Double scoreDelta) { this.scoreDelta = scoreDelta; }

    public RiskTrend getTrend() { return trend; }
    public void setTrend(RiskTrend trend) { this.trend = trend; }

    public String getSummaryNotes() { return summaryNotes; }
    public void setSummaryNotes(String summaryNotes) { this.summaryNotes = summaryNotes; }

    public List<RiskFactorEvidence> getFactorEvidences() { return factorEvidences; }
    public void setFactorEvidences(List<RiskFactorEvidence> factorEvidences) { this.factorEvidences = factorEvidences; }

    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
