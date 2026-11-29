package com.campus.erp.placement;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class CreateOfferRequest {

    @NotNull(message = "Application ID is required")
    private UUID applicationId;

    @NotNull(message = "CTC (LPA) is required")
    @DecimalMin(value = "0.01", message = "CTC must be greater than zero")
    private BigDecimal ctcLpa;

    private String offerLetterUrl;
    private LocalDate joiningDate;

    public CreateOfferRequest() {}

    public UUID getApplicationId() { return applicationId; }
    public void setApplicationId(UUID applicationId) { this.applicationId = applicationId; }

    public BigDecimal getCtcLpa() { return ctcLpa; }
    public void setCtcLpa(BigDecimal ctcLpa) { this.ctcLpa = ctcLpa; }

    public String getOfferLetterUrl() { return offerLetterUrl; }
    public void setOfferLetterUrl(String offerLetterUrl) { this.offerLetterUrl = offerLetterUrl; }

    public LocalDate getJoiningDate() { return joiningDate; }
    public void setJoiningDate(LocalDate joiningDate) { this.joiningDate = joiningDate; }
}
