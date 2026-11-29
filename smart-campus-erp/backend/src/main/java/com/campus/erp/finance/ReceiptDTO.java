package com.campus.erp.finance;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class ReceiptDTO {

    private UUID id;
    private String receiptNumber;
    private UUID paymentId;
    private String invoiceNumber;
    private UUID studentId;
    private String enrollmentNo;
    private String studentName;
    private String departmentName;
    private BigDecimal amountPaid;
    private PaymentMethod paymentMethod;
    private String transactionReference;
    private BigDecimal remainingBalance;
    private Instant generatedAt;
    private String notes;
    private String recordedByUsername;

    public ReceiptDTO() {}

    public ReceiptDTO(UUID id, String receiptNumber, UUID paymentId, String invoiceNumber, UUID studentId, String enrollmentNo, String studentName, String departmentName, BigDecimal amountPaid, PaymentMethod paymentMethod, String transactionReference, BigDecimal remainingBalance, Instant generatedAt, String notes, String recordedByUsername) {
        this.id = id;
        this.receiptNumber = receiptNumber;
        this.paymentId = paymentId;
        this.invoiceNumber = invoiceNumber;
        this.studentId = studentId;
        this.enrollmentNo = enrollmentNo;
        this.studentName = studentName;
        this.departmentName = departmentName;
        this.amountPaid = amountPaid;
        this.paymentMethod = paymentMethod;
        this.transactionReference = transactionReference;
        this.remainingBalance = remainingBalance;
        this.generatedAt = generatedAt;
        this.notes = notes;
        this.recordedByUsername = recordedByUsername;
    }

    public static ReceiptDTO fromEntity(Receipt r) {
        if (r == null) return null;
        Payment p = r.getPayment();
        Invoice inv = p != null ? p.getInvoice() : null;
        return new ReceiptDTO(
            r.getId(),
            r.getReceiptNumber(),
            p != null ? p.getId() : null,
            inv != null ? inv.getInvoiceNumber() : null,
            p != null && p.getStudent() != null ? p.getStudent().getId() : null,
            p != null && p.getStudent() != null ? p.getStudent().getEnrollmentNo() : null,
            p != null && p.getStudent() != null ? p.getStudent().getFullName() : null,
            p != null && p.getStudent() != null && p.getStudent().getDepartment() != null ? p.getStudent().getDepartment().getName() : null,
            p != null ? p.getAmount() : BigDecimal.ZERO,
            p != null ? p.getPaymentMethod() : null,
            p != null ? p.getTransactionReference() : null,
            inv != null ? inv.getOutstandingBalance() : BigDecimal.ZERO,
            r.getGeneratedAt(),
            r.getNotes(),
            p != null && p.getRecordedBy() != null ? p.getRecordedBy().getUsername() : null
        );
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getReceiptNumber() { return receiptNumber; }
    public void setReceiptNumber(String receiptNumber) { this.receiptNumber = receiptNumber; }
    public UUID getPaymentId() { return paymentId; }
    public void setPaymentId(UUID paymentId) { this.paymentId = paymentId; }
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
    public BigDecimal getAmountPaid() { return amountPaid; }
    public void setAmountPaid(BigDecimal amountPaid) { this.amountPaid = amountPaid; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getTransactionReference() { return transactionReference; }
    public void setTransactionReference(String transactionReference) { this.transactionReference = transactionReference; }
    public BigDecimal getRemainingBalance() { return remainingBalance; }
    public void setRemainingBalance(BigDecimal remainingBalance) { this.remainingBalance = remainingBalance; }
    public Instant getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(Instant generatedAt) { this.generatedAt = generatedAt; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getRecordedByUsername() { return recordedByUsername; }
    public void setRecordedByUsername(String recordedByUsername) { this.recordedByUsername = recordedByUsername; }
}
