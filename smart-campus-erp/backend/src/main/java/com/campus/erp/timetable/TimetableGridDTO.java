package com.campus.erp.timetable;

import java.util.*;

public class TimetableGridDTO {
    private String gridType;
    private UUID targetId;
    private String targetTitle;
    private String targetSubtitle;
    private UUID termId;
    private String termName;
    private List<TimeSlotDTO> timeSlots;
    private List<String> days;
    private Map<String, List<TimetableEntryDTO>> schedule;
    private int totalWeeklyClasses;
    private int activeConflictsCount;

    public TimetableGridDTO() {}

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final TimetableGridDTO dto = new TimetableGridDTO();

        public Builder gridType(String gridType) { dto.gridType = gridType; return this; }
        public Builder targetId(UUID targetId) { dto.targetId = targetId; return this; }
        public Builder targetTitle(String targetTitle) { dto.targetTitle = targetTitle; return this; }
        public Builder targetSubtitle(String targetSubtitle) { dto.targetSubtitle = targetSubtitle; return this; }
        public Builder termId(UUID termId) { dto.termId = termId; return this; }
        public Builder termName(String termName) { dto.termName = termName; return this; }
        public Builder timeSlots(List<TimeSlotDTO> timeSlots) { dto.timeSlots = timeSlots; return this; }
        public Builder days(List<String> days) { dto.days = days; return this; }
        public Builder schedule(Map<String, List<TimetableEntryDTO>> schedule) { dto.schedule = schedule; return this; }
        public Builder totalWeeklyClasses(int count) { dto.totalWeeklyClasses = count; return this; }
        public Builder activeConflictsCount(int count) { dto.activeConflictsCount = count; return this; }

        public TimetableGridDTO build() {
            return dto;
        }
    }

    public String getGridType() { return gridType; }
    public void setGridType(String gridType) { this.gridType = gridType; }
    public UUID getTargetId() { return targetId; }
    public void setTargetId(UUID targetId) { this.targetId = targetId; }
    public String getTargetTitle() { return targetTitle; }
    public void setTargetTitle(String targetTitle) { this.targetTitle = targetTitle; }
    public String getTargetSubtitle() { return targetSubtitle; }
    public void setTargetSubtitle(String targetSubtitle) { this.targetSubtitle = targetSubtitle; }
    public UUID getTermId() { return termId; }
    public void setTermId(UUID termId) { this.termId = termId; }
    public String getTermName() { return termName; }
    public void setTermName(String termName) { this.termName = termName; }
    public List<TimeSlotDTO> getTimeSlots() { return timeSlots; }
    public void setTimeSlots(List<TimeSlotDTO> timeSlots) { this.timeSlots = timeSlots; }
    public List<String> getDays() { return days; }
    public void setDays(List<String> days) { this.days = days; }
    public Map<String, List<TimetableEntryDTO>> getSchedule() { return schedule; }
    public void setSchedule(Map<String, List<TimetableEntryDTO>> schedule) { this.schedule = schedule; }
    public int getTotalWeeklyClasses() { return totalWeeklyClasses; }
    public void setTotalWeeklyClasses(int totalWeeklyClasses) { this.totalWeeklyClasses = totalWeeklyClasses; }
    public int getActiveConflictsCount() { return activeConflictsCount; }
    public void setActiveConflictsCount(int activeConflictsCount) { this.activeConflictsCount = activeConflictsCount; }
}
