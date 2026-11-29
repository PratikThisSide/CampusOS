package com.campus.erp.exam;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.student.Student;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "academic_progressions", uniqueConstraints = {
    @UniqueConstraint(name = "uq_student_term_progression", columnNames = {"student_id", "academic_term_id"})
})
public class AcademicProgression {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_term_id", nullable = false)
    private AcademicTerm academicTerm;

    @NotNull
    @Column(name = "current_semester", nullable = false)
    private Integer currentSemester;

    @NotNull
    @Column(name = "total_earned_credits", nullable = false)
    private Integer totalEarnedCredits = 0;

    @NotNull
    @Column(name = "required_credits", nullable = false)
    private Integer requiredCredits = 0;

    @NotNull
    @Column(name = "cumulative_cgpa", nullable = false)
    private Double cumulativeCgpa = 0.0;

    @NotNull
    @Column(name = "active_backlogs_count", nullable = false)
    private Integer activeBacklogsCount = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "progression_status", nullable = false, length = 30)
    private ProgressionStatus progressionStatus = ProgressionStatus.ELIGIBLE;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "calculated_at")
    private Instant calculatedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    public enum ProgressionStatus {
        ELIGIBLE,
        CONDITIONALLY_ELIGIBLE,
        AT_RISK,
        NOT_ELIGIBLE
    }

    public AcademicProgression() {}

    public AcademicProgression(Student student, AcademicTerm academicTerm, Integer currentSemester,
                               Integer totalEarnedCredits, Integer requiredCredits, Double cumulativeCgpa,
                               Integer activeBacklogsCount, ProgressionStatus progressionStatus, String remarks) {
        this.student = student;
        this.academicTerm = academicTerm;
        this.currentSemester = currentSemester;
        this.totalEarnedCredits = totalEarnedCredits != null ? totalEarnedCredits : 0;
        this.requiredCredits = requiredCredits != null ? requiredCredits : 0;
        this.cumulativeCgpa = cumulativeCgpa != null ? cumulativeCgpa : 0.0;
        this.activeBacklogsCount = activeBacklogsCount != null ? activeBacklogsCount : 0;
        this.progressionStatus = progressionStatus != null ? progressionStatus : ProgressionStatus.ELIGIBLE;
        this.remarks = remarks;
        this.calculatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public AcademicTerm getAcademicTerm() { return academicTerm; }
    public void setAcademicTerm(AcademicTerm academicTerm) { this.academicTerm = academicTerm; }
    public Integer getCurrentSemester() { return currentSemester; }
    public void setCurrentSemester(Integer currentSemester) { this.currentSemester = currentSemester; }
    public Integer getTotalEarnedCredits() { return totalEarnedCredits; }
    public void setTotalEarnedCredits(Integer totalEarnedCredits) { this.totalEarnedCredits = totalEarnedCredits; }
    public Integer getRequiredCredits() { return requiredCredits; }
    public void setRequiredCredits(Integer requiredCredits) { this.requiredCredits = requiredCredits; }
    public Double getCumulativeCgpa() { return cumulativeCgpa; }
    public void setCumulativeCgpa(Double cumulativeCgpa) { this.cumulativeCgpa = cumulativeCgpa; }
    public Integer getActiveBacklogsCount() { return activeBacklogsCount; }
    public void setActiveBacklogsCount(Integer activeBacklogsCount) { this.activeBacklogsCount = activeBacklogsCount; }
    public ProgressionStatus getProgressionStatus() { return progressionStatus; }
    public void setProgressionStatus(ProgressionStatus progressionStatus) { this.progressionStatus = progressionStatus; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public Instant getCalculatedAt() { return calculatedAt; }
    public void setCalculatedAt(Instant calculatedAt) { this.calculatedAt = calculatedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
