package com.campus.erp.exam;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public class ExamDTO {

    private UUID id;
    private UUID academicTermId;
    private String termName;
    private UUID courseId;
    private String courseCode;
    private String courseName;
    private Integer courseCredits;
    private UUID sectionId;
    private String sectionName;
    private ExamType examType;
    private String title;
    private LocalDate examDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private UUID classroomId;
    private String roomNumber;
    private String building;
    private Double maxMarks;
    private Double passingMarks;
    private Double weightage;
    private ExamStatus status;
    private String instructions;
    private Long registeredCount;
    private Instant createdAt;

    public ExamDTO() {}

    public static ExamDTO fromEntity(Exam exam, Long registeredCount) {
        ExamDTO dto = new ExamDTO();
        dto.setId(exam.getId());
        if (exam.getAcademicTerm() != null) {
            dto.setAcademicTermId(exam.getAcademicTerm().getId());
            dto.setTermName(exam.getAcademicTerm().getTermName());
        }
        if (exam.getCourse() != null) {
            dto.setCourseId(exam.getCourse().getId());
            dto.setCourseCode(exam.getCourse().getCode());
            dto.setCourseName(exam.getCourse().getName());
            dto.setCourseCredits(exam.getCourse().getCredits());
        }
        if (exam.getSection() != null) {
            dto.setSectionId(exam.getSection().getId());
            dto.setSectionName(exam.getSection().getSectionName());
        }
        dto.setExamType(exam.getExamType());
        dto.setTitle(exam.getTitle());
        dto.setExamDate(exam.getExamDate());
        dto.setStartTime(exam.getStartTime());
        dto.setEndTime(exam.getEndTime());
        if (exam.getClassroom() != null) {
            dto.setClassroomId(exam.getClassroom().getId());
            dto.setRoomNumber(exam.getClassroom().getRoomNumber());
            dto.setBuilding(exam.getClassroom().getBuilding());
        }
        dto.setMaxMarks(exam.getMaxMarks());
        dto.setPassingMarks(exam.getPassingMarks());
        dto.setWeightage(exam.getWeightage());
        dto.setStatus(exam.getStatus());
        dto.setInstructions(exam.getInstructions());
        dto.setRegisteredCount(registeredCount != null ? registeredCount : 0L);
        dto.setCreatedAt(exam.getCreatedAt());
        return dto;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getAcademicTermId() { return academicTermId; }
    public void setAcademicTermId(UUID academicTermId) { this.academicTermId = academicTermId; }

    public String getTermName() { return termName; }
    public void setTermName(String termName) { this.termName = termName; }

    public UUID getCourseId() { return courseId; }
    public void setCourseId(UUID courseId) { this.courseId = courseId; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public Integer getCourseCredits() { return courseCredits; }
    public void setCourseCredits(Integer courseCredits) { this.courseCredits = courseCredits; }

    public UUID getSectionId() { return sectionId; }
    public void setSectionId(UUID sectionId) { this.sectionId = sectionId; }

    public String getSectionName() { return sectionName; }
    public void setSectionName(String sectionName) { this.sectionName = sectionName; }

    public ExamType getExamType() { return examType; }
    public void setExamType(ExamType examType) { this.examType = examType; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public LocalDate getExamDate() { return examDate; }
    public void setExamDate(LocalDate examDate) { this.examDate = examDate; }

    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }

    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }

    public UUID getClassroomId() { return classroomId; }
    public void setClassroomId(UUID classroomId) { this.classroomId = classroomId; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public String getBuilding() { return building; }
    public void setBuilding(String building) { this.building = building; }

    public Double getMaxMarks() { return maxMarks; }
    public void setMaxMarks(Double maxMarks) { this.maxMarks = maxMarks; }

    public Double getPassingMarks() { return passingMarks; }
    public void setPassingMarks(Double passingMarks) { this.passingMarks = passingMarks; }

    public Double getWeightage() { return weightage; }
    public void setWeightage(Double weightage) { this.weightage = weightage; }

    public ExamStatus getStatus() { return status; }
    public void setStatus(ExamStatus status) { this.status = status; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }

    public Long getRegisteredCount() { return registeredCount; }
    public void setRegisteredCount(Long registeredCount) { this.registeredCount = registeredCount; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
