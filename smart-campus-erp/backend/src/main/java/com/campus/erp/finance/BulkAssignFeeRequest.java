package com.campus.erp.finance;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class BulkAssignFeeRequest {

    @NotNull(message = "Fee structure ID is required")
    private UUID feeStructureId;

    private UUID departmentId;
    private Integer semester;
    private List<UUID> studentIds;
    private LocalDate customDueDate;

    public BulkAssignFeeRequest() {}

    public UUID getFeeStructureId() { return feeStructureId; }
    public void setFeeStructureId(UUID feeStructureId) { this.feeStructureId = feeStructureId; }
    public UUID getDepartmentId() { return departmentId; }
    public void setDepartmentId(UUID departmentId) { this.departmentId = departmentId; }
    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }
    public List<UUID> getStudentIds() { return studentIds; }
    public void setStudentIds(List<UUID> studentIds) { this.studentIds = studentIds; }
    public LocalDate getCustomDueDate() { return customDueDate; }
    public void setCustomDueDate(LocalDate customDueDate) { this.customDueDate = customDueDate; }
}
