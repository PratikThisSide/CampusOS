package com.campus.erp.placement;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class CreateDriveRequest {

    @NotNull(message = "Company ID is required")
    private UUID companyId;

    @NotBlank(message = "Academic year is required")
    private String academicYear;

    @NotBlank(message = "Job role is required")
    private String jobRole;

    private String jobDescription;

    @NotNull(message = "CTC (LPA) is required")
    @DecimalMin(value = "0.01", message = "CTC must be greater than zero")
    private BigDecimal ctcLpa;

    private BigDecimal minCgpa = new BigDecimal("6.00");
    private BigDecimal minAttendancePct = new BigDecimal("75.00");
    private Integer maxBacklogs = 0;
    private String eligibleDepartments = "ALL";

    @NotNull(message = "Drive date is required")
    private LocalDate driveDate;

    @NotNull(message = "Registration deadline is required")
    private Instant registrationDeadline;

    private DriveStatus status = DriveStatus.UPCOMING;

    public CreateDriveRequest() {}

    public UUID getCompanyId() { return companyId; }
    public void setCompanyId(UUID companyId) { this.companyId = companyId; }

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
}
