package com.campus.erp.finance;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class StudentFeeAssignmentDTO {

    private UUID id;
    private UUID studentId;
    private String enrollmentNo;
    private String studentName;
    private UUID feeStructureId;
    private String feeStructureName;
    private FeeType feeType;
    private BigDecimal originalAmount;
    private BigDecimal scholarshipAmount;
    private BigDecimal waiverAmount;
    private BigDecimal lateFee;
    private BigDecimal finalAmount;
    private BigDecimal paidAmount;
    private BigDecimal outstandingBalance;
    private InvoiceStatus status;
    private LocalDate dueDate;
    private Instant assignedAt;

    public StudentFeeAssignmentDTO() {}

    public StudentFeeAssignmentDTO(UUID id, UUID studentId, String enrollmentNo, String studentName, UUID feeStructureId, String feeStructureName, FeeType feeType, BigDecimal originalAmount, BigDecimal scholarshipAmount, BigDecimal waiverAmount, BigDecimal lateFee, BigDecimal finalAmount, BigDecimal paidAmount, BigDecimal outstandingBalance, InvoiceStatus status, LocalDate dueDate, Instant assignedAt) {
        this.id = id;
        this.studentId = studentId;
        this.enrollmentNo = enrollmentNo;
        this.studentName = studentName;
        this.feeStructureId = feeStructureId;
        this.feeStructureName = feeStructureName;
        this.feeType = feeType;
        this.originalAmount = originalAmount;
        this.scholarshipAmount = scholarshipAmount;
        this.waiverAmount = waiverAmount;
        this.lateFee = lateFee;
        this.finalAmount = finalAmount;
        this.paidAmount = paidAmount;
        this.outstandingBalance = outstandingBalance;
        this.status = status;
        this.dueDate = dueDate;
        this.assignedAt = assignedAt;
    }

    public static StudentFeeAssignmentDTO fromEntity(StudentFeeAssignment sfa) {
        if (sfa == null) return null;
        return new StudentFeeAssignmentDTO(
            sfa.getId(),
            sfa.getStudent() != null ? sfa.getStudent().getId() : null,
            sfa.getStudent() != null ? sfa.getStudent().getEnrollmentNo() : null,
            sfa.getStudent() != null ? sfa.getStudent().getFullName() : null,
            sfa.getFeeStructure() != null ? sfa.getFeeStructure().getId() : null,
            sfa.getFeeStructure() != null ? sfa.getFeeStructure().getName() : null,
            sfa.getFeeStructure() != null ? sfa.getFeeStructure().getFeeType() : null,
            sfa.getOriginalAmount(),
            sfa.getScholarshipAmount(),
            sfa.getWaiverAmount(),
            sfa.getLateFee(),
            sfa.getFinalAmount(),
            sfa.getPaidAmount(),
            sfa.getOutstandingBalance(),
            sfa.getStatus(),
            sfa.getDueDate(),
            sfa.getAssignedAt()
        );
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }
    public String getEnrollmentNo() { return enrollmentNo; }
    public void setEnrollmentNo(String enrollmentNo) { this.enrollmentNo = enrollmentNo; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public UUID getFeeStructureId() { return feeStructureId; }
    public void setFeeStructureId(UUID feeStructureId) { this.feeStructureId = feeStructureId; }
    public String getFeeStructureName() { return feeStructureName; }
    public void setFeeStructureName(String feeStructureName) { this.feeStructureName = feeStructureName; }
    public FeeType getFeeType() { return feeType; }
    public void setFeeType(FeeType feeType) { this.feeType = feeType; }
    public BigDecimal getOriginalAmount() { return originalAmount; }
    public void setOriginalAmount(BigDecimal originalAmount) { this.originalAmount = originalAmount; }
    public BigDecimal getScholarshipAmount() { return scholarshipAmount; }
    public void setScholarshipAmount(BigDecimal scholarshipAmount) { this.scholarshipAmount = scholarshipAmount; }
    public BigDecimal getWaiverAmount() { return waiverAmount; }
    public void setWaiverAmount(BigDecimal waiverAmount) { this.waiverAmount = waiverAmount; }
    public BigDecimal getLateFee() { return lateFee; }
    public void setLateFee(BigDecimal lateFee) { this.lateFee = lateFee; }
    public BigDecimal getFinalAmount() { return finalAmount; }
    public void setFinalAmount(BigDecimal finalAmount) { this.finalAmount = finalAmount; }
    public BigDecimal getPaidAmount() { return paidAmount; }
    public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }
    public BigDecimal getOutstandingBalance() { return outstandingBalance; }
    public void setOutstandingBalance(BigDecimal outstandingBalance) { this.outstandingBalance = outstandingBalance; }
    public InvoiceStatus getStatus() { return status; }
    public void setStatus(InvoiceStatus status) { this.status = status; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public Instant getAssignedAt() { return assignedAt; }
    public void setAssignedAt(Instant assignedAt) { this.assignedAt = assignedAt; }
}
