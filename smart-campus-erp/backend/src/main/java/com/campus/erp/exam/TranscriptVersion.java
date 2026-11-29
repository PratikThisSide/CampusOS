package com.campus.erp.exam;

import com.campus.erp.auth.User;
import com.campus.erp.student.Student;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transcript_versions", uniqueConstraints = {
    @UniqueConstraint(name = "uq_student_transcript_version", columnNames = {"student_id", "version_number"}),
    @UniqueConstraint(name = "uq_transcript_verification_code", columnNames = {"verification_code"})
})
public class TranscriptVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @NotNull
    @Column(name = "version_number", nullable = false)
    private Integer versionNumber = 1;

    @NotBlank
    @Column(name = "verification_code", nullable = false, length = 64, unique = true)
    private String verificationCode;

    @NotBlank
    @Column(name = "sha256_hash", nullable = false, length = 64)
    private String sha256Hash;

    @NotNull
    @Column(name = "total_credits_attempted", nullable = false)
    private Integer totalCreditsAttempted = 0;

    @NotNull
    @Column(name = "total_credits_earned", nullable = false)
    private Integer totalCreditsEarned = 0;

    @NotNull
    @Column(nullable = false)
    private Double cgpa = 0.0;

    @Column(name = "overall_standing", nullable = false, length = 30)
    private String overallStanding = "GOOD";

    @Column(name = "is_official", nullable = false)
    private Boolean isOfficial = true;

    @Column(name = "is_invalidated", nullable = false)
    private Boolean isInvalidated = false;

    @Column(name = "invalidation_reason", columnDefinition = "TEXT")
    private String invalidationReason;

    @Column(name = "generated_at", nullable = false)
    private Instant generatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    public TranscriptVersion() {}

    public TranscriptVersion(Student student, Integer versionNumber, String verificationCode, String sha256Hash,
                             Integer totalCreditsAttempted, Integer totalCreditsEarned, Double cgpa,
                             String overallStanding, User createdBy) {
        this.student = student;
        this.versionNumber = versionNumber != null ? versionNumber : 1;
        this.verificationCode = verificationCode;
        this.sha256Hash = sha256Hash;
        this.totalCreditsAttempted = totalCreditsAttempted != null ? totalCreditsAttempted : 0;
        this.totalCreditsEarned = totalCreditsEarned != null ? totalCreditsEarned : 0;
        this.cgpa = cgpa != null ? cgpa : 0.0;
        this.overallStanding = overallStanding != null ? overallStanding : "GOOD";
        this.createdBy = createdBy;
        this.isOfficial = true;
        this.isInvalidated = false;
        this.generatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public Integer getVersionNumber() { return versionNumber; }
    public void setVersionNumber(Integer versionNumber) { this.versionNumber = versionNumber; }
    public String getVerificationCode() { return verificationCode; }
    public void setVerificationCode(String verificationCode) { this.verificationCode = verificationCode; }
    public String getSha256Hash() { return sha256Hash; }
    public void setSha256Hash(String sha256Hash) { this.sha256Hash = sha256Hash; }
    public Integer getTotalCreditsAttempted() { return totalCreditsAttempted; }
    public void setTotalCreditsAttempted(Integer totalCreditsAttempted) { this.totalCreditsAttempted = totalCreditsAttempted; }
    public Integer getTotalCreditsEarned() { return totalCreditsEarned; }
    public void setTotalCreditsEarned(Integer totalCreditsEarned) { this.totalCreditsEarned = totalCreditsEarned; }
    public Double getCgpa() { return cgpa; }
    public void setCgpa(Double cgpa) { this.cgpa = cgpa; }
    public String getOverallStanding() { return overallStanding; }
    public void setOverallStanding(String overallStanding) { this.overallStanding = overallStanding; }
    public Boolean getIsOfficial() { return isOfficial; }
    public void setIsOfficial(Boolean isOfficial) { this.isOfficial = isOfficial; }
    public Boolean getIsInvalidated() { return isInvalidated; }
    public void setIsInvalidated(Boolean isInvalidated) { this.isInvalidated = isInvalidated; }
    public String getInvalidationReason() { return invalidationReason; }
    public void setInvalidationReason(String invalidationReason) { this.invalidationReason = invalidationReason; }
    public Instant getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(Instant generatedAt) { this.generatedAt = generatedAt; }
    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }
    public Instant getCreatedAt() { return createdAt; }
}
