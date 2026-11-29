package com.campus.erp.placement;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class StudentPlacementSummaryDTO {
    private UUID studentId;
    private String studentName;
    private String enrollmentNo;
    private String departmentName;
    private BigDecimal cgpa;
    private BigDecimal attendancePercentage;
    private int activeBacklogs;
    private StudentSkillProfileDTO skillProfile;
    private boolean isPlaced;
    private BigDecimal highestOfferedCtc;
    private List<PlacementOfferDTO> activeOffers = new ArrayList<>();
    private List<PlacementApplicationDTO> activeApplications = new ArrayList<>();
    private List<PlacementDriveDTO> eligibleDrives = new ArrayList<>();
    private List<String> aiCareerRecommendations = new ArrayList<>();

    public StudentPlacementSummaryDTO() {}

    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getEnrollmentNo() { return enrollmentNo; }
    public void setEnrollmentNo(String enrollmentNo) { this.enrollmentNo = enrollmentNo; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public BigDecimal getCgpa() { return cgpa; }
    public void setCgpa(BigDecimal cgpa) { this.cgpa = cgpa; }

    public BigDecimal getAttendancePercentage() { return attendancePercentage; }
    public void setAttendancePercentage(BigDecimal attendancePercentage) { this.attendancePercentage = attendancePercentage; }

    public int getActiveBacklogs() { return activeBacklogs; }
    public void setActiveBacklogs(int activeBacklogs) { this.activeBacklogs = activeBacklogs; }

    public StudentSkillProfileDTO getSkillProfile() { return skillProfile; }
    public void setSkillProfile(StudentSkillProfileDTO skillProfile) { this.skillProfile = skillProfile; }

    public boolean isPlaced() { return isPlaced; }
    public void setPlaced(boolean placed) { isPlaced = placed; }

    public BigDecimal getHighestOfferedCtc() { return highestOfferedCtc; }
    public void setHighestOfferedCtc(BigDecimal highestOfferedCtc) { this.highestOfferedCtc = highestOfferedCtc; }

    public List<PlacementOfferDTO> getActiveOffers() { return activeOffers; }
    public void setActiveOffers(List<PlacementOfferDTO> activeOffers) { this.activeOffers = activeOffers; }

    public List<PlacementApplicationDTO> getActiveApplications() { return activeApplications; }
    public void setActiveApplications(List<PlacementApplicationDTO> activeApplications) { this.activeApplications = activeApplications; }

    public List<PlacementDriveDTO> getEligibleDrives() { return eligibleDrives; }
    public void setEligibleDrives(List<PlacementDriveDTO> eligibleDrives) { this.eligibleDrives = eligibleDrives; }

    public List<String> getAiCareerRecommendations() { return aiCareerRecommendations; }
    public void setAiCareerRecommendations(List<String> aiCareerRecommendations) { this.aiCareerRecommendations = aiCareerRecommendations; }
}
