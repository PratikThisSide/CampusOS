package com.campus.erp.timetable;

import java.util.UUID;

public class UpdateTimetableEntryRequest {
    private UUID facultyId;
    private UUID classroomId;
    private UUID timeSlotId;
    private RecurrenceType recurrenceType;
    private TimetableEntryStatus status;
    private String notes;

    public UpdateTimetableEntryRequest() {}

    public UpdateTimetableEntryRequest(UUID facultyId, UUID classroomId, UUID timeSlotId, RecurrenceType recurrenceType, TimetableEntryStatus status, String notes) {
        this.facultyId = facultyId;
        this.classroomId = classroomId;
        this.timeSlotId = timeSlotId;
        this.recurrenceType = recurrenceType;
        this.status = status;
        this.notes = notes;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID facultyId;
        private UUID classroomId;
        private UUID timeSlotId;
        private RecurrenceType recurrenceType;
        private TimetableEntryStatus status;
        private String notes;

        public Builder facultyId(UUID id) { this.facultyId = id; return this; }
        public Builder classroomId(UUID id) { this.classroomId = id; return this; }
        public Builder timeSlotId(UUID id) { this.timeSlotId = id; return this; }
        public Builder recurrenceType(RecurrenceType type) { this.recurrenceType = type; return this; }
        public Builder status(TimetableEntryStatus status) { this.status = status; return this; }
        public Builder notes(String notes) { this.notes = notes; return this; }
        public UpdateTimetableEntryRequest build() {
            return new UpdateTimetableEntryRequest(facultyId, classroomId, timeSlotId, recurrenceType, status, notes);
        }
    }

    public UUID getFacultyId() { return facultyId; }
    public void setFacultyId(UUID facultyId) { this.facultyId = facultyId; }
    public UUID getClassroomId() { return classroomId; }
    public void setClassroomId(UUID classroomId) { this.classroomId = classroomId; }
    public UUID getTimeSlotId() { return timeSlotId; }
    public void setTimeSlotId(UUID timeSlotId) { this.timeSlotId = timeSlotId; }
    public RecurrenceType getRecurrenceType() { return recurrenceType; }
    public void setRecurrenceType(RecurrenceType recurrenceType) { this.recurrenceType = recurrenceType; }
    public TimetableEntryStatus getStatus() { return status; }
    public void setStatus(TimetableEntryStatus status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
