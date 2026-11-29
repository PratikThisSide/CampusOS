package com.campus.erp.finance;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class InvoiceDTO {

    private UUID id;
    private String invoiceNumber;
    private UUID studentId;
    private String enrollmentNo;
    private String studentName;
    private String departmentName;
    private UUID assignmentId;
    private String feeStructureName;
    private FeeType feeType;
    private BigDecimal amount;
    private BigDecimal paidAmount;
    private BigDecimal outstandingBalance;
    private LocalDate dueDate;
    private InvoiceStatus status;
    private Instant issuedAt;
    private Instant paidAt;
    private String notes;

    public InvoiceDTO() {}

    public InvoiceDTO(UUID id, String invoiceNumber, UUID studentId, String enrollmentNo, String studentName, String departmentName, UUID assignmentId, String feeStructureName, FeeType feeType, BigDecimal amount, BigDecimal paidAmount, BigDecimal outstandingBalance, LocalDate dueDate, InvoiceStatus status, Instant issuedAt, Instant paidAt, String notes) {
        this.id = id;
        this.invoiceNumber = invoiceNumber;
        this.studentId = studentId;
        this.enrollmentNo = enrollmentNo;
        this.studentName = studentName;
        this.departmentName = departmentName;
        this.assignmentId = assignmentId;
        this.feeStructureName = feeStructureName;
        this.feeType = feeType;
        this.amount = amount;
        this.paidAmount = paidAmount;
        this.outstandingBalance = outstandingBalance;
        this.dueDate = dueDate;
        this.status = status;
        this.issuedAt = issuedAt;
        this.paidAt = paidAt;
        this.notes = notes;
    }

    public static InvoiceDTO fromEntity(Invoice inv) {
        if (inv == null) return null;
        StudentFeeAssignment asg = inv.getAssignment();
        FeeStructure fs = asg != null ? asg.getFeeStructure() : null;
        return new InvoiceDTO(
            inv.getId(),
            inv.getInvoiceNumber(),
            inv.getStudent() != null ? inv.getStudent().getId() : null,
            inv.getStudent() != null ? inv.getStudent().getEnrollmentNo() : null,
            inv.getStudent() != null ? inv.getStudent().getFullName() : null,
            inv.getStudent() != null && inv.getStudent().getDepartment() != null ? inv.getStudent().getDepartment().getName() : null,
            asg != null ? asg.getId() : null,
            fs != null ? fs.getName() : null,
            fs != null ? fs.getFeeType() : null,
            inv.getAmount(),
            inv.getPaidAmount(),
            inv.getOutstandingBalance(),
            inv.getDueDate(),
            inv.getStatus(),
            inv.getIssuedAt(),
            inv.getPaidAt(),
            inv.getNotes()
        );
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }
    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }
    public String getEnrollmentNo() { return enrollmentNo; }
    public void setEnrollmentNo(String enrollmentNo) { this.enrollmentNo = enrollmentNo; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public UUID getAssignmentId() { return assignmentId; }
    public void setAssignmentId(UUID assignmentId) { this.assignmentId = assignmentId; }
    public String getFeeStructureName() { return feeStructureName; }
    public void setFeeStructureName(String feeStructureName) { this.feeStructureName = feeStructureName; }
    public FeeType getFeeType() { return feeType; }
    public void setFeeType(FeeType feeType) { this.feeType = feeType; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public BigDecimal getPaidAmount() { return paidAmount; }
    public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }
    public BigDecimal getOutstandingBalance() { return outstandingBalance; }
    public void setOutstandingBalance(BigDecimal outstandingBalance) { this.outstandingBalance = outstandingBalance; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public InvoiceStatus getStatus() { return status; }
    public void setStatus(InvoiceStatus status) { this.status = status; }
    public Instant getIssuedAt() { return issuedAt; }
    public void setIssuedAt(Instant issuedAt) { this.issuedAt = issuedAt; }
    public Instant getPaidAt() { return paidAt; }
    public void setPaidAt(Instant paidAt) { this.paidAt = paidAt; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
