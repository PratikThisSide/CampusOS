package com.campus.erp.finance;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class ScholarshipDTO {

    private UUID id;
    private UUID studentId;
    private String enrollmentNo;
    private String studentName;
    private String departmentName;
    private String name;
    private ScholarshipType type;
    private BigDecimal amount;
    private BigDecimal percentage;
    private LocalDate validFrom;
    private LocalDate validUntil;
    private String status;
    private String approvedByUsername;
    private Instant createdAt;

    public ScholarshipDTO() {}

    public ScholarshipDTO(UUID id, UUID studentId, String enrollmentNo, String studentName, String departmentName, String name, ScholarshipType type, BigDecimal amount, BigDecimal percentage, LocalDate validFrom, LocalDate validUntil, String status, String approvedByUsername, Instant createdAt) {
        this.id = id;
        this.studentId = studentId;
        this.enrollmentNo = enrollmentNo;
        this.studentName = studentName;
        this.departmentName = departmentName;
        this.name = name;
        this.type = type;
        this.amount = amount;
        this.percentage = percentage;
        this.validFrom = validFrom;
        this.validUntil = validUntil;
        this.status = status;
        this.approvedByUsername = approvedByUsername;
        this.createdAt = createdAt;
    }

    public static ScholarshipDTO fromEntity(Scholarship s) {
        if (s == null) return null;
        return new ScholarshipDTO(
            s.getId(),
            s.getStudent() != null ? s.getStudent().getId() : null,
            s.getStudent() != null ? s.getStudent().getEnrollmentNo() : null,
            s.getStudent() != null ? s.getStudent().getFullName() : null,
            s.getStudent() != null && s.getStudent().getDepartment() != null ? s.getStudent().getDepartment().getName() : null,
            s.getName(),
            s.getType(),
            s.getAmount(),
            s.getPercentage(),
            s.getValidFrom(),
            s.getValidUntil(),
            s.getStatus(),
            s.getApprovedBy() != null ? s.getApprovedBy().getUsername() : null,
            s.getCreatedAt()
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
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public ScholarshipType getType() { return type; }
    public void setType(ScholarshipType type) { this.type = type; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public BigDecimal getPercentage() { return percentage; }
    public void setPercentage(BigDecimal percentage) { this.percentage = percentage; }
    public LocalDate getValidFrom() { return validFrom; }
    public void setValidFrom(LocalDate validFrom) { this.validFrom = validFrom; }
    public LocalDate getValidUntil() { return validUntil; }
    public void setValidUntil(LocalDate validUntil) { this.validUntil = validUntil; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getApprovedByUsername() { return approvedByUsername; }
    public void setApprovedByUsername(String approvedByUsername) { this.approvedByUsername = approvedByUsername; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
