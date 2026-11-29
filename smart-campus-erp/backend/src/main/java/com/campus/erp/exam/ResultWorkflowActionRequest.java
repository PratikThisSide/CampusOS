package com.campus.erp.exam;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ResultWorkflowActionRequest(
        @NotNull UUID examId,
        @NotBlank String action, // 'CALCULATE', 'SUBMIT', 'APPROVE', 'REJECT', 'REQUEST_CORRECTION', 'PUBLISH', 'LOCK'
        String reason
) {}
