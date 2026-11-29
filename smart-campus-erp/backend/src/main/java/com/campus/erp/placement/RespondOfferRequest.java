package com.campus.erp.placement;

import jakarta.validation.constraints.NotNull;

public class RespondOfferRequest {

    @NotNull(message = "Offer response status is required")
    private OfferStatus status; // ACCEPTED or DECLINED

    private String reason;

    public RespondOfferRequest() {}

    public OfferStatus getStatus() { return status; }
    public void setStatus(OfferStatus status) { this.status = status; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
