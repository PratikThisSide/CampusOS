package com.campus.erp.placement;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class PlacementDriveDTO {
    private UUID id;
    private UUID companyId;
    private String companyName;
    private String companyCode;
    private CompanyTier companyTier;
    private String academicYear;
    private String jobRole;
    private String jobDescription;
    private BigDecimal ctcLpa;
    private BigDecimal minCgpa;
    private BigDecimal minAttendancePct;
    private Integer maxBacklogs;
    private String eligibleDepartments;
    private LocalDate driveDate;
    private Instant registrationDeadline;
    private DriveStatus status;
    private long totalApplicants;
    private Instant createdAt;

    public PlacementDriveDTO() {}

    public PlacementDriveDTO(PlacementDrive d) {
        this.id = d.getId();
        if (d.getCompany() != null) {
            this.companyId = d.getCompany().getId();
            this.companyName = d.getCompany().getName();
            this.companyCode = d.getCompany().getCode();
            this.companyTier = d.getCompany().getTier();
        }
        this.academicYear = d.getAcademicYear();
        this.jobRole = d.getJobRole();
        this.jobDescription = d.getJobDescription();
        this.ctcLpa = d.getCtcLpa();
        this.minCgpa = d.getMinCgpa();
        this.minAttendancePct = d.getMinAttendancePct();
        this.maxBacklogs = d.getMaxBacklogs();
        this.eligibleDepartments = d.getEligibleDepartments();
        this.driveDate = d.getDriveDate();
        this.registrationDeadline = d.getRegistrationDeadline();
        this.status = d.getStatus();
        this.createdAt = d.getCreatedAt();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getCompanyId() { return companyId; }
    public void setCompanyId(UUID companyId) { this.companyId = companyId; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getCompanyCode() { return companyCode; }
    public void setCompanyCode(String companyCode) { this.companyCode = companyCode; }

    public CompanyTier getCompanyTier() { return companyTier; }
    public void setCompanyTier(CompanyTier companyTier) { this.companyTier = companyTier; }

    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }

    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }

    public String getJobDescription() { return jobDescription; }
    public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }

    public BigDecimal getCtcLpa() { return ctcLpa; }
    public void setCtcLpa(BigDecimal ctcLpa) { this.ctcLpa = ctcLpa; }

    public BigDecimal getMinCgpa() { return minCgpa; }
    public void setMinCgpa(BigDecimal minCgpa) { this.minCgpa = minCgpa; }

    public BigDecimal getMinAttendancePct() { return minAttendancePct; }
    public void setMinAttendancePct(BigDecimal minAttendancePct) { this.minAttendancePct = minAttendancePct; }

    public Integer getMaxBacklogs() { return maxBacklogs; }
    public void setMaxBacklogs(Integer maxBacklogs) { this.maxBacklogs = maxBacklogs; }

    public String getEligibleDepartments() { return eligibleDepartments; }
    public void setEligibleDepartments(String eligibleDepartments) { this.eligibleDepartments = eligibleDepartments; }

    public LocalDate getDriveDate() { return driveDate; }
    public void setDriveDate(LocalDate driveDate) { this.driveDate = driveDate; }

    public Instant getRegistrationDeadline() { return registrationDeadline; }
    public void setRegistrationDeadline(Instant registrationDeadline) { this.registrationDeadline = registrationDeadline; }

    public DriveStatus getStatus() { return status; }
    public void setStatus(DriveStatus status) { this.status = status; }

    public long getTotalApplicants() { return totalApplicants; }
    public void setTotalApplicants(long totalApplicants) { this.totalApplicants = totalApplicants; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
