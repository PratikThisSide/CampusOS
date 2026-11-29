package com.campus.erp.finance;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public class ApplyWaiverRequest {

    @NotNull(message = "Assignment ID is required")
    private UUID assignmentId;

    @NotNull(message = "Waiver amount is required")
    @DecimalMin(value = "0.01", message = "Waiver amount must be greater than zero")
    private BigDecimal amount;

    @NotBlank(message = "Waiver reason is required")
    private String reason;

    public ApplyWaiverRequest() {}

    public ApplyWaiverRequest(UUID assignmentId, BigDecimal amount, String reason) {
        this.assignmentId = assignmentId;
        this.amount = amount;
        this.reason = reason;
    }

    public UUID getAssignmentId() { return assignmentId; }
    public void setAssignmentId(UUID assignmentId) { this.assignmentId = assignmentId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
