package com.campus.erp.placement;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class StudentSkillProfileDTO {
    private UUID id;
    private UUID studentId;
    private String studentName;
    private String enrollmentNo;
    private String departmentName;
    private String primarySkills;
    private BigDecimal dsaScore;
    private BigDecimal coreCsScore;
    private BigDecimal aptitudeScore;
    private BigDecimal softSkillsScore;
    private BigDecimal mockInterviewScore;
    private BigDecimal compositeReadiness;
    private String targetRole;
    private Instant updatedAt;

    public StudentSkillProfileDTO() {}

    public StudentSkillProfileDTO(StudentSkillProfile p) {
        this.id = p.getId();
        if (p.getStudent() != null) {
            this.studentId = p.getStudent().getId();
            this.studentName = p.getStudent().getFullName();
            this.enrollmentNo = p.getStudent().getEnrollmentNo();
            if (p.getStudent().getDepartment() != null) {
                this.departmentName = p.getStudent().getDepartment().getName();
            }
        }
        this.primarySkills = p.getPrimarySkills();
        this.dsaScore = p.getDsaScore();
        this.coreCsScore = p.getCoreCsScore();
        this.aptitudeScore = p.getAptitudeScore();
        this.softSkillsScore = p.getSoftSkillsScore();
        this.mockInterviewScore = p.getMockInterviewScore();
        this.compositeReadiness = p.getCompositeReadiness();
        this.targetRole = p.getTargetRole();
        this.updatedAt = p.getUpdatedAt();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getEnrollmentNo() { return enrollmentNo; }
    public void setEnrollmentNo(String enrollmentNo) { this.enrollmentNo = enrollmentNo; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public String getPrimarySkills() { return primarySkills; }
    public void setPrimarySkills(String primarySkills) { this.primarySkills = primarySkills; }

    public BigDecimal getDsaScore() { return dsaScore; }
    public void setDsaScore(BigDecimal dsaScore) { this.dsaScore = dsaScore; }

    public BigDecimal getCoreCsScore() { return coreCsScore; }
    public void setCoreCsScore(BigDecimal coreCsScore) { this.coreCsScore = coreCsScore; }

    public BigDecimal getAptitudeScore() { return aptitudeScore; }
    public void setAptitudeScore(BigDecimal aptitudeScore) { this.aptitudeScore = aptitudeScore; }

    public BigDecimal getSoftSkillsScore() { return softSkillsScore; }
    public void setSoftSkillsScore(BigDecimal softSkillsScore) { this.softSkillsScore = softSkillsScore; }

    public BigDecimal getMockInterviewScore() { return mockInterviewScore; }
    public void setMockInterviewScore(BigDecimal mockInterviewScore) { this.mockInterviewScore = mockInterviewScore; }

    public BigDecimal getCompositeReadiness() { return compositeReadiness; }
    public void setCompositeReadiness(BigDecimal compositeReadiness) { this.compositeReadiness = compositeReadiness; }

    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
