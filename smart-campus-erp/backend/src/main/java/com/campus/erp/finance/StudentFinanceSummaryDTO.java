package com.campus.erp.finance;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class StudentFinanceSummaryDTO {

    private UUID studentId;
    private String enrollmentNo;
    private String studentName;
    private String departmentName;
    private Integer semester;
    private BigDecimal totalBilled;
    private BigDecimal totalPaid;
    private BigDecimal outstandingBalance;
    private BigDecimal overdueBalance;
    private LocalDate nextDueDate;
    private FinancialRiskLevel riskLevel;
    private List<InvoiceDTO> activeInvoices;
    private List<PaymentDTO> recentPayments;
    private List<ScholarshipDTO> activeScholarships;
    private List<FeeWaiverDTO> activeWaivers;
    private List<String> aiFinancialInsights;

    public StudentFinanceSummaryDTO() {}

    public StudentFinanceSummaryDTO(UUID studentId, String enrollmentNo, String studentName, String departmentName, Integer semester, BigDecimal totalBilled, BigDecimal totalPaid, BigDecimal outstandingBalance, BigDecimal overdueBalance, LocalDate nextDueDate, FinancialRiskLevel riskLevel, List<InvoiceDTO> activeInvoices, List<PaymentDTO> recentPayments, List<ScholarshipDTO> activeScholarships, List<FeeWaiverDTO> activeWaivers, List<String> aiFinancialInsights) {
        this.studentId = studentId;
        this.enrollmentNo = enrollmentNo;
        this.studentName = studentName;
        this.departmentName = departmentName;
        this.semester = semester;
        this.totalBilled = totalBilled;
        this.totalPaid = totalPaid;
        this.outstandingBalance = outstandingBalance;
        this.overdueBalance = overdueBalance;
        this.nextDueDate = nextDueDate;
        this.riskLevel = riskLevel;
        this.activeInvoices = activeInvoices;
        this.recentPayments = recentPayments;
        this.activeScholarships = activeScholarships;
        this.activeWaivers = activeWaivers;
        this.aiFinancialInsights = aiFinancialInsights;
    }

    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }
    public String getEnrollmentNo() { return enrollmentNo; }
    public void setEnrollmentNo(String enrollmentNo) { this.enrollmentNo = enrollmentNo; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }
    public BigDecimal getTotalBilled() { return totalBilled; }
    public void setTotalBilled(BigDecimal totalBilled) { this.totalBilled = totalBilled; }
    public BigDecimal getTotalPaid() { return totalPaid; }
    public void setTotalPaid(BigDecimal totalPaid) { this.totalPaid = totalPaid; }
    public BigDecimal getOutstandingBalance() { return outstandingBalance; }
    public void setOutstandingBalance(BigDecimal outstandingBalance) { this.outstandingBalance = outstandingBalance; }
    public BigDecimal getOverdueBalance() { return overdueBalance; }
    public void setOverdueBalance(BigDecimal overdueBalance) { this.overdueBalance = overdueBalance; }
    public LocalDate getNextDueDate() { return nextDueDate; }
    public void setNextDueDate(LocalDate nextDueDate) { this.nextDueDate = nextDueDate; }
    public FinancialRiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(FinancialRiskLevel riskLevel) { this.riskLevel = riskLevel; }
    public List<InvoiceDTO> getActiveInvoices() { return activeInvoices; }
    public void setActiveInvoices(List<InvoiceDTO> activeInvoices) { this.activeInvoices = activeInvoices; }
    public List<PaymentDTO> getRecentPayments() { return recentPayments; }
    public void setRecentPayments(List<PaymentDTO> recentPayments) { this.recentPayments = recentPayments; }
    public List<ScholarshipDTO> getActiveScholarships() { return activeScholarships; }
    public void setActiveScholarships(List<ScholarshipDTO> activeScholarships) { this.activeScholarships = activeScholarships; }
    public List<FeeWaiverDTO> getActiveWaivers() { return activeWaivers; }
    public void setActiveWaivers(List<FeeWaiverDTO> activeWaivers) { this.activeWaivers = activeWaivers; }
    public List<String> getAiFinancialInsights() { return aiFinancialInsights; }
    public void setAiFinancialInsights(List<String> aiFinancialInsights) { this.aiFinancialInsights = aiFinancialInsights; }
}
