package com.campus.erp.exam;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AcademicRiskStudentDTO {

    private UUID studentId;
    private String enrollmentNo;
    private String studentName;
    private String departmentName;
    private Integer semester;
    private Double currentSemesterGpa;
    private Double cumulativeGpa;
    private Integer failedCoursesCount;
    private Double attendancePercentage;
    private AcademicStanding standing;
    private List<String> riskFactors = new ArrayList<>();

    public AcademicRiskStudentDTO() {}

    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }

    public String getEnrollmentNo() { return enrollmentNo; }
    public void setEnrollmentNo(String enrollmentNo) { this.enrollmentNo = enrollmentNo; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }

    public Double getCurrentSemesterGpa() { return currentSemesterGpa; }
    public void setCurrentSemesterGpa(Double currentSemesterGpa) { this.currentSemesterGpa = currentSemesterGpa; }

    public Double getCumulativeGpa() { return cumulativeGpa; }
    public void setCumulativeGpa(Double cumulativeGpa) { this.cumulativeGpa = cumulativeGpa; }

    public Integer getFailedCoursesCount() { return failedCoursesCount; }
    public void setFailedCoursesCount(Integer failedCoursesCount) { this.failedCoursesCount = failedCoursesCount; }

    public Double getAttendancePercentage() { return attendancePercentage; }
    public void setAttendancePercentage(Double attendancePercentage) { this.attendancePercentage = attendancePercentage; }

    public AcademicStanding getStanding() { return standing; }
    public void setStanding(AcademicStanding standing) { this.standing = standing; }

    public List<String> getRiskFactors() { return riskFactors; }
    public void setRiskFactors(List<String> riskFactors) { this.riskFactors = riskFactors; }
}
