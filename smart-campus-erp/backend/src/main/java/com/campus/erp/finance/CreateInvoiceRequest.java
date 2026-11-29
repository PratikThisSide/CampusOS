package com.campus.erp.finance;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class CreateInvoiceRequest {

    @NotNull(message = "Assignment ID is required")
    private UUID assignmentId;

    private BigDecimal customAmount;
    private LocalDate customDueDate;
    private String notes;

    public CreateInvoiceRequest() {}

    public CreateInvoiceRequest(UUID assignmentId) {
        this.assignmentId = assignmentId;
    }

    public UUID getAssignmentId() { return assignmentId; }
    public void setAssignmentId(UUID assignmentId) { this.assignmentId = assignmentId; }
    public BigDecimal getCustomAmount() { return customAmount; }
    public void setCustomAmount(BigDecimal customAmount) { this.customAmount = customAmount; }
    public LocalDate getCustomDueDate() { return customDueDate; }
    public void setCustomDueDate(LocalDate customDueDate) { this.customDueDate = customDueDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
