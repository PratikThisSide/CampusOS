package com.campus.erp.placement;

import java.math.BigDecimal;
import java.util.UUID;

public class UpdateSkillProfileRequest {

    private UUID studentId; // Optional for student role
    private String primarySkills;
    private BigDecimal dsaScore;
    private BigDecimal coreCsScore;
    private BigDecimal aptitudeScore;
    private BigDecimal softSkillsScore;
    private BigDecimal mockInterviewScore;
    private String targetRole;

    public UpdateSkillProfileRequest() {}

    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }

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

    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }
}
