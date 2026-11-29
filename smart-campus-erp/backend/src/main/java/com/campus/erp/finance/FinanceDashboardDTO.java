package com.campus.erp.finance;

import java.math.BigDecimal;
import java.util.List;

public class FinanceDashboardDTO {

    private BigDecimal totalBilled;
    private BigDecimal totalCollected;
    private BigDecimal totalOutstanding;
    private BigDecimal totalOverdue;
    private Double collectionRate;
    private long totalInvoices;
    private long paidInvoicesCount;
    private long pendingInvoicesCount;
    private long overdueInvoicesCount;
    private long totalTransactionsCount;
    private List<CollectionTrendDTO> monthlyTrend;
    private List<FeeCategoryBreakdownDTO> categoryBreakdown;
    private List<DepartmentCollectionDTO> departmentCollections;
    private List<OverdueStudentDTO> topOverdueStudents;
    private List<String> aiFinancialInsights;

    public FinanceDashboardDTO() {}

    public FinanceDashboardDTO(BigDecimal totalBilled, BigDecimal totalCollected, BigDecimal totalOutstanding, BigDecimal totalOverdue, Double collectionRate, long totalInvoices, long paidInvoicesCount, long pendingInvoicesCount, long overdueInvoicesCount, long totalTransactionsCount, List<CollectionTrendDTO> monthlyTrend, List<FeeCategoryBreakdownDTO> categoryBreakdown, List<DepartmentCollectionDTO> departmentCollections, List<OverdueStudentDTO> topOverdueStudents, List<String> aiFinancialInsights) {
        this.totalBilled = totalBilled;
        this.totalCollected = totalCollected;
        this.totalOutstanding = totalOutstanding;
        this.totalOverdue = totalOverdue;
        this.collectionRate = collectionRate;
        this.totalInvoices = totalInvoices;
        this.paidInvoicesCount = paidInvoicesCount;
        this.pendingInvoicesCount = pendingInvoicesCount;
        this.overdueInvoicesCount = overdueInvoicesCount;
        this.totalTransactionsCount = totalTransactionsCount;
        this.monthlyTrend = monthlyTrend;
        this.categoryBreakdown = categoryBreakdown;
        this.departmentCollections = departmentCollections;
        this.topOverdueStudents = topOverdueStudents;
        this.aiFinancialInsights = aiFinancialInsights;
    }

    public BigDecimal getTotalBilled() { return totalBilled; }
    public void setTotalBilled(BigDecimal totalBilled) { this.totalBilled = totalBilled; }
    public BigDecimal getTotalCollected() { return totalCollected; }
    public void setTotalCollected(BigDecimal totalCollected) { this.totalCollected = totalCollected; }
    public BigDecimal getTotalOutstanding() { return totalOutstanding; }
    public void setTotalOutstanding(BigDecimal totalOutstanding) { this.totalOutstanding = totalOutstanding; }
    public BigDecimal getTotalOverdue() { return totalOverdue; }
    public void setTotalOverdue(BigDecimal totalOverdue) { this.totalOverdue = totalOverdue; }
    public Double getCollectionRate() { return collectionRate; }
    public void setCollectionRate(Double collectionRate) { this.collectionRate = collectionRate; }
    public long getTotalInvoices() { return totalInvoices; }
    public void setTotalInvoices(long totalInvoices) { this.totalInvoices = totalInvoices; }
    public long getPaidInvoicesCount() { return paidInvoicesCount; }
    public void setPaidInvoicesCount(long paidInvoicesCount) { this.paidInvoicesCount = paidInvoicesCount; }
    public long getPendingInvoicesCount() { return pendingInvoicesCount; }
    public void setPendingInvoicesCount(long pendingInvoicesCount) { this.pendingInvoicesCount = pendingInvoicesCount; }
    public long getOverdueInvoicesCount() { return overdueInvoicesCount; }
    public void setOverdueInvoicesCount(long overdueInvoicesCount) { this.overdueInvoicesCount = overdueInvoicesCount; }
    public long getTotalTransactionsCount() { return totalTransactionsCount; }
    public void setTotalTransactionsCount(long totalTransactionsCount) { this.totalTransactionsCount = totalTransactionsCount; }
    public List<CollectionTrendDTO> getMonthlyTrend() { return monthlyTrend; }
    public void setMonthlyTrend(List<CollectionTrendDTO> monthlyTrend) { this.monthlyTrend = monthlyTrend; }
    public List<FeeCategoryBreakdownDTO> getCategoryBreakdown() { return categoryBreakdown; }
    public void setCategoryBreakdown(List<FeeCategoryBreakdownDTO> categoryBreakdown) { this.categoryBreakdown = categoryBreakdown; }
    public List<DepartmentCollectionDTO> getDepartmentCollections() { return departmentCollections; }
    public void setDepartmentCollections(List<DepartmentCollectionDTO> departmentCollections) { this.departmentCollections = departmentCollections; }
    public List<OverdueStudentDTO> getTopOverdueStudents() { return topOverdueStudents; }
    public void setTopOverdueStudents(List<OverdueStudentDTO> topOverdueStudents) { this.topOverdueStudents = topOverdueStudents; }
    public List<String> getAiFinancialInsights() { return aiFinancialInsights; }
    public void setAiFinancialInsights(List<String> aiFinancialInsights) { this.aiFinancialInsights = aiFinancialInsights; }
}
