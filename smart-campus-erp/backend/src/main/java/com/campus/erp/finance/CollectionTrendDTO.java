package com.campus.erp.finance;

import java.math.BigDecimal;

public class CollectionTrendDTO {

    private String period; // e.g., "Jan 2026", "2026-09"
    private BigDecimal billedAmount;
    private BigDecimal collectedAmount;
    private BigDecimal projectedAmount;

    public CollectionTrendDTO() {}

    public CollectionTrendDTO(String period, BigDecimal billedAmount, BigDecimal collectedAmount, BigDecimal projectedAmount) {
        this.period = period;
        this.billedAmount = billedAmount;
        this.collectedAmount = collectedAmount;
        this.projectedAmount = projectedAmount;
    }

    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }
    public BigDecimal getBilledAmount() { return billedAmount; }
    public void setBilledAmount(BigDecimal billedAmount) { this.billedAmount = billedAmount; }
    public BigDecimal getCollectedAmount() { return collectedAmount; }
    public void setCollectedAmount(BigDecimal collectedAmount) { this.collectedAmount = collectedAmount; }
    public BigDecimal getProjectedAmount() { return projectedAmount; }
    public void setProjectedAmount(BigDecimal projectedAmount) { this.projectedAmount = projectedAmount; }
}
