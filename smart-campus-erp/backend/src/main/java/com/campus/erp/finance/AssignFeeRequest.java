package com.campus.erp.finance;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class AssignFeeRequest {

    @NotNull(message = "Student ID is required")
    private UUID studentId;

    @NotNull(message = "Fee structure ID is required")
    private UUID feeStructureId;

    private BigDecimal customOriginalAmount;
    private LocalDate customDueDate;

    public AssignFeeRequest() {}

    public AssignFeeRequest(UUID studentId, UUID feeStructureId) {
        this.studentId = studentId;
        this.feeStructureId = feeStructureId;
    }

    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }
    public UUID getFeeStructureId() { return feeStructureId; }
    public void setFeeStructureId(UUID feeStructureId) { this.feeStructureId = feeStructureId; }
    public BigDecimal getCustomOriginalAmount() { return customOriginalAmount; }
    public void setCustomOriginalAmount(BigDecimal customOriginalAmount) { this.customOriginalAmount = customOriginalAmount; }
    public LocalDate getCustomDueDate() { return customDueDate; }
    public void setCustomDueDate(LocalDate customDueDate) { this.customDueDate = customDueDate; }
}
