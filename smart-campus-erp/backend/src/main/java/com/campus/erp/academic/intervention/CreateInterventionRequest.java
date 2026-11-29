package com.campus.erp.academic.intervention;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public class CreateInterventionRequest {

    @NotNull(message = "studentId is required")
    private UUID studentId;

    private UUID sourceAssessmentId;

    @NotNull(message = "interventionType is required")
    private InterventionType interventionType;

    @NotBlank(message = "title is required")
    private String title;

    private String description;

    private UUID assignedFacultyId;

    private Instant dueDate;

    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }
    public UUID getSourceAssessmentId() { return sourceAssessmentId; }
    public void setSourceAssessmentId(UUID sourceAssessmentId) { this.sourceAssessmentId = sourceAssessmentId; }
    public InterventionType getInterventionType() { return interventionType; }
    public void setInterventionType(InterventionType interventionType) { this.interventionType = interventionType; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public UUID getAssignedFacultyId() { return assignedFacultyId; }
    public void setAssignedFacultyId(UUID assignedFacultyId) { this.assignedFacultyId = assignedFacultyId; }
    public Instant getDueDate() { return dueDate; }
    public void setDueDate(Instant dueDate) { this.dueDate = dueDate; }
}
