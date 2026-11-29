package com.campus.erp.placement;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class PlacementOfferDTO {
    private UUID id;
    private UUID applicationId;
    private UUID studentId;
    private String studentName;
    private String enrollmentNo;
    private String departmentName;
    private UUID companyId;
    private String companyName;
    private CompanyTier companyTier;
    private UUID driveId;
    private String jobRole;
    private String offerLetterUrl;
    private BigDecimal ctcLpa;
    private LocalDate joiningDate;
    private OfferStatus status;
    private String verifiedByUsername;
    private Instant verifiedAt;
    private Instant createdAt;

    public PlacementOfferDTO() {}

    public PlacementOfferDTO(PlacementOffer o) {
        this.id = o.getId();
        if (o.getApplication() != null) {
            this.applicationId = o.getApplication().getId();
        }
        if (o.getStudent() != null) {
            this.studentId = o.getStudent().getId();
            this.studentName = o.getStudent().getFullName();
            this.enrollmentNo = o.getStudent().getEnrollmentNo();
            if (o.getStudent().getDepartment() != null) {
                this.departmentName = o.getStudent().getDepartment().getName();
            }
        }
        if (o.getCompany() != null) {
            this.companyId = o.getCompany().getId();
            this.companyName = o.getCompany().getName();
            this.companyTier = o.getCompany().getTier();
        }
        if (o.getDrive() != null) {
            this.driveId = o.getDrive().getId();
            this.jobRole = o.getDrive().getJobRole();
        }
        this.offerLetterUrl = o.getOfferLetterUrl();
        this.ctcLpa = o.getCtcLpa();
        this.joiningDate = o.getJoiningDate();
        this.status = o.getStatus();
        if (o.getVerifiedBy() != null) {
            this.verifiedByUsername = o.getVerifiedBy().getUsername();
        }
        this.verifiedAt = o.getVerifiedAt();
        this.createdAt = o.getCreatedAt();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getApplicationId() { return applicationId; }
    public void setApplicationId(UUID applicationId) { this.applicationId = applicationId; }

    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getEnrollmentNo() { return enrollmentNo; }
    public void setEnrollmentNo(String enrollmentNo) { this.enrollmentNo = enrollmentNo; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public UUID getCompanyId() { return companyId; }
    public void setCompanyId(UUID companyId) { this.companyId = companyId; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public CompanyTier getCompanyTier() { return companyTier; }
    public void setCompanyTier(CompanyTier companyTier) { this.companyTier = companyTier; }

    public UUID getDriveId() { return driveId; }
    public void setDriveId(UUID driveId) { this.driveId = driveId; }

    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }

    public String getOfferLetterUrl() { return offerLetterUrl; }
    public void setOfferLetterUrl(String offerLetterUrl) { this.offerLetterUrl = offerLetterUrl; }

    public BigDecimal getCtcLpa() { return ctcLpa; }
    public void setCtcLpa(BigDecimal ctcLpa) { this.ctcLpa = ctcLpa; }

    public LocalDate getJoiningDate() { return joiningDate; }
    public void setJoiningDate(LocalDate joiningDate) { this.joiningDate = joiningDate; }

    public OfferStatus getStatus() { return status; }
    public void setStatus(OfferStatus status) { this.status = status; }

    public String getVerifiedByUsername() { return verifiedByUsername; }
    public void setVerifiedByUsername(String verifiedByUsername) { this.verifiedByUsername = verifiedByUsername; }

    public Instant getVerifiedAt() { return verifiedAt; }
    public void setVerifiedAt(Instant verifiedAt) { this.verifiedAt = verifiedAt; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
