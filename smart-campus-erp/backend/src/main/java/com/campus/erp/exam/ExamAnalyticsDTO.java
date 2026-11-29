package com.campus.erp.exam;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ExamAnalyticsDTO {

    private UUID examId;
    private String examTitle;
    private String courseCode;
    private String courseName;
    private Double maxMarks;
    private Double classAverageMarks;
    private Double classAveragePercentage;
    private Double highestMarks;
    private Double lowestMarks;
    private Long totalAppeared;
    private Long passedCount;
    private Long failedCount;
    private Long absentCount;
    private Double passPercentage;
    private List<GradeDistributionDTO> gradeDistribution = new ArrayList<>();

    public ExamAnalyticsDTO() {}

    public UUID getExamId() { return examId; }
    public void setExamId(UUID examId) { this.examId = examId; }

    public String getExamTitle() { return examTitle; }
    public void setExamTitle(String examTitle) { this.examTitle = examTitle; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public Double getMaxMarks() { return maxMarks; }
    public void setMaxMarks(Double maxMarks) { this.maxMarks = maxMarks; }

    public Double getClassAverageMarks() { return classAverageMarks; }
    public void setClassAverageMarks(Double classAverageMarks) { this.classAverageMarks = classAverageMarks; }

    public Double getClassAveragePercentage() { return classAveragePercentage; }
    public void setClassAveragePercentage(Double classAveragePercentage) { this.classAveragePercentage = classAveragePercentage; }

    public Double getHighestMarks() { return highestMarks; }
    public void setHighestMarks(Double highestMarks) { this.highestMarks = highestMarks; }

    public Double getLowestMarks() { return lowestMarks; }
    public void setLowestMarks(Double lowestMarks) { this.lowestMarks = lowestMarks; }

    public Long getTotalAppeared() { return totalAppeared; }
    public void setTotalAppeared(Long totalAppeared) { this.totalAppeared = totalAppeared; }

    public Long getPassedCount() { return passedCount; }
    public void setPassedCount(Long passedCount) { this.passedCount = passedCount; }

    public Long getFailedCount() { return failedCount; }
    public void setFailedCount(Long failedCount) { this.failedCount = failedCount; }

    public Long getAbsentCount() { return absentCount; }
    public void setAbsentCount(Long absentCount) { this.absentCount = absentCount; }

    public Double getPassPercentage() { return passPercentage; }
    public void setPassPercentage(Double passPercentage) { this.passPercentage = passPercentage; }

    public List<GradeDistributionDTO> getGradeDistribution() { return gradeDistribution; }
    public void setGradeDistribution(List<GradeDistributionDTO> gradeDistribution) { this.gradeDistribution = gradeDistribution; }
}
