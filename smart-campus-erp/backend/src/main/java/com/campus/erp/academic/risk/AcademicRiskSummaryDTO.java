package com.campus.erp.academic.risk;

public class AcademicRiskSummaryDTO {
    private long totalAssessedStudents;
    private long lowRiskCount;
    private long moderateRiskCount;
    private long highRiskCount;
    private long criticalRiskCount;
    private Double averageRiskScore;
    private String activePolicyVersion;

    public AcademicRiskSummaryDTO() {}

    public AcademicRiskSummaryDTO(long totalAssessedStudents, long lowRiskCount, long moderateRiskCount,
                                  long highRiskCount, long criticalRiskCount, Double averageRiskScore,
                                  String activePolicyVersion) {
        this.totalAssessedStudents = totalAssessedStudents;
        this.lowRiskCount = lowRiskCount;
        this.moderateRiskCount = moderateRiskCount;
        this.highRiskCount = highRiskCount;
        this.criticalRiskCount = criticalRiskCount;
        this.averageRiskScore = averageRiskScore;
        this.activePolicyVersion = activePolicyVersion;
    }

    public long getTotalAssessedStudents() { return totalAssessedStudents; }
    public void setTotalAssessedStudents(long totalAssessedStudents) { this.totalAssessedStudents = totalAssessedStudents; }
    public long getLowRiskCount() { return lowRiskCount; }
    public void setLowRiskCount(long lowRiskCount) { this.lowRiskCount = lowRiskCount; }
    public long getModerateRiskCount() { return moderateRiskCount; }
    public void setModerateRiskCount(long moderateRiskCount) { this.moderateRiskCount = moderateRiskCount; }
    public long getHighRiskCount() { return highRiskCount; }
    public void setHighRiskCount(long highRiskCount) { this.highRiskCount = highRiskCount; }
    public long getCriticalRiskCount() { return criticalRiskCount; }
    public void setCriticalRiskCount(long criticalRiskCount) { this.criticalRiskCount = criticalRiskCount; }
    public Double getAverageRiskScore() { return averageRiskScore; }
    public void setAverageRiskScore(Double averageRiskScore) { this.averageRiskScore = averageRiskScore; }
    public String getActivePolicyVersion() { return activePolicyVersion; }
    public void setActivePolicyVersion(String activePolicyVersion) { this.activePolicyVersion = activePolicyVersion; }
}
