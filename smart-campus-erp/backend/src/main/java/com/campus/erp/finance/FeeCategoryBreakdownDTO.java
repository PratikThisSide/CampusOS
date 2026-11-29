package com.campus.erp.finance;

import java.math.BigDecimal;

public class FeeCategoryBreakdownDTO {

    private FeeType feeType;
    private String categoryName;
    private BigDecimal billedAmount;
    private BigDecimal collectedAmount;
    private BigDecimal outstandingAmount;
    private Double collectionPercentage;

    public FeeCategoryBreakdownDTO() {}

    public FeeCategoryBreakdownDTO(FeeType feeType, String categoryName, BigDecimal billedAmount, BigDecimal collectedAmount, BigDecimal outstandingAmount, Double collectionPercentage) {
        this.feeType = feeType;
        this.categoryName = categoryName;
        this.billedAmount = billedAmount;
        this.collectedAmount = collectedAmount;
        this.outstandingAmount = outstandingAmount;
        this.collectionPercentage = collectionPercentage;
    }

    public FeeType getFeeType() { return feeType; }
    public void setFeeType(FeeType feeType) { this.feeType = feeType; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public BigDecimal getBilledAmount() { return billedAmount; }
    public void setBilledAmount(BigDecimal billedAmount) { this.billedAmount = billedAmount; }
    public BigDecimal getCollectedAmount() { return collectedAmount; }
    public void setCollectedAmount(BigDecimal collectedAmount) { this.collectedAmount = collectedAmount; }
    public BigDecimal getOutstandingAmount() { return outstandingAmount; }
    public void setOutstandingAmount(BigDecimal outstandingAmount) { this.outstandingAmount = outstandingAmount; }
    public Double getCollectionPercentage() { return collectionPercentage; }
    public void setCollectionPercentage(Double collectionPercentage) { this.collectionPercentage = collectionPercentage; }
}
