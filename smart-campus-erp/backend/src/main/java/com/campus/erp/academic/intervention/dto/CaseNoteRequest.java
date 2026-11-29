package com.campus.erp.academic.intervention.dto;

import com.campus.erp.academic.intervention.NoteVisibility;
import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;

public record CaseNoteRequest(
        @JsonAlias("note")
        @NotBlank(message = "Notes are required")
        String notes,
        NoteVisibility visibility
) {}

