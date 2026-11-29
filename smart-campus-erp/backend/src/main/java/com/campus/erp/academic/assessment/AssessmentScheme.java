package com.campus.erp.academic.assessment;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.course.Course;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "assessment_schemes")
public class AssessmentScheme {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank(message = "Scheme name is required")
    @Column(nullable = false, length = 100)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id")
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_term_id")
    private AcademicTerm academicTerm;

    @Column(name = "program_id")
    private UUID programId;

    @NotNull
    @Column(name = "total_weight", nullable = false)
    private Double totalWeight = 100.0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SchemeStatus status = SchemeStatus.ACTIVE;

    @OneToMany(mappedBy = "scheme", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder ASC")
    private List<AssessmentComponent> components = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;

    public enum SchemeStatus {
        ACTIVE,
        INACTIVE,
        ARCHIVED
    }

    public AssessmentScheme() {}

    public AssessmentScheme(String name, Course course, AcademicTerm academicTerm, UUID programId, Double totalWeight) {
        this.name = name;
        this.course = course;
        this.academicTerm = academicTerm;
        this.programId = programId;
        this.totalWeight = totalWeight != null ? totalWeight : 100.0;
        this.status = SchemeStatus.ACTIVE;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }
    public AcademicTerm getAcademicTerm() { return academicTerm; }
    public void setAcademicTerm(AcademicTerm academicTerm) { this.academicTerm = academicTerm; }
    public UUID getProgramId() { return programId; }
    public void setProgramId(UUID programId) { this.programId = programId; }
    public Double getTotalWeight() { return totalWeight; }
    public void setTotalWeight(Double totalWeight) { this.totalWeight = totalWeight; }
    public SchemeStatus getStatus() { return status; }
    public void setStatus(SchemeStatus status) { this.status = status; }
    public List<AssessmentComponent> getComponents() { return components; }
    public void setComponents(List<AssessmentComponent> components) { this.components = components; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void addComponent(AssessmentComponent component) {
        components.add(component);
        component.setScheme(this);
    }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}
