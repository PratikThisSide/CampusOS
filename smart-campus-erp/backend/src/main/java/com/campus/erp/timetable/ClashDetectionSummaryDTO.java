package com.campus.erp.timetable;

import java.util.List;

public class ClashDetectionSummaryDTO {
    private int totalEntriesAudited;
    private int conflictsDetected;
    private int facultyClashes;
    private int roomClashes;
    private int sectionClashes;
    private int capacityViolations;
    private List<TimetableConflictDTO> conflicts;

    public ClashDetectionSummaryDTO() {}

    public ClashDetectionSummaryDTO(int totalEntriesAudited, int conflictsDetected, int facultyClashes, int roomClashes, int sectionClashes, int capacityViolations, List<TimetableConflictDTO> conflicts) {
        this.totalEntriesAudited = totalEntriesAudited;
        this.conflictsDetected = conflictsDetected;
        this.facultyClashes = facultyClashes;
        this.roomClashes = roomClashes;
        this.sectionClashes = sectionClashes;
        this.capacityViolations = capacityViolations;
        this.conflicts = conflicts;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private int totalEntriesAudited;
        private int conflictsDetected;
        private int facultyClashes;
        private int roomClashes;
        private int sectionClashes;
        private int capacityViolations;
        private List<TimetableConflictDTO> conflicts;

        public Builder totalEntriesAudited(int count) { this.totalEntriesAudited = count; return this; }
        public Builder conflictsDetected(int count) { this.conflictsDetected = count; return this; }
        public Builder facultyClashes(int count) { this.facultyClashes = count; return this; }
        public Builder roomClashes(int count) { this.roomClashes = count; return this; }
        public Builder sectionClashes(int count) { this.sectionClashes = count; return this; }
        public Builder capacityViolations(int count) { this.capacityViolations = count; return this; }
        public Builder conflicts(List<TimetableConflictDTO> conflicts) { this.conflicts = conflicts; return this; }
        public ClashDetectionSummaryDTO build() {
            return new ClashDetectionSummaryDTO(totalEntriesAudited, conflictsDetected, facultyClashes, roomClashes, sectionClashes, capacityViolations, conflicts);
        }
    }

    public int getTotalEntriesAudited() { return totalEntriesAudited; }
    public void setTotalEntriesAudited(int totalEntriesAudited) { this.totalEntriesAudited = totalEntriesAudited; }
    public int getConflictsDetected() { return conflictsDetected; }
    public void setConflictsDetected(int conflictsDetected) { this.conflictsDetected = conflictsDetected; }
    public int getFacultyClashes() { return facultyClashes; }
    public void setFacultyClashes(int facultyClashes) { this.facultyClashes = facultyClashes; }
    public int getRoomClashes() { return roomClashes; }
    public void setRoomClashes(int roomClashes) { this.roomClashes = roomClashes; }
    public int getSectionClashes() { return sectionClashes; }
    public void setSectionClashes(int sectionClashes) { this.sectionClashes = sectionClashes; }
    public int getCapacityViolations() { return capacityViolations; }
    public void setCapacityViolations(int capacityViolations) { this.capacityViolations = capacityViolations; }
    public List<TimetableConflictDTO> getConflicts() { return conflicts; }
    public void setConflicts(List<TimetableConflictDTO> conflicts) { this.conflicts = conflicts; }
}
