package com.campus.erp.timetable;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class CreateTimetableEntryRequest {

    @NotNull(message = "Academic Term ID is required")
    private UUID academicTermId;

    @NotNull(message = "Section ID is required")
    private UUID sectionId;

    @NotNull(message = "Course ID is required")
    private UUID courseId;

    @NotNull(message = "Faculty ID is required")
    private UUID facultyId;

    @NotNull(message = "Classroom ID is required")
    private UUID classroomId;

    @NotNull(message = "Time Slot ID is required")
    private UUID timeSlotId;

    private RecurrenceType recurrenceType = RecurrenceType.WEEKLY;
    private String notes;

    public CreateTimetableEntryRequest() {}

    public CreateTimetableEntryRequest(UUID academicTermId, UUID sectionId, UUID courseId, UUID facultyId, UUID classroomId, UUID timeSlotId, RecurrenceType recurrenceType, String notes) {
        this.academicTermId = academicTermId;
        this.sectionId = sectionId;
        this.courseId = courseId;
        this.facultyId = facultyId;
        this.classroomId = classroomId;
        this.timeSlotId = timeSlotId;
        this.recurrenceType = recurrenceType != null ? recurrenceType : RecurrenceType.WEEKLY;
        this.notes = notes;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID academicTermId;
        private UUID sectionId;
        private UUID courseId;
        private UUID facultyId;
        private UUID classroomId;
        private UUID timeSlotId;
        private RecurrenceType recurrenceType = RecurrenceType.WEEKLY;
        private String notes;

        public Builder academicTermId(UUID id) { this.academicTermId = id; return this; }
        public Builder sectionId(UUID id) { this.sectionId = id; return this; }
        public Builder courseId(UUID id) { this.courseId = id; return this; }
        public Builder facultyId(UUID id) { this.facultyId = id; return this; }
        public Builder classroomId(UUID id) { this.classroomId = id; return this; }
        public Builder timeSlotId(UUID id) { this.timeSlotId = id; return this; }
        public Builder recurrenceType(RecurrenceType type) { this.recurrenceType = type; return this; }
        public Builder notes(String notes) { this.notes = notes; return this; }
        public CreateTimetableEntryRequest build() {
            return new CreateTimetableEntryRequest(academicTermId, sectionId, courseId, facultyId, classroomId, timeSlotId, recurrenceType, notes);
        }
    }

    public UUID getAcademicTermId() { return academicTermId; }
    public void setAcademicTermId(UUID academicTermId) { this.academicTermId = academicTermId; }
    public UUID getSectionId() { return sectionId; }
    public void setSectionId(UUID sectionId) { this.sectionId = sectionId; }
    public UUID getCourseId() { return courseId; }
    public void setCourseId(UUID courseId) { this.courseId = courseId; }
    public UUID getFacultyId() { return facultyId; }
    public void setFacultyId(UUID facultyId) { this.facultyId = facultyId; }
    public UUID getClassroomId() { return classroomId; }
    public void setClassroomId(UUID classroomId) { this.classroomId = classroomId; }
    public UUID getTimeSlotId() { return timeSlotId; }
    public void setTimeSlotId(UUID timeSlotId) { this.timeSlotId = timeSlotId; }
    public RecurrenceType getRecurrenceType() { return recurrenceType; }
    public void setRecurrenceType(RecurrenceType recurrenceType) { this.recurrenceType = recurrenceType; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
