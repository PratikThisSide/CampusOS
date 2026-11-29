package com.campus.erp.finance;

import java.math.BigDecimal;
import java.util.UUID;

public class DepartmentCollectionDTO {

    private UUID departmentId;
    private String departmentName;
    private String departmentCode;
    private long totalStudents;
    private BigDecimal billedAmount;
    private BigDecimal collectedAmount;
    private BigDecimal outstandingAmount;
    private Double collectionPercentage;

    public DepartmentCollectionDTO() {}

    public DepartmentCollectionDTO(UUID departmentId, String departmentName, String departmentCode, long totalStudents, BigDecimal billedAmount, BigDecimal collectedAmount, BigDecimal outstandingAmount, Double collectionPercentage) {
        this.departmentId = departmentId;
        this.departmentName = departmentName;
        this.departmentCode = departmentCode;
        this.totalStudents = totalStudents;
        this.billedAmount = billedAmount;
        this.collectedAmount = collectedAmount;
        this.outstandingAmount = outstandingAmount;
        this.collectionPercentage = collectionPercentage;
    }

    public UUID getDepartmentId() { return departmentId; }
    public void setDepartmentId(UUID departmentId) { this.departmentId = departmentId; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public String getDepartmentCode() { return departmentCode; }
    public void setDepartmentCode(String departmentCode) { this.departmentCode = departmentCode; }
    public long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }
    public BigDecimal getBilledAmount() { return billedAmount; }
    public void setBilledAmount(BigDecimal billedAmount) { this.billedAmount = billedAmount; }
    public BigDecimal getCollectedAmount() { return collectedAmount; }
    public void setCollectedAmount(BigDecimal collectedAmount) { this.collectedAmount = collectedAmount; }
    public BigDecimal getOutstandingAmount() { return outstandingAmount; }
    public void setOutstandingAmount(BigDecimal outstandingAmount) { this.outstandingAmount = outstandingAmount; }
    public Double getCollectionPercentage() { return collectionPercentage; }
    public void setCollectionPercentage(Double collectionPercentage) { this.collectionPercentage = collectionPercentage; }
}
