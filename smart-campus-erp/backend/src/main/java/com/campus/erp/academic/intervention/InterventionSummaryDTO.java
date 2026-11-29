package com.campus.erp.academic.intervention;

import java.util.EnumMap;
import java.util.Map;

public class InterventionSummaryDTO {

    private long totalInterventions;
    private long totalActive;
    private long totalOverdue;
    private Map<InterventionStatus, Long> byStatus = new EnumMap<>(InterventionStatus.class);
    private Map<InterventionPriority, Long> byPriority = new EnumMap<>(InterventionPriority.class);

    public long getTotalInterventions() { return totalInterventions; }
    public void setTotalInterventions(long totalInterventions) { this.totalInterventions = totalInterventions; }
    public long getTotalActive() { return totalActive; }
    public void setTotalActive(long totalActive) { this.totalActive = totalActive; }
    public long getTotalOverdue() { return totalOverdue; }
    public void setTotalOverdue(long totalOverdue) { this.totalOverdue = totalOverdue; }
    public Map<InterventionStatus, Long> getByStatus() { return byStatus; }
    public void setByStatus(Map<InterventionStatus, Long> byStatus) { this.byStatus = byStatus; }
    public Map<InterventionPriority, Long> getByPriority() { return byPriority; }
    public void setByPriority(Map<InterventionPriority, Long> byPriority) { this.byPriority = byPriority; }
}
