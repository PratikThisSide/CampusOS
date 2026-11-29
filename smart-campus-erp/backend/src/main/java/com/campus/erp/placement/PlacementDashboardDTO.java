package com.campus.erp.placement;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class PlacementDashboardDTO {
    private long totalStudents;
    private long totalPlacedStudents;
    private Double placementRatePercentage;
    private BigDecimal averageCtcLpa;
    private BigDecimal medianCtcLpa;
    private BigDecimal highestCtcLpa;
    private long totalDrivesConducted;
    private long upcomingDrivesCount;
    private long totalOffersReleased;
    private Double averageReadinessScore;

    private List<DepartmentPlacementDTO> departmentPlacements = new ArrayList<>();
    private List<TierPlacementDTO> tierPlacements = new ArrayList<>();
    private List<TopPlacedStudentDTO> topPlacedStudents = new ArrayList<>();
    private List<SkillReadinessBreakdownDTO> skillBreakdown = new ArrayList<>();
    private List<String> aiPlacementInsights = new ArrayList<>();

    public PlacementDashboardDTO() {}

    public long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }

    public long getTotalPlacedStudents() { return totalPlacedStudents; }
    public void setTotalPlacedStudents(long totalPlacedStudents) { this.totalPlacedStudents = totalPlacedStudents; }

    public Double getPlacementRatePercentage() { return placementRatePercentage; }
    public void setPlacementRatePercentage(Double placementRatePercentage) { this.placementRatePercentage = placementRatePercentage; }

    public BigDecimal getAverageCtcLpa() { return averageCtcLpa; }
    public void setAverageCtcLpa(BigDecimal averageCtcLpa) { this.averageCtcLpa = averageCtcLpa; }

    public BigDecimal getMedianCtcLpa() { return medianCtcLpa; }
    public void setMedianCtcLpa(BigDecimal medianCtcLpa) { this.medianCtcLpa = medianCtcLpa; }

    public BigDecimal getHighestCtcLpa() { return highestCtcLpa; }
    public void setHighestCtcLpa(BigDecimal highestCtcLpa) { this.highestCtcLpa = highestCtcLpa; }

    public long getTotalDrivesConducted() { return totalDrivesConducted; }
    public void setTotalDrivesConducted(long totalDrivesConducted) { this.totalDrivesConducted = totalDrivesConducted; }

    public long getUpcomingDrivesCount() { return upcomingDrivesCount; }
    public void setUpcomingDrivesCount(long upcomingDrivesCount) { this.upcomingDrivesCount = upcomingDrivesCount; }

    public long getTotalOffersReleased() { return totalOffersReleased; }
    public void setTotalOffersReleased(long totalOffersReleased) { this.totalOffersReleased = totalOffersReleased; }

    public Double getAverageReadinessScore() { return averageReadinessScore; }
    public void setAverageReadinessScore(Double averageReadinessScore) { this.averageReadinessScore = averageReadinessScore; }

    public List<DepartmentPlacementDTO> getDepartmentPlacements() { return departmentPlacements; }
    public void setDepartmentPlacements(List<DepartmentPlacementDTO> departmentPlacements) { this.departmentPlacements = departmentPlacements; }

    public List<TierPlacementDTO> getTierPlacements() { return tierPlacements; }
    public void setTierPlacements(List<TierPlacementDTO> tierPlacements) { this.tierPlacements = tierPlacements; }

    public List<TopPlacedStudentDTO> getTopPlacedStudents() { return topPlacedStudents; }
    public void setTopPlacedStudents(List<TopPlacedStudentDTO> topPlacedStudents) { this.topPlacedStudents = topPlacedStudents; }

    public List<SkillReadinessBreakdownDTO> getSkillBreakdown() { return skillBreakdown; }
    public void setSkillBreakdown(List<SkillReadinessBreakdownDTO> skillBreakdown) { this.skillBreakdown = skillBreakdown; }

    public List<String> getAiPlacementInsights() { return aiPlacementInsights; }
    public void setAiPlacementInsights(List<String> aiPlacementInsights) { this.aiPlacementInsights = aiPlacementInsights; }
}
