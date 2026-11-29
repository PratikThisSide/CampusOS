package com.campus.erp.exam;

import jakarta.validation.constraints.NotNull;

public class UpdateExamStatusRequest {

    @NotNull(message = "New exam status is required")
    private ExamStatus status;

    private String reason;

    public UpdateExamStatusRequest() {}

    public UpdateExamStatusRequest(ExamStatus status) {
        this.status = status;
    }

    public ExamStatus getStatus() { return status; }
    public void setStatus(ExamStatus status) { this.status = status; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
