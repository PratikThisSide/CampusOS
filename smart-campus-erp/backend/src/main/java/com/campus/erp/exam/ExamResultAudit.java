package com.campus.erp.exam;

import com.campus.erp.auth.User;
import com.campus.erp.student.Student;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "exam_result_audits", indexes = {
    @Index(name = "idx_exam_audits_result", columnList = "result_id"),
    @Index(name = "idx_exam_audits_exam", columnList = "exam_id"),
    @Index(name = "idx_exam_audits_student", columnList = "student_id")
})
public class ExamResultAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "result_id")
    private ExamResult result;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_id", nullable = false)
    private Exam exam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_user_id")
    private User actorUser;

    @Column(name = "actor_username", nullable = false, length = 50)
    private String actorUsername;

    @Column(nullable = false, length = 50)
    private String action;

    @Column(name = "old_marks")
    private Double oldMarks;

    @Column(name = "new_marks")
    private Double newMarks;

    @Column(name = "old_grade", length = 10)
    private String oldGrade;

    @Column(name = "new_grade", length = 10)
    private String newGrade;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public ExamResultAudit() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public ExamResult getResult() { return result; }
    public void setResult(ExamResult result) { this.result = result; }

    public Exam getExam() { return exam; }
    public void setExam(Exam exam) { this.exam = exam; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public User getActorUser() { return actorUser; }
    public void setActorUser(User actorUser) { this.actorUser = actorUser; }

    public String getActorUsername() { return actorUsername; }
    public void setActorUsername(String actorUsername) { this.actorUsername = actorUsername; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public Double getOldMarks() { return oldMarks; }
    public void setOldMarks(Double oldMarks) { this.oldMarks = oldMarks; }

    public Double getNewMarks() { return newMarks; }
    public void setNewMarks(Double newMarks) { this.newMarks = newMarks; }

    public String getOldGrade() { return oldGrade; }
    public void setOldGrade(String oldGrade) { this.oldGrade = oldGrade; }

    public String getNewGrade() { return newGrade; }
    public void setNewGrade(String newGrade) { this.newGrade = newGrade; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
