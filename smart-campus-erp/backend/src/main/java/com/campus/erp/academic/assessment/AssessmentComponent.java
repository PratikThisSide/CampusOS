package com.campus.erp.academic.assessment;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "assessment_components", uniqueConstraints = {
    @UniqueConstraint(name = "uq_scheme_component_name", columnNames = {"scheme_id", "name"})
})
public class AssessmentComponent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scheme_id", nullable = false)
    private AssessmentScheme scheme;

    @NotBlank(message = "Component name is required")
    @Column(nullable = false, length = 50)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "component_type", nullable = false, length = 30)
    private ComponentType componentType = ComponentType.INTERNAL;

    @NotNull(message = "Weightage is required")
    @Column(nullable = false)
    private Double weightage;

    @NotNull(message = "Maximum marks is required")
    @Column(name = "max_marks", nullable = false)
    private Double maxMarks = 100.0;

    @NotNull(message = "Passing marks is required")
    @Column(name = "passing_marks", nullable = false)
    private Double passingMarks = 40.0;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 1;

    @Column(name = "is_mandatory", nullable = false)
    private Boolean isMandatory = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    public enum ComponentType {
        INTERNAL,
        MIDTERM,
        ASSIGNMENT,
        PRACTICAL,
        PROJECT,
        VIVA,
        END_SEMESTER,
        OTHER
    }

    public AssessmentComponent() {}

    public AssessmentComponent(AssessmentScheme scheme, String name, ComponentType componentType,
                               Double weightage, Double maxMarks, Double passingMarks, Integer displayOrder) {
        this.scheme = scheme;
        this.name = name;
        this.componentType = componentType != null ? componentType : ComponentType.INTERNAL;
        this.weightage = weightage;
        this.maxMarks = maxMarks != null ? maxMarks : 100.0;
        this.passingMarks = passingMarks != null ? passingMarks : 40.0;
        this.displayOrder = displayOrder != null ? displayOrder : 1;
        this.isMandatory = true;
    }

    public UUID getId() { return id; }
    public AssessmentScheme getScheme() { return scheme; }
    public void setScheme(AssessmentScheme scheme) { this.scheme = scheme; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public ComponentType getComponentType() { return componentType; }
    public void setComponentType(ComponentType componentType) { this.componentType = componentType; }
    public Double getWeightage() { return weightage; }
    public void setWeightage(Double weightage) { this.weightage = weightage; }
    public Double getMaxMarks() { return maxMarks; }
    public void setMaxMarks(Double maxMarks) { this.maxMarks = maxMarks; }
    public Double getPassingMarks() { return passingMarks; }
    public void setPassingMarks(Double passingMarks) { this.passingMarks = passingMarks; }
    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }
    public Boolean getIsMandatory() { return isMandatory; }
    public void setIsMandatory(Boolean isMandatory) { this.isMandatory = isMandatory; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
