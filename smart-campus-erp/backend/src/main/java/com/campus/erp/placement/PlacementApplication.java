package com.campus.erp.placement;

import com.campus.erp.student.Student;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "placement_applications", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"drive_id", "student_id"})
})
public class PlacementApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "drive_id", nullable = false)
    private PlacementDrive drive;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "resume_url", length = 255)
    private String resumeUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "current_stage", nullable = false, length = 50)
    private ApplicationStage currentStage = ApplicationStage.APPLIED;

    @Column(name = "applied_at", nullable = false, updatable = false)
    private Instant appliedAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public PlacementApplication() {}

    public PlacementApplication(PlacementDrive drive, Student student, String resumeUrl, ApplicationStage currentStage) {
        this.drive = drive;
        this.student = student;
        this.resumeUrl = resumeUrl;
        this.currentStage = currentStage != null ? currentStage : ApplicationStage.APPLIED;
        this.appliedAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public PlacementDrive getDrive() { return drive; }
    public void setDrive(PlacementDrive drive) { this.drive = drive; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public String getResumeUrl() { return resumeUrl; }
    public void setResumeUrl(String resumeUrl) { this.resumeUrl = resumeUrl; }

    public ApplicationStage getCurrentStage() { return currentStage; }
    public void setCurrentStage(ApplicationStage currentStage) {
        this.currentStage = currentStage;
        this.updatedAt = Instant.now();
    }

    public Instant getAppliedAt() { return appliedAt; }
    public void setAppliedAt(Instant appliedAt) { this.appliedAt = appliedAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
