package com.campus.erp.placement;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PlacementEligibilityDTO {
    private UUID driveId;
    private String companyName;
    private String jobRole;
    private UUID studentId;
    private String studentName;
    private boolean eligible;
    private BigDecimal currentCgpa;
    private BigDecimal requiredCgpa;
    private BigDecimal currentAttendancePct;
    private BigDecimal requiredAttendancePct;
    private int activeBacklogs;
    private int maxAllowedBacklogs;
    private boolean departmentEligible;
    private boolean feeClearance;
    private List<String> reasons = new ArrayList<>();

    public PlacementEligibilityDTO() {}

    public UUID getDriveId() { return driveId; }
    public void setDriveId(UUID driveId) { this.driveId = driveId; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }

    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public boolean isEligible() { return eligible; }
    public void setEligible(boolean eligible) { this.eligible = eligible; }

    public BigDecimal getCurrentCgpa() { return currentCgpa; }
    public void setCurrentCgpa(BigDecimal currentCgpa) { this.currentCgpa = currentCgpa; }

    public BigDecimal getRequiredCgpa() { return requiredCgpa; }
    public void setRequiredCgpa(BigDecimal requiredCgpa) { this.requiredCgpa = requiredCgpa; }

    public BigDecimal getCurrentAttendancePct() { return currentAttendancePct; }
    public void setCurrentAttendancePct(BigDecimal currentAttendancePct) { this.currentAttendancePct = currentAttendancePct; }

    public BigDecimal getRequiredAttendancePct() { return requiredAttendancePct; }
    public void setRequiredAttendancePct(BigDecimal requiredAttendancePct) { this.requiredAttendancePct = requiredAttendancePct; }

    public int getActiveBacklogs() { return activeBacklogs; }
    public void setActiveBacklogs(int activeBacklogs) { this.activeBacklogs = activeBacklogs; }

    public int getMaxAllowedBacklogs() { return maxAllowedBacklogs; }
    public void setMaxAllowedBacklogs(int maxAllowedBacklogs) { this.maxAllowedBacklogs = maxAllowedBacklogs; }

    public boolean isDepartmentEligible() { return departmentEligible; }
    public void setDepartmentEligible(boolean departmentEligible) { this.departmentEligible = departmentEligible; }

    public boolean isFeeClearance() { return feeClearance; }
    public void setFeeClearance(boolean feeClearance) { this.feeClearance = feeClearance; }

    public List<String> getReasons() { return reasons; }
    public void setReasons(List<String> reasons) { this.reasons = reasons; }
}
