package com.campus.erp.finance;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class OverdueStudentDTO {

    private UUID studentId;
    private String enrollmentNo;
    private String studentName;
    private String departmentName;
    private Integer semester;
    private String invoiceNumber;
    private String feeStructureName;
    private BigDecimal overdueAmount;
    private LocalDate dueDate;
    private long daysOverdue;
    private FinancialRiskLevel riskLevel;
    private List<String> riskFactors;

    public OverdueStudentDTO() {}

    public OverdueStudentDTO(UUID studentId, String enrollmentNo, String studentName, String departmentName, Integer semester, String invoiceNumber, String feeStructureName, BigDecimal overdueAmount, LocalDate dueDate, long daysOverdue, FinancialRiskLevel riskLevel, List<String> riskFactors) {
        this.studentId = studentId;
        this.enrollmentNo = enrollmentNo;
        this.studentName = studentName;
        this.departmentName = departmentName;
        this.semester = semester;
        this.invoiceNumber = invoiceNumber;
        this.feeStructureName = feeStructureName;
        this.overdueAmount = overdueAmount;
        this.dueDate = dueDate;
        this.daysOverdue = daysOverdue;
        this.riskLevel = riskLevel;
        this.riskFactors = riskFactors;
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
    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }
    public String getFeeStructureName() { return feeStructureName; }
    public void setFeeStructureName(String feeStructureName) { this.feeStructureName = feeStructureName; }
    public BigDecimal getOverdueAmount() { return overdueAmount; }
    public void setOverdueAmount(BigDecimal overdueAmount) { this.overdueAmount = overdueAmount; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public long getDaysOverdue() { return daysOverdue; }
    public void setDaysOverdue(long daysOverdue) { this.daysOverdue = daysOverdue; }
    public FinancialRiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(FinancialRiskLevel riskLevel) { this.riskLevel = riskLevel; }
    public List<String> getRiskFactors() { return riskFactors; }
    public void setRiskFactors(List<String> riskFactors) { this.riskFactors = riskFactors; }
}
