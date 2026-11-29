package com.campus.erp.exam;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.student.Student;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "student_semester_gpa", indexes = {
    @Index(name = "idx_sgpa_student", columnList = "student_id"),
    @Index(name = "idx_sgpa_term", columnList = "academic_term_id"),
    @Index(name = "idx_sgpa_standing", columnList = "standing")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uq_student_term_gpa", columnNames = {"student_id", "academic_term_id"})
})
public class StudentSemesterGpa {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_term_id", nullable = false)
    private AcademicTerm academicTerm;

    @Column(nullable = false)
    private Integer semester;

    @Column(name = "total_credits", nullable = false)
    private Integer totalCredits = 0;

    @Column(name = "earned_credits", nullable = false)
    private Integer earnedCredits = 0;

    @Column(nullable = false)
    private Double sgpa = 0.0;

    @Column(nullable = false)
    private Double cgpa = 0.0;

    @Column(name = "total_courses", nullable = false)
    private Integer totalCourses = 0;

    @Column(name = "passed_courses", nullable = false)
    private Integer passedCourses = 0;

    @Column(name = "failed_courses", nullable = false)
    private Integer failedCourses = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AcademicStanding standing = AcademicStanding.GOOD;

    @Column(name = "calculated_at")
    private Instant calculatedAt = Instant.now();

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    public StudentSemesterGpa() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public AcademicTerm getAcademicTerm() { return academicTerm; }
    public void setAcademicTerm(AcademicTerm academicTerm) { this.academicTerm = academicTerm; }

    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }

    public Integer getTotalCredits() { return totalCredits; }
    public void setTotalCredits(Integer totalCredits) { this.totalCredits = totalCredits; }

    public Integer getEarnedCredits() { return earnedCredits; }
    public void setEarnedCredits(Integer earnedCredits) { this.earnedCredits = earnedCredits; }

    public Double getSgpa() { return sgpa; }
    public void setSgpa(Double sgpa) { this.sgpa = sgpa; }

    public Double getCgpa() { return cgpa; }
    public void setCgpa(Double cgpa) { this.cgpa = cgpa; }

    public Integer getTotalCourses() { return totalCourses; }
    public void setTotalCourses(Integer totalCourses) { this.totalCourses = totalCourses; }

    public Integer getPassedCourses() { return passedCourses; }
    public void setPassedCourses(Integer passedCourses) { this.passedCourses = passedCourses; }

    public Integer getFailedCourses() { return failedCourses; }
    public void setFailedCourses(Integer failedCourses) { this.failedCourses = failedCourses; }

    public AcademicStanding getStanding() { return standing; }
    public void setStanding(AcademicStanding standing) { this.standing = standing; }

    public Instant getCalculatedAt() { return calculatedAt; }
    public void setCalculatedAt(Instant calculatedAt) { this.calculatedAt = calculatedAt; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
