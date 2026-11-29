package com.campus.erp.academic.assessment;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.auth.User;
import com.campus.erp.course.Course;
import com.campus.erp.student.Student;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "student_assessment_marks", uniqueConstraints = {
    @UniqueConstraint(name = "uq_component_student_mark", columnNames = {"component_id", "student_id"})
})
public class StudentAssessmentMark {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "component_id", nullable = false)
    private AssessmentComponent component;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_term_id", nullable = false)
    private AcademicTerm academicTerm;

    @Column(name = "marks_obtained")
    private Double marksObtained;

    @NotNull(message = "Max marks is required")
    @Column(name = "max_marks", nullable = false)
    private Double maxMarks = 100.0;

    @Column(name = "percentage")
    private Double percentage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AssessmentMarkStatus status = AssessmentMarkStatus.DRAFT;

    @Column(length = 255)
    private String remarks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entered_by")
    private User enteredBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    public enum AssessmentMarkStatus {
        DRAFT,
        SUBMITTED,
        VERIFIED,
        LOCKED
    }

    public StudentAssessmentMark() {}

    public StudentAssessmentMark(AssessmentComponent component, Student student, Course course,
                                 AcademicTerm academicTerm, Double marksObtained, Double maxMarks,
                                 User enteredBy) {
        this.component = component;
        this.student = student;
        this.course = course;
        this.academicTerm = academicTerm;
        this.marksObtained = marksObtained;
        this.maxMarks = maxMarks != null ? maxMarks : 100.0;
        this.enteredBy = enteredBy;
        this.status = AssessmentMarkStatus.DRAFT;
        if (marksObtained != null && this.maxMarks > 0) {
            this.percentage = Math.round((marksObtained / this.maxMarks) * 10000.0) / 100.0;
        }
    }

    public UUID getId() { return id; }
    public AssessmentComponent getComponent() { return component; }
    public void setComponent(AssessmentComponent component) { this.component = component; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }
    public AcademicTerm getAcademicTerm() { return academicTerm; }
    public void setAcademicTerm(AcademicTerm academicTerm) { this.academicTerm = academicTerm; }
    public Double getMarksObtained() { return marksObtained; }
    public void setMarksObtained(Double marksObtained) {
        this.marksObtained = marksObtained;
        if (marksObtained != null && this.maxMarks != null && this.maxMarks > 0) {
            this.percentage = Math.round((marksObtained / this.maxMarks) * 10000.0) / 100.0;
        } else {
            this.percentage = null;
        }
    }
    public Double getMaxMarks() { return maxMarks; }
    public void setMaxMarks(Double maxMarks) { this.maxMarks = maxMarks; }
    public Double getPercentage() { return percentage; }
    public void setPercentage(Double percentage) { this.percentage = percentage; }
    public AssessmentMarkStatus getStatus() { return status; }
    public void setStatus(AssessmentMarkStatus status) { this.status = status; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public User getEnteredBy() { return enteredBy; }
    public void setEnteredBy(User enteredBy) { this.enteredBy = enteredBy; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
