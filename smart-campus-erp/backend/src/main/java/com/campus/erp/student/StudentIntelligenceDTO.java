package com.campus.erp.student;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class StudentIntelligenceDTO {

    public record CreditCompletionTrackerDTO(
            int completedCredits,
            int registeredCredits,
            int currentSemesterCredits,
            Integer graduationRequirementCredits,
            Integer remainingCredits,
            BigDecimal completionPercentage,
            String projectedGraduationSemester,
            String projectionStatus
    ) {}

    public record BacklogItemDTO(
            String courseCode,
            String courseName,
            int credits,
            int attemptCount,
            String priority,
            String rationale
    ) {}

    public record AttendanceBenchmarkDTO(
            Double studentAttendancePercentage,
            Double sectionAveragePercentage,
            Double differencePercentagePoints,
            int cohortSize,
            String status,
            String message
    ) {}

    public record CgpaBenchmarkDTO(
            BigDecimal studentCgpa,
            BigDecimal percentileRank,
            String relativeStandingDescription,
            int cohortSize,
            String status,
            String message
    ) {}

    public record CourseAttendanceMarginDTO(
            String courseCode,
            String courseName,
            Integer conductedClasses,
            Integer attendedClasses,
            Double attendancePercentage,
            Double requiredThresholdPercentage,
            Integer absencesAllowedBeforeIneligible,
            Boolean isBelowThreshold,
            String status,
            String message
    ) {}

    public record AttendanceRecoveryResultDTO(
            Double targetAttendancePercentage,
            Integer classesConducted,
            Integer classesAttended,
            Integer consecutiveClassesNeeded,
            Boolean isAchievable,
            String explanation
    ) {}

    public record PlacementReadinessPercentileDTO(
            BigDecimal compositeScore,
            BigDecimal percentileInCohort,
            int cohortSize,
            String status,
            List<String> recommendations
    ) {}

    public record StudySlotSuggestionDTO(
            String dayOfWeek,
            String timeWindow,
            String recommendedCourseCode,
            String recommendedCourseName,
            String reason,
            String priority
    ) {}

    public record InterventionOutcomeStatsDTO(
            String interventionType,
            Double improvementRatePercentage,
            Double averageScoreDeltaPercentage,
            int sampleSize,
            String status,
            String message
    ) {}

    public record DocumentExpiryItemDTO(
            String documentTitle,
            String documentType,
            LocalDate issueDate,
            LocalDate expiryDate,
            Long daysRemaining,
            String status
    ) {}

    public record FeeDueCountdownDTO(
            String invoiceNumber,
            BigDecimal amountDue,
            LocalDate dueDate,
            Long daysUntilDue,
            BigDecimal lateFeeAmount,
            String status,
            String lateFeeImpactNotice
    ) {}

    public record StudentDashboardOverviewDTO(
            StudentDTO student,
            BigDecimal currentCgpa,
            BigDecimal latestSgpa,
            Double overallAttendancePercentage,
            Double requiredAttendanceThreshold,
            Integer absencesAllowedMargin,
            int activeBacklogsCount,
            CreditCompletionTrackerDTO creditProgress,
            List<CourseAttendanceMarginDTO> courseAttendanceMargins,
            List<StudySlotSuggestionDTO> upcomingStudySlots,
            List<DocumentExpiryItemDTO> documentsNeedingAttention,
            FeeDueCountdownDTO feeStatus,
            PlacementReadinessPercentileDTO placementReadiness,
            List<String> focusItems,
            long unreadNotificationsCount
    ) {}

    public record StudentIntelligenceSummaryDTO(
            CreditCompletionTrackerDTO creditTracker,
            List<BacklogItemDTO> backlogPlan,
            AttendanceBenchmarkDTO attendanceBenchmark,
            CgpaBenchmarkDTO cgpaBenchmark,
            List<CourseAttendanceMarginDTO> courseAttendanceMargins,
            PlacementReadinessPercentileDTO placementPercentile,
            List<StudySlotSuggestionDTO> studySuggestions,
            InterventionOutcomeStatsDTO interventionStats,
            List<DocumentExpiryItemDTO> documentExpiries,
            FeeDueCountdownDTO feeStatus
    ) {}
}
