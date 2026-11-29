package com.campus.erp.faculty;

import java.util.UUID;

public class FacultyCourseAssignmentDTO {
    private UUID id;
    private UUID facultyId;
    private String facultyName;
    private String employeeId;
    private UUID courseId;
    private String courseCode;
    private String courseName;
    private UUID sectionId;
    private String sectionName;
    private UUID academicTermId;
    private String termName;
    private String academicYear;
    private boolean active;

    public FacultyCourseAssignmentDTO() {}

    public static FacultyCourseAssignmentDTO fromEntity(FacultyCourseAssignment a) {
        FacultyCourseAssignmentDTO dto = new FacultyCourseAssignmentDTO();
        dto.setId(a.getId());
        if (a.getFaculty() != null) {
            dto.setFacultyId(a.getFaculty().getId());
            dto.setFacultyName(a.getFaculty().getFirstName() + " " + a.getFaculty().getLastName());
            dto.setEmployeeId(a.getFaculty().getEmployeeId());
        }
        if (a.getCourse() != null) {
            dto.setCourseId(a.getCourse().getId());
            dto.setCourseCode(a.getCourse().getCode());
            dto.setCourseName(a.getCourse().getName());
        }
        if (a.getSection() != null) {
            dto.setSectionId(a.getSection().getId());
            dto.setSectionName(a.getSection().getSectionName());
        }
        if (a.getAcademicTerm() != null) {
            dto.setAcademicTermId(a.getAcademicTerm().getId());
            dto.setTermName(a.getAcademicTerm().getTermName());
        }
        dto.setAcademicYear(a.getAcademicYear());
        dto.setActive(a.isActive());
        return dto;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getFacultyId() { return facultyId; }
    public void setFacultyId(UUID facultyId) { this.facultyId = facultyId; }

    public String getFacultyName() { return facultyName; }
    public void setFacultyName(String facultyName) { this.facultyName = facultyName; }

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public UUID getCourseId() { return courseId; }
    public void setCourseId(UUID courseId) { this.courseId = courseId; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public UUID getSectionId() { return sectionId; }
    public void setSectionId(UUID sectionId) { this.sectionId = sectionId; }

    public String getSectionName() { return sectionName; }
    public void setSectionName(String sectionName) { this.sectionName = sectionName; }

    public UUID getAcademicTermId() { return academicTermId; }
    public void setAcademicTermId(UUID academicTermId) { this.academicTermId = academicTermId; }

    public String getTermName() { return termName; }
    public void setTermName(String termName) { this.termName = termName; }

    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
