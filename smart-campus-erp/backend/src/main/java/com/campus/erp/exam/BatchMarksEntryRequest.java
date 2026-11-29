package com.campus.erp.exam;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class BatchMarksEntryRequest {

    @NotEmpty(message = "Marks rows cannot be empty")
    @Valid
    private List<MarksEntryRowDTO> rows;

    private String auditReason;

    public BatchMarksEntryRequest() {}

    public BatchMarksEntryRequest(List<MarksEntryRowDTO> rows) {
        this.rows = rows;
    }

    public List<MarksEntryRowDTO> getRows() { return rows; }
    public void setRows(List<MarksEntryRowDTO> rows) { this.rows = rows; }

    public String getAuditReason() { return auditReason; }
    public void setAuditReason(String auditReason) { this.auditReason = auditReason; }
}
