package com.campus.erp.exam;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "grading_policies", indexes = {
    @Index(name = "idx_grading_policies_grade", columnList = "grade", unique = true),
    @Index(name = "idx_grading_policies_percentage", columnList = "min_percentage, max_percentage")
})
public class GradingPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 10)
    private String grade;

    @Column(name = "min_percentage", nullable = false)
    private Double minPercentage;

    @Column(name = "max_percentage", nullable = false)
    private Double maxPercentage;

    @Column(name = "grade_point", nullable = false)
    private Double gradePoint;

    @Column(nullable = false, length = 100)
    private String description;

    @Column(name = "is_passing", nullable = false)
    private Boolean isPassing = true;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "policy_version", nullable = false, length = 20)
    private String policyVersion = "2024-V1";

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    public GradingPolicy() {}

    public GradingPolicy(String grade, Double minPercentage, Double maxPercentage, Double gradePoint, String description, Boolean isPassing) {
        this.grade = grade;
        this.minPercentage = minPercentage;
        this.maxPercentage = maxPercentage;
        this.gradePoint = gradePoint;
        this.description = description;
        this.isPassing = isPassing;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public Double getMinPercentage() { return minPercentage; }
    public void setMinPercentage(Double minPercentage) { this.minPercentage = minPercentage; }

    public Double getMaxPercentage() { return maxPercentage; }
    public void setMaxPercentage(Double maxPercentage) { this.maxPercentage = maxPercentage; }

    public Double getGradePoint() { return gradePoint; }
    public void setGradePoint(Double gradePoint) { this.gradePoint = gradePoint; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Boolean getIsPassing() { return isPassing; }
    public void setIsPassing(Boolean isPassing) { this.isPassing = isPassing; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public String getPolicyVersion() { return policyVersion; }
    public void setPolicyVersion(String policyVersion) { this.policyVersion = policyVersion; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
