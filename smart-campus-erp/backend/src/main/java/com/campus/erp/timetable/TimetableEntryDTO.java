package com.campus.erp.timetable;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.UUID;

public class TimetableEntryDTO {
    private UUID id;
    private UUID academicTermId;
    private String termName;
    private UUID sectionId;
    private String sectionName;
    private UUID courseId;
    private String courseCode;
    private String courseName;
    private Integer credits;
    private UUID facultyId;
    private String facultyName;
    private String facultyEmail;
    private UUID classroomId;
    private String roomNumber;
    private String building;
    private Integer roomCapacity;
    private RoomType roomType;
    private UUID timeSlotId;
    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private String slotLabel;
    private RecurrenceType recurrenceType;
    private TimetableEntryStatus status;
    private String notes;

    public TimetableEntryDTO() {}

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final TimetableEntryDTO dto = new TimetableEntryDTO();

        public Builder id(UUID id) { dto.id = id; return this; }
        public Builder academicTermId(UUID id) { dto.academicTermId = id; return this; }
        public Builder termName(String name) { dto.termName = name; return this; }
        public Builder sectionId(UUID id) { dto.sectionId = id; return this; }
        public Builder sectionName(String name) { dto.sectionName = name; return this; }
        public Builder courseId(UUID id) { dto.courseId = id; return this; }
        public Builder courseCode(String code) { dto.courseCode = code; return this; }
        public Builder courseName(String name) { dto.courseName = name; return this; }
        public Builder credits(Integer credits) { dto.credits = credits; return this; }
        public Builder facultyId(UUID id) { dto.facultyId = id; return this; }
        public Builder facultyName(String name) { dto.facultyName = name; return this; }
        public Builder facultyEmail(String email) { dto.facultyEmail = email; return this; }
        public Builder classroomId(UUID id) { dto.classroomId = id; return this; }
        public Builder roomNumber(String num) { dto.roomNumber = num; return this; }
        public Builder building(String building) { dto.building = building; return this; }
        public Builder roomCapacity(Integer cap) { dto.roomCapacity = cap; return this; }
        public Builder roomType(RoomType type) { dto.roomType = type; return this; }
        public Builder timeSlotId(UUID id) { dto.timeSlotId = id; return this; }
        public Builder dayOfWeek(DayOfWeek day) { dto.dayOfWeek = day; return this; }
        public Builder startTime(LocalTime time) { dto.startTime = time; return this; }
        public Builder endTime(LocalTime time) { dto.endTime = time; return this; }
        public Builder slotLabel(String label) { dto.slotLabel = label; return this; }
        public Builder recurrenceType(RecurrenceType type) { dto.recurrenceType = type; return this; }
        public Builder status(TimetableEntryStatus status) { dto.status = status; return this; }
        public Builder notes(String notes) { dto.notes = notes; return this; }

        public TimetableEntryDTO build() {
            return dto;
        }
    }

    public static TimetableEntryDTO fromEntity(TimetableEntry te) {
        if (te == null) return null;

        var builder = builder()
                .id(te.getId())
                .recurrenceType(te.getRecurrenceType())
                .status(te.getStatus())
                .notes(te.getNotes());

        if (te.getAcademicTerm() != null) {
            builder.academicTermId(te.getAcademicTerm().getId())
                   .termName(te.getAcademicTerm().getTermName());
        }

        if (te.getSection() != null) {
            builder.sectionId(te.getSection().getId())
                   .sectionName(te.getSection().getSectionName());
        }

        if (te.getCourse() != null) {
            builder.courseId(te.getCourse().getId())
                   .courseCode(te.getCourse().getCode())
                   .courseName(te.getCourse().getName())
                   .credits(te.getCourse().getCredits());
        }

        if (te.getFaculty() != null) {
            builder.facultyId(te.getFaculty().getId())
                   .facultyName(te.getFaculty().getFirstName() + " " + te.getFaculty().getLastName())
                   .facultyEmail(te.getFaculty().getEmail());
        }

        if (te.getClassroom() != null) {
            builder.classroomId(te.getClassroom().getId())
                   .roomNumber(te.getClassroom().getRoomNumber())
                   .building(te.getClassroom().getBuilding())
                   .roomCapacity(te.getClassroom().getCapacity())
                   .roomType(te.getClassroom().getRoomType());
        }

        if (te.getTimeSlot() != null) {
            builder.timeSlotId(te.getTimeSlot().getId())
                   .dayOfWeek(te.getTimeSlot().getDayOfWeek())
                   .startTime(te.getTimeSlot().getStartTime())
                   .endTime(te.getTimeSlot().getEndTime())
                   .slotLabel(te.getTimeSlot().getSlotLabel());
        }

        return builder.build();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getAcademicTermId() { return academicTermId; }
    public void setAcademicTermId(UUID academicTermId) { this.academicTermId = academicTermId; }
    public String getTermName() { return termName; }
    public void setTermName(String termName) { this.termName = termName; }
    public UUID getSectionId() { return sectionId; }
    public void setSectionId(UUID sectionId) { this.sectionId = sectionId; }
    public String getSectionName() { return sectionName; }
    public void setSectionName(String sectionName) { this.sectionName = sectionName; }
    public UUID getCourseId() { return courseId; }
    public void setCourseId(UUID courseId) { this.courseId = courseId; }
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public Integer getCredits() { return credits; }
    public void setCredits(Integer credits) { this.credits = credits; }
    public UUID getFacultyId() { return facultyId; }
    public void setFacultyId(UUID facultyId) { this.facultyId = facultyId; }
    public String getFacultyName() { return facultyName; }
    public void setFacultyName(String facultyName) { this.facultyName = facultyName; }
    public String getFacultyEmail() { return facultyEmail; }
    public void setFacultyEmail(String facultyEmail) { this.facultyEmail = facultyEmail; }
    public UUID getClassroomId() { return classroomId; }
    public void setClassroomId(UUID classroomId) { this.classroomId = classroomId; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public String getBuilding() { return building; }
    public void setBuilding(String building) { this.building = building; }
    public Integer getRoomCapacity() { return roomCapacity; }
    public void setRoomCapacity(Integer roomCapacity) { this.roomCapacity = roomCapacity; }
    public RoomType getRoomType() { return roomType; }
    public void setRoomType(RoomType roomType) { this.roomType = roomType; }
    public UUID getTimeSlotId() { return timeSlotId; }
    public void setTimeSlotId(UUID timeSlotId) { this.timeSlotId = timeSlotId; }
    public DayOfWeek getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(DayOfWeek dayOfWeek) { this.dayOfWeek = dayOfWeek; }
    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
    public String getSlotLabel() { return slotLabel; }
    public void setSlotLabel(String slotLabel) { this.slotLabel = slotLabel; }
    public RecurrenceType getRecurrenceType() { return recurrenceType; }
    public void setRecurrenceType(RecurrenceType recurrenceType) { this.recurrenceType = recurrenceType; }
    public TimetableEntryStatus getStatus() { return status; }
    public void setStatus(TimetableEntryStatus status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
