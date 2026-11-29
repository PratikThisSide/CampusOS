package com.campus.erp.placement;

import java.math.BigDecimal;
import java.util.UUID;

public class TopPlacedStudentDTO {
    private UUID studentId;
    private String studentName;
    private String enrollmentNo;
    private String departmentName;
    private String companyName;
    private String jobRole;
    private BigDecimal ctcLpa;

    public TopPlacedStudentDTO() {}

    public TopPlacedStudentDTO(UUID studentId, String studentName, String enrollmentNo,
                               String departmentName, String companyName, String jobRole, BigDecimal ctcLpa) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.enrollmentNo = enrollmentNo;
        this.departmentName = departmentName;
        this.companyName = companyName;
        this.jobRole = jobRole;
        this.ctcLpa = ctcLpa;
    }

    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getEnrollmentNo() { return enrollmentNo; }
    public void setEnrollmentNo(String enrollmentNo) { this.enrollmentNo = enrollmentNo; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }

    public BigDecimal getCtcLpa() { return ctcLpa; }
    public void setCtcLpa(BigDecimal ctcLpa) { this.ctcLpa = ctcLpa; }
}
