package com.campus.erp.placement;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "placement_drives")
public class PlacementDrive {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(name = "academic_year", nullable = false, length = 20)
    private String academicYear;

    @Column(name = "job_role", nullable = false, length = 150)
    private String jobRole;

    @Column(name = "job_description", columnDefinition = "TEXT")
    private String jobDescription;

    @Column(name = "ctc_lpa", nullable = false, precision = 8, scale = 2)
    private BigDecimal ctcLpa;

    @Column(name = "min_cgpa", nullable = false, precision = 3, scale = 2)
    private BigDecimal minCgpa = new BigDecimal("6.00");

    @Column(name = "min_attendance_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal minAttendancePct = new BigDecimal("75.00");

    @Column(name = "max_backlogs", nullable = false)
    private Integer maxBacklogs = 0;

    @Column(name = "eligible_departments", columnDefinition = "TEXT")
    private String eligibleDepartments; // e.g. "CSE,ECE" or "ALL"

    @Column(name = "drive_date", nullable = false)
    private LocalDate driveDate;

    @Column(name = "registration_deadline", nullable = false)
    private Instant registrationDeadline;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private DriveStatus status = DriveStatus.UPCOMING;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public PlacementDrive() {}

    public PlacementDrive(Company company, String academicYear, String jobRole, String jobDescription,
                          BigDecimal ctcLpa, BigDecimal minCgpa, BigDecimal minAttendancePct,
                          Integer maxBacklogs, String eligibleDepartments, LocalDate driveDate,
                          Instant registrationDeadline, DriveStatus status) {
        this.company = company;
        this.academicYear = academicYear;
        this.jobRole = jobRole;
        this.jobDescription = jobDescription;
        this.ctcLpa = ctcLpa;
        this.minCgpa = minCgpa != null ? minCgpa : new BigDecimal("6.00");
        this.minAttendancePct = minAttendancePct != null ? minAttendancePct : new BigDecimal("75.00");
        this.maxBacklogs = maxBacklogs != null ? maxBacklogs : 0;
        this.eligibleDepartments = eligibleDepartments != null ? eligibleDepartments : "ALL";
        this.driveDate = driveDate;
        this.registrationDeadline = registrationDeadline;
        this.status = status != null ? status : DriveStatus.UPCOMING;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public Company getCompany() { return company; }
    public void setCompany(Company company) { this.company = company; }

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

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
