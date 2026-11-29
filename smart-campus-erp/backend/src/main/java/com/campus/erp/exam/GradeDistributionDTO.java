package com.campus.erp.exam;

public class GradeDistributionDTO {

    private String grade;
    private Long count;
    private Double percentage;

    public GradeDistributionDTO() {}

    public GradeDistributionDTO(String grade, Long count, Double percentage) {
        this.grade = grade;
        this.count = count;
        this.percentage = percentage;
    }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public Long getCount() { return count; }
    public void setCount(Long count) { this.count = count; }

    public Double getPercentage() { return percentage; }
    public void setPercentage(Double percentage) { this.percentage = percentage; }
}
