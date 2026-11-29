package com.campus.erp.exam;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class StudentTranscriptDTO {

    private UUID studentId;
    private String enrollmentNo;
    private String studentName;
    private String departmentName;
    private Integer currentSemester;
    private Double currentSemesterGpa;
    private Double cumulativeGpa;
    private Integer totalCompletedCredits;
    private Integer totalCompletedCourses;
    private Integer totalFailedCourses;
    private AcademicStanding overallStanding;
    private List<SemesterResultDTO> semesters = new ArrayList<>();
    private List<String> aiPerformanceInsights = new ArrayList<>();

    public StudentTranscriptDTO() {}

    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }

    public String getEnrollmentNo() { return enrollmentNo; }
    public void setEnrollmentNo(String enrollmentNo) { this.enrollmentNo = enrollmentNo; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public Integer getCurrentSemester() { return currentSemester; }
    public void setCurrentSemester(Integer currentSemester) { this.currentSemester = currentSemester; }

    public Double getCurrentSemesterGpa() { return currentSemesterGpa; }
    public void setCurrentSemesterGpa(Double currentSemesterGpa) { this.currentSemesterGpa = currentSemesterGpa; }

    public Double getCumulativeGpa() { return cumulativeGpa; }
    public void setCumulativeGpa(Double cumulativeGpa) { this.cumulativeGpa = cumulativeGpa; }

    public Integer getTotalCompletedCredits() { return totalCompletedCredits; }
    public void setTotalCompletedCredits(Integer totalCompletedCredits) { this.totalCompletedCredits = totalCompletedCredits; }

    public Integer getTotalCompletedCourses() { return totalCompletedCourses; }
    public void setTotalCompletedCourses(Integer totalCompletedCourses) { this.totalCompletedCourses = totalCompletedCourses; }

    public Integer getTotalFailedCourses() { return totalFailedCourses; }
    public void setTotalFailedCourses(Integer totalFailedCourses) { this.totalFailedCourses = totalFailedCourses; }

    public AcademicStanding getOverallStanding() { return overallStanding; }
    public void setOverallStanding(AcademicStanding overallStanding) { this.overallStanding = overallStanding; }

    public List<SemesterResultDTO> getSemesters() { return semesters; }
    public void setSemesters(List<SemesterResultDTO> semesters) { this.semesters = semesters; }

    public List<String> getAiPerformanceInsights() { return aiPerformanceInsights; }
    public void setAiPerformanceInsights(List<String> aiPerformanceInsights) { this.aiPerformanceInsights = aiPerformanceInsights; }
}
