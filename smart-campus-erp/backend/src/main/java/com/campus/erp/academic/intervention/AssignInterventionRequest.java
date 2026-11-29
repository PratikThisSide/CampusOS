package com.campus.erp.academic.intervention;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public class AssignInterventionRequest {

    @NotNull(message = "facultyId is required")
    private UUID facultyId;

    private Instant dueDate;

    private String notes;

    public AssignInterventionRequest() {}

    public AssignInterventionRequest(UUID facultyId, Instant dueDate, String notes) {
        this.facultyId = facultyId;
        this.dueDate = dueDate;
        this.notes = notes;
    }

    public UUID getFacultyId() { return facultyId; }
    public void setFacultyId(UUID facultyId) { this.facultyId = facultyId; }
    public Instant getDueDate() { return dueDate; }
    public void setDueDate(Instant dueDate) { this.dueDate = dueDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
