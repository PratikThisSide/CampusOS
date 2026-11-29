package com.campus.erp.placement;

import java.math.BigDecimal;
import java.util.UUID;

public class DepartmentPlacementDTO {
    private UUID departmentId;
    private String departmentName;
    private String departmentCode;
    private long totalStudents;
    private long placedStudents;
    private Double placementPercentage;
    private BigDecimal averageCtcLpa;

    public DepartmentPlacementDTO() {}

    public DepartmentPlacementDTO(UUID departmentId, String departmentName, String departmentCode,
                                  long totalStudents, long placedStudents, Double placementPercentage,
                                  BigDecimal averageCtcLpa) {
        this.departmentId = departmentId;
        this.departmentName = departmentName;
        this.departmentCode = departmentCode;
        this.totalStudents = totalStudents;
        this.placedStudents = placedStudents;
        this.placementPercentage = placementPercentage;
        this.averageCtcLpa = averageCtcLpa;
    }

    public UUID getDepartmentId() { return departmentId; }
    public void setDepartmentId(UUID departmentId) { this.departmentId = departmentId; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public String getDepartmentCode() { return departmentCode; }
    public void setDepartmentCode(String departmentCode) { this.departmentCode = departmentCode; }

    public long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }

    public long getPlacedStudents() { return placedStudents; }
    public void setPlacedStudents(long placedStudents) { this.placedStudents = placedStudents; }

    public Double getPlacementPercentage() { return placementPercentage; }
    public void setPlacementPercentage(Double placementPercentage) { this.placementPercentage = placementPercentage; }

    public BigDecimal getAverageCtcLpa() { return averageCtcLpa; }
    public void setAverageCtcLpa(BigDecimal averageCtcLpa) { this.averageCtcLpa = averageCtcLpa; }
}
