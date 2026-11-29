package com.campus.erp.finance;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class PaymentDTO {

    private UUID id;
    private UUID invoiceId;
    private String invoiceNumber;
    private UUID studentId;
    private String enrollmentNo;
    private String studentName;
    private BigDecimal amount;
    private PaymentMethod paymentMethod;
    private String transactionReference;
    private PaymentStatus paymentStatus;
    private Instant paidAt;
    private String recordedByUsername;
    private String remarks;
    private String receiptNumber;

    public PaymentDTO() {}

    public PaymentDTO(UUID id, UUID invoiceId, String invoiceNumber, UUID studentId, String enrollmentNo, String studentName, BigDecimal amount, PaymentMethod paymentMethod, String transactionReference, PaymentStatus paymentStatus, Instant paidAt, String recordedByUsername, String remarks, String receiptNumber) {
        this.id = id;
        this.invoiceId = invoiceId;
        this.invoiceNumber = invoiceNumber;
        this.studentId = studentId;
        this.enrollmentNo = enrollmentNo;
        this.studentName = studentName;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.transactionReference = transactionReference;
        this.paymentStatus = paymentStatus;
        this.paidAt = paidAt;
        this.recordedByUsername = recordedByUsername;
        this.remarks = remarks;
        this.receiptNumber = receiptNumber;
    }

    public static PaymentDTO fromEntity(Payment p, String receiptNumber) {
        if (p == null) return null;
        return new PaymentDTO(
            p.getId(),
            p.getInvoice() != null ? p.getInvoice().getId() : null,
            p.getInvoice() != null ? p.getInvoice().getInvoiceNumber() : null,
            p.getStudent() != null ? p.getStudent().getId() : null,
            p.getStudent() != null ? p.getStudent().getEnrollmentNo() : null,
            p.getStudent() != null ? p.getStudent().getFullName() : null,
            p.getAmount(),
            p.getPaymentMethod(),
            p.getTransactionReference(),
            p.getPaymentStatus(),
            p.getPaidAt(),
            p.getRecordedBy() != null ? p.getRecordedBy().getUsername() : null,
            p.getRemarks(),
            receiptNumber
        );
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getInvoiceId() { return invoiceId; }
    public void setInvoiceId(UUID invoiceId) { this.invoiceId = invoiceId; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }
    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }
    public String getEnrollmentNo() { return enrollmentNo; }
    public void setEnrollmentNo(String enrollmentNo) { this.enrollmentNo = enrollmentNo; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getTransactionReference() { return transactionReference; }
    public void setTransactionReference(String transactionReference) { this.transactionReference = transactionReference; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }
    public Instant getPaidAt() { return paidAt; }
    public void setPaidAt(Instant paidAt) { this.paidAt = paidAt; }
    public String getRecordedByUsername() { return recordedByUsername; }
    public void setRecordedByUsername(String recordedByUsername) { this.recordedByUsername = recordedByUsername; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public String getReceiptNumber() { return receiptNumber; }
    public void setReceiptNumber(String receiptNumber) { this.receiptNumber = receiptNumber; }
}
