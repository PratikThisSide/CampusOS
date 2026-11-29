package com.campus.erp.exam;

import com.campus.erp.auth.User;
import com.campus.erp.student.Student;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "exam_results", indexes = {
    @Index(name = "idx_exam_results_exam", columnList = "exam_id"),
    @Index(name = "idx_exam_results_student", columnList = "student_id"),
    @Index(name = "idx_exam_results_status", columnList = "result_status"),
    @Index(name = "idx_exam_results_grade", columnList = "grade")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uq_exam_student_result", columnNames = {"exam_id", "student_id"})
})
public class ExamResult {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_id", nullable = false)
    private Exam exam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "marks_obtained")
    private Double marksObtained;

    @Column(name = "max_marks", nullable = false)
    private Double maxMarks = 100.0;

    @Column
    private Double percentage;

    @Column(length = 10)
    private String grade;

    @Column(name = "grade_point")
    private Double gradePoint;

    @Enumerated(EnumType.STRING)
    @Column(name = "result_status", nullable = false, length = 20)
    private ResultStatus resultStatus = ResultStatus.PASS;

    @Column(length = 255)
    private String remarks;

    @Column(name = "attempt_number", nullable = false)
    private Integer attemptNumber = 1;

    @Column(name = "attempt_type", nullable = false, length = 20)
    private String attemptType = "CA";

    @Column(name = "attempt_flag", length = 10)
    private String attemptFlag;

    @Column(name = "is_cleared_backlog", nullable = false)
    private Boolean isClearedBacklog = false;

    @Column(name = "is_grade_improvement", nullable = false)
    private Boolean isGradeImprovement = false;

    @Column(name = "effective_for_cgpa", nullable = false)
    private Boolean effectiveForCgpa = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entered_by")
    private User enteredBy;

    @Column(name = "published_at")
    private Instant publishedAt;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    public ExamResult() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public Exam getExam() { return exam; }
    public void setExam(Exam exam) { this.exam = exam; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public Double getMarksObtained() { return marksObtained; }
    public void setMarksObtained(Double marksObtained) { this.marksObtained = marksObtained; }

    public Double getMaxMarks() { return maxMarks; }
    public void setMaxMarks(Double maxMarks) { this.maxMarks = maxMarks; }

    public Double getPercentage() { return percentage; }
    public void setPercentage(Double percentage) { this.percentage = percentage; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public Double getGradePoint() { return gradePoint; }
    public void setGradePoint(Double gradePoint) { this.gradePoint = gradePoint; }

    public ResultStatus getResultStatus() { return resultStatus; }
    public void setResultStatus(ResultStatus resultStatus) { this.resultStatus = resultStatus; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public User getEnteredBy() { return enteredBy; }
    public void setEnteredBy(User enteredBy) { this.enteredBy = enteredBy; }

    public Instant getPublishedAt() { return publishedAt; }
    public void setPublishedAt(Instant publishedAt) { this.publishedAt = publishedAt; }

    public Integer getAttemptNumber() { return attemptNumber; }
    public void setAttemptNumber(Integer attemptNumber) { this.attemptNumber = attemptNumber; }

    public String getAttemptType() { return attemptType; }
    public void setAttemptType(String attemptType) { this.attemptType = attemptType; }

    public String getAttemptFlag() { return attemptFlag; }
    public void setAttemptFlag(String attemptFlag) { this.attemptFlag = attemptFlag; }

    public Boolean getIsClearedBacklog() { return isClearedBacklog; }
    public void setIsClearedBacklog(Boolean isClearedBacklog) { this.isClearedBacklog = isClearedBacklog; }

    public Boolean getIsGradeImprovement() { return isGradeImprovement; }
    public void setIsGradeImprovement(Boolean isGradeImprovement) { this.isGradeImprovement = isGradeImprovement; }

    public Boolean getEffectiveForCgpa() { return effectiveForCgpa; }
    public void setEffectiveForCgpa(Boolean effectiveForCgpa) { this.effectiveForCgpa = effectiveForCgpa; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
