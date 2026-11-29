package com.campus.erp.finance;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class FeeWaiverDTO {

    private UUID id;
    private UUID assignmentId;
    private UUID studentId;
    private String enrollmentNo;
    private String studentName;
    private BigDecimal amount;
    private String reason;
    private String approvedByUsername;
    private Instant approvedAt;

    public FeeWaiverDTO() {}

    public FeeWaiverDTO(UUID id, UUID assignmentId, UUID studentId, String enrollmentNo, String studentName, BigDecimal amount, String reason, String approvedByUsername, Instant approvedAt) {
        this.id = id;
        this.assignmentId = assignmentId;
        this.studentId = studentId;
        this.enrollmentNo = enrollmentNo;
        this.studentName = studentName;
        this.amount = amount;
        this.reason = reason;
        this.approvedByUsername = approvedByUsername;
        this.approvedAt = approvedAt;
    }

    public static FeeWaiverDTO fromEntity(FeeWaiver fw) {
        if (fw == null) return null;
        return new FeeWaiverDTO(
            fw.getId(),
            fw.getAssignment() != null ? fw.getAssignment().getId() : null,
            fw.getStudent() != null ? fw.getStudent().getId() : null,
            fw.getStudent() != null ? fw.getStudent().getEnrollmentNo() : null,
            fw.getStudent() != null ? fw.getStudent().getFullName() : null,
            fw.getAmount(),
            fw.getReason(),
            fw.getApprovedBy() != null ? fw.getApprovedBy().getUsername() : null,
            fw.getApprovedAt()
        );
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getAssignmentId() { return assignmentId; }
    public void setAssignmentId(UUID assignmentId) { this.assignmentId = assignmentId; }
    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }
    public String getEnrollmentNo() { return enrollmentNo; }
    public void setEnrollmentNo(String enrollmentNo) { this.enrollmentNo = enrollmentNo; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getApprovedByUsername() { return approvedByUsername; }
    public void setApprovedByUsername(String approvedByUsername) { this.approvedByUsername = approvedByUsername; }
    public Instant getApprovedAt() { return approvedAt; }
    public void setApprovedAt(Instant approvedAt) { this.approvedAt = approvedAt; }
}
