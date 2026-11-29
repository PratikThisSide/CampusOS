package com.campus.erp.placement;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class PlacementApplicationDTO {
    private UUID id;
    private UUID driveId;
    private String companyName;
    private String jobRole;
    private BigDecimal ctcLpa;
    private LocalDate driveDate;
    private UUID studentId;
    private String studentName;
    private String enrollmentNo;
    private String departmentCode;
    private String departmentName;
    private BigDecimal cgpa;
    private String resumeUrl;
    private ApplicationStage currentStage;
    private Instant appliedAt;
    private Instant updatedAt;

    public PlacementApplicationDTO() {}

    public PlacementApplicationDTO(PlacementApplication a) {
        this.id = a.getId();
        if (a.getDrive() != null) {
            this.driveId = a.getDrive().getId();
            if (a.getDrive().getCompany() != null) {
                this.companyName = a.getDrive().getCompany().getName();
            }
            this.jobRole = a.getDrive().getJobRole();
            this.ctcLpa = a.getDrive().getCtcLpa();
            this.driveDate = a.getDrive().getDriveDate();
        }
        if (a.getStudent() != null) {
            this.studentId = a.getStudent().getId();
            this.studentName = a.getStudent().getFullName();
            this.enrollmentNo = a.getStudent().getEnrollmentNo();
            if (a.getStudent().getDepartment() != null) {
                this.departmentCode = a.getStudent().getDepartment().getCode();
                this.departmentName = a.getStudent().getDepartment().getName();
            }
        }
        this.resumeUrl = a.getResumeUrl();
        this.currentStage = a.getCurrentStage();
        this.appliedAt = a.getAppliedAt();
        this.updatedAt = a.getUpdatedAt();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getDriveId() { return driveId; }
    public void setDriveId(UUID driveId) { this.driveId = driveId; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }

    public BigDecimal getCtcLpa() { return ctcLpa; }
    public void setCtcLpa(BigDecimal ctcLpa) { this.ctcLpa = ctcLpa; }

    public LocalDate getDriveDate() { return driveDate; }
    public void setDriveDate(LocalDate driveDate) { this.driveDate = driveDate; }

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

    public BigDecimal getCgpa() { return cgpa; }
    public void setCgpa(BigDecimal cgpa) { this.cgpa = cgpa; }

    public String getResumeUrl() { return resumeUrl; }
    public void setResumeUrl(String resumeUrl) { this.resumeUrl = resumeUrl; }

    public ApplicationStage getCurrentStage() { return currentStage; }
    public void setCurrentStage(ApplicationStage currentStage) { this.currentStage = currentStage; }

    public Instant getAppliedAt() { return appliedAt; }
    public void setAppliedAt(Instant appliedAt) { this.appliedAt = appliedAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
