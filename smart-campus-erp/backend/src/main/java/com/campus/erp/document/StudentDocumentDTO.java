package com.campus.erp.document;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class StudentDocumentDTO {
    private UUID id;
    private UUID studentId;
    private String studentName;
    private String enrollmentNo;
    private String departmentCode;
    private String departmentName;
    private DocumentType documentType;
    private String documentTypeDisplayName;
    private String documentNumber;
    private String title;
    private String description;
    private String fileName;
    private String mimeType;
    private Long fileSize;
    private String academicYear;
    private Integer semester;
    private LocalDate issueDate;
    private LocalDate expiryDate;
    private Long daysUntilExpiry;
    private String expiryStatus;
    private DocumentStatus status;
    private String verificationCode;
    private String uploadedBy;
    private Instant uploadedAt;
    private String approvedBy;
    private Instant approvedAt;
    private Instant verifiedAt;
    private Instant revokedAt;
    private String rejectionReason;
    private Instant createdAt;

    public StudentDocumentDTO() {}

    public StudentDocumentDTO(StudentDocument doc) {
        this.id = doc.getId();
        if (doc.getStudent() != null) {
            this.studentId = doc.getStudent().getId();
            this.studentName = doc.getStudent().getFullName();
            this.enrollmentNo = doc.getStudent().getEnrollmentNo();
            if (doc.getStudent().getDepartment() != null) {
                this.departmentCode = doc.getStudent().getDepartment().getCode();
                this.departmentName = doc.getStudent().getDepartment().getName();
            }
        }
        this.documentType = doc.getDocumentType();
        this.documentTypeDisplayName = doc.getDocumentType() != null ? doc.getDocumentType().getDisplayName() : "";
        this.documentNumber = doc.getDocumentNumber();
        this.title = doc.getTitle();
        this.description = doc.getDescription();
        this.fileName = doc.getFileName();
        this.mimeType = doc.getMimeType();
        this.fileSize = doc.getFileSize();
        this.academicYear = doc.getAcademicYear();
        this.semester = doc.getSemester();
        this.issueDate = doc.getIssueDate();
        this.expiryDate = doc.getExpiryDate();
        if (this.expiryDate != null) {
            this.daysUntilExpiry = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), this.expiryDate);
            if (this.daysUntilExpiry <= 0) {
                this.expiryStatus = "EXPIRED";
            } else if (this.daysUntilExpiry <= 30) {
                this.expiryStatus = "EXPIRING_SOON";
            } else {
                this.expiryStatus = "VALID";
            }
        } else {
            this.daysUntilExpiry = null;
            this.expiryStatus = "PERMANENT";
        }
        this.status = doc.getStatus();
        this.verificationCode = doc.getVerificationCode();
        this.uploadedBy = doc.getUploadedBy();
        this.uploadedAt = doc.getUploadedAt();
        this.approvedBy = doc.getApprovedBy();
        this.approvedAt = doc.getApprovedAt();
        this.verifiedAt = doc.getVerifiedAt();
        this.revokedAt = doc.getRevokedAt();
        this.rejectionReason = doc.getRejectionReason();
        this.createdAt = doc.getCreatedAt();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getEnrollmentNo() { return enrollmentNo; }
    public void setEnrollmentNo(String enrollmentNo) { this.enrollmentNo = enrollmentNo; }
    public String getDepartmentCode() { return departmentCode; }
    public void setDepartmentCode(String departmentCode) { this.departmentCode = departmentCode; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public DocumentType getDocumentType() { return documentType; }
    public void setDocumentType(DocumentType documentType) { this.documentType = documentType; }
    public String getDocumentTypeDisplayName() { return documentTypeDisplayName; }
    public void setDocumentTypeDisplayName(String documentTypeDisplayName) { this.documentTypeDisplayName = documentTypeDisplayName; }
    public String getDocumentNumber() { return documentNumber; }
    public void setDocumentNumber(String documentNumber) { this.documentNumber = documentNumber; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }
    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }
    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }
    public LocalDate getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public Long getDaysUntilExpiry() { return daysUntilExpiry; }
    public void setDaysUntilExpiry(Long daysUntilExpiry) { this.daysUntilExpiry = daysUntilExpiry; }
    public String getExpiryStatus() { return expiryStatus; }
    public void setExpiryStatus(String expiryStatus) { this.expiryStatus = expiryStatus; }
    public DocumentStatus getStatus() { return status; }
    public void setStatus(DocumentStatus status) { this.status = status; }
    public String getVerificationCode() { return verificationCode; }
    public void setVerificationCode(String verificationCode) { this.verificationCode = verificationCode; }
    public String getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(String uploadedBy) { this.uploadedBy = uploadedBy; }
    public Instant getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(Instant uploadedAt) { this.uploadedAt = uploadedAt; }
    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }
    public Instant getApprovedAt() { return approvedAt; }
    public void setApprovedAt(Instant approvedAt) { this.approvedAt = approvedAt; }
    public Instant getVerifiedAt() { return verifiedAt; }
    public void setVerifiedAt(Instant verifiedAt) { this.verifiedAt = verifiedAt; }
    public Instant getRevokedAt() { return revokedAt; }
    public void setRevokedAt(Instant revokedAt) { this.revokedAt = revokedAt; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
