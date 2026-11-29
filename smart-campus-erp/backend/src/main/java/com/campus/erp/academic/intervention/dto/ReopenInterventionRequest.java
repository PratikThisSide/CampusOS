package com.campus.erp.academic.intervention.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.UUID;

public record ReopenInterventionRequest(
        @JsonAlias({"reason", "recurrenceReason"})
        @NotBlank(message = "Recurrence reason is required")
        String recurrenceReason,

        @JsonAlias({"dueDate", "newDueDate"})
        Instant dueDate,

        UUID assignedFacultyId,

        @JsonAlias({"title", "newTitle"})
        String title
) {}

