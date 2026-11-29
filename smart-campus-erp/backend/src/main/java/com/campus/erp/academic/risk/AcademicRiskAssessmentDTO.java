package com.campus.erp.academic.risk;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AcademicRiskAssessmentDTO {
    private UUID id;
    private UUID studentId;
    private String studentName;
    private String enrollmentNo;
    private String departmentCode;
    private String departmentName;
    private UUID academicTermId;
    private String academicTermName;

    private Double riskScore;
    private RiskLevel riskLevel;
    private String policyVersion;
    private String engineVersion;
    private Instant assessedAt;

    private Double previousScore;
    private RiskLevel previousLevel;
    private Double scoreDelta;
    private RiskTrend trend;
    private String summaryNotes;

    private List<RiskFactorEvidenceDTO> factorEvidences = new ArrayList<>();

    public static AcademicRiskAssessmentDTO fromEntity(AcademicRiskAssessment a) {
        if (a == null) return null;
        AcademicRiskAssessmentDTO dto = new AcademicRiskAssessmentDTO();
        dto.id = a.getId();
        if (a.getStudent() != null) {
            dto.studentId = a.getStudent().getId();
            dto.studentName = a.getStudent().getFirstName() + " " + a.getStudent().getLastName();
            dto.enrollmentNo = a.getStudent().getEnrollmentNo();
            if (a.getStudent().getDepartment() != null) {
                dto.departmentCode = a.getStudent().getDepartment().getCode();
                dto.departmentName = a.getStudent().getDepartment().getName();
            }
        }
        if (a.getAcademicTerm() != null) {
            dto.academicTermId = a.getAcademicTerm().getId();
            dto.academicTermName = a.getAcademicTerm().getTermName();
        }
        dto.riskScore = a.getRiskScore();
        dto.riskLevel = a.getRiskLevel();
        dto.policyVersion = a.getPolicyVersion();
        dto.engineVersion = a.getEngineVersion();
        dto.assessedAt = a.getAssessedAt();
        dto.previousScore = a.getPreviousScore();
        dto.previousLevel = a.getPreviousLevel();
        dto.scoreDelta = a.getScoreDelta();
        dto.trend = a.getTrend();
        dto.summaryNotes = a.getSummaryNotes();

        if (a.getFactorEvidences() != null) {
            dto.factorEvidences = a.getFactorEvidences().stream()
                    .map(RiskFactorEvidenceDTO::fromEntity)
                    .toList();
        }
        return dto;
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
    public UUID getAcademicTermId() { return academicTermId; }
    public void setAcademicTermId(UUID academicTermId) { this.academicTermId = academicTermId; }
    public String getAcademicTermName() { return academicTermName; }
    public void setAcademicTermName(String academicTermName) { this.academicTermName = academicTermName; }
    public Double getRiskScore() { return riskScore; }
    public void setRiskScore(Double riskScore) { this.riskScore = riskScore; }
    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel riskLevel) { this.riskLevel = riskLevel; }
    public String getPolicyVersion() { return policyVersion; }
    public void setPolicyVersion(String policyVersion) { this.policyVersion = policyVersion; }
    public String getEngineVersion() { return engineVersion; }
    public void setEngineVersion(String engineVersion) { this.engineVersion = engineVersion; }
    public Instant getAssessedAt() { return assessedAt; }
    public void setAssessedAt(Instant assessedAt) { this.assessedAt = assessedAt; }
    public Double getPreviousScore() { return previousScore; }
    public void setPreviousScore(Double previousScore) { this.previousScore = previousScore; }
    public RiskLevel getPreviousLevel() { return previousLevel; }
    public void setPreviousLevel(RiskLevel previousLevel) { this.previousLevel = previousLevel; }
    public Double getScoreDelta() { return scoreDelta; }
    public void setScoreDelta(Double scoreDelta) { this.scoreDelta = scoreDelta; }
    public RiskTrend getTrend() { return trend; }
    public void setTrend(RiskTrend trend) { this.trend = trend; }
    public String getSummaryNotes() { return summaryNotes; }
    public void setSummaryNotes(String summaryNotes) { this.summaryNotes = summaryNotes; }
    public List<RiskFactorEvidenceDTO> getFactorEvidences() { return factorEvidences; }
    public void setFactorEvidences(List<RiskFactorEvidenceDTO> factorEvidences) { this.factorEvidences = factorEvidences; }
}
