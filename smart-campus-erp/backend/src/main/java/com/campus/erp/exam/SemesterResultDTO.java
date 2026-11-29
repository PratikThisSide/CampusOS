package com.campus.erp.exam;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SemesterResultDTO {

    private UUID academicTermId;
    private String termName;
    private Integer semester;
    private Integer totalCredits;
    private Integer earnedCredits;
    private Double sgpa;
    private Double cgpa;
    private Integer totalCourses;
    private Integer passedCourses;
    private Integer failedCourses;
    private AcademicStanding standing;
    private List<CourseResultSummaryDTO> courseResults = new ArrayList<>();

    public SemesterResultDTO() {}

    public UUID getAcademicTermId() { return academicTermId; }
    public void setAcademicTermId(UUID academicTermId) { this.academicTermId = academicTermId; }

    public String getTermName() { return termName; }
    public void setTermName(String termName) { this.termName = termName; }

    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }

    public Integer getTotalCredits() { return totalCredits; }
    public void setTotalCredits(Integer totalCredits) { this.totalCredits = totalCredits; }

    public Integer getEarnedCredits() { return earnedCredits; }
    public void setEarnedCredits(Integer earnedCredits) { this.earnedCredits = earnedCredits; }

    public Double getSgpa() { return sgpa; }
    public void setSgpa(Double sgpa) { this.sgpa = sgpa; }

    public Double getCgpa() { return cgpa; }
    public void setCgpa(Double cgpa) { this.cgpa = cgpa; }

    public Integer getTotalCourses() { return totalCourses; }
    public void setTotalCourses(Integer totalCourses) { this.totalCourses = totalCourses; }

    public Integer getPassedCourses() { return passedCourses; }
    public void setPassedCourses(Integer passedCourses) { this.passedCourses = passedCourses; }

    public Integer getFailedCourses() { return failedCourses; }
    public void setFailedCourses(Integer failedCourses) { this.failedCourses = failedCourses; }

    public AcademicStanding getStanding() { return standing; }
    public void setStanding(AcademicStanding standing) { this.standing = standing; }

    public List<CourseResultSummaryDTO> getCourseResults() { return courseResults; }
    public void setCourseResults(List<CourseResultSummaryDTO> courseResults) { this.courseResults = courseResults; }
}
