package com.campus.erp.placement;

import jakarta.validation.constraints.NotNull;

public class UpdateApplicationStageRequest {

    @NotNull(message = "Stage is required")
    private ApplicationStage stage;

    private String reason;

    public UpdateApplicationStageRequest() {}

    public ApplicationStage getStage() { return stage; }
    public void setStage(ApplicationStage stage) { this.stage = stage; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
