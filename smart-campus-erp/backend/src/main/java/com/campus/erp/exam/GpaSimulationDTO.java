package com.campus.erp.exam;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public class GpaSimulationDTO {

    public record CourseSimulationItem(
            @NotBlank String courseCode,
            @NotNull @DecimalMin("0.0") @DecimalMax("100.0") Double expectedMarks
    ) {}

    public record CourseSimulationOption(
            String courseCode,
            String courseName,
            int officialCredits
    ) {}

    public record GpaSimulationRequest(
            @NotNull List<CourseSimulationItem> courses
    ) {}

    public record CourseSimulationBreakdown(
            String courseCode,
            String courseName,
            int officialCredits,
            int appliedCredits,
            double expectedMarks,
            String projectedGrade,
            boolean isPassing,
            BigDecimal gradePoint,
            BigDecimal weightedPoints
    ) {}

    public record GpaSimulationResponse(
            BigDecimal currentCgpa,
            BigDecimal projectedSgpa,
            BigDecimal projectedCgpa,
            BigDecimal cgpaDelta,
            int previousCredits,
            int projectedSemesterCredits,
            int totalProjectedCredits,
            List<CourseSimulationBreakdown> subjectBreakdown
    ) {}

    public record GradeImprovementRequest(
            @NotBlank String courseCode,
            @NotNull @DecimalMin("0.0") @DecimalMax("100.0") Double expectedMarks
    ) {}

    public record GradeImprovementResponse(
            String courseCode,
            String courseName,
            int courseCredits,
            String currentGrade,
            BigDecimal currentGradePoint,
            String projectedGrade,
            BigDecimal projectedGradePoint,
            BigDecimal currentCgpa,
            BigDecimal projectedCgpa,
            BigDecimal cgpaDelta,
            String remark
    ) {}
}
