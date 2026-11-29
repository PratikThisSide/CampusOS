package com.campus.erp.exam;

import java.time.Instant;
import java.util.UUID;

public class ExamRegistrationDTO {

    private UUID id;
    private UUID examId;
    private String examTitle;
    private UUID studentId;
    private String studentEnrollmentNo;
    private String studentName;
    private String departmentName;
    private Integer semester;
    private RegistrationStatus registrationStatus;
    private EligibilityStatus eligibilityStatus;
    private String hallTicketNumber;
    private Instant registeredAt;

    public ExamRegistrationDTO() {}

    public static ExamRegistrationDTO fromEntity(ExamRegistration reg) {
        ExamRegistrationDTO dto = new ExamRegistrationDTO();
        dto.setId(reg.getId());
        if (reg.getExam() != null) {
            dto.setExamId(reg.getExam().getId());
            dto.setExamTitle(reg.getExam().getTitle());
        }
        if (reg.getStudent() != null) {
            dto.setStudentId(reg.getStudent().getId());
            dto.setStudentEnrollmentNo(reg.getStudent().getEnrollmentNo());
            dto.setStudentName(reg.getStudent().getFirstName() + " " + reg.getStudent().getLastName());
            if (reg.getStudent().getDepartment() != null) {
                dto.setDepartmentName(reg.getStudent().getDepartment().getName());
            }
            dto.setSemester(reg.getStudent().getSemester());
        }
        dto.setRegistrationStatus(reg.getRegistrationStatus());
        dto.setEligibilityStatus(reg.getEligibilityStatus());
        dto.setHallTicketNumber(reg.getHallTicketNumber());
        dto.setRegisteredAt(reg.getRegisteredAt());
        return dto;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getExamId() { return examId; }
    public void setExamId(UUID examId) { this.examId = examId; }

    public String getExamTitle() { return examTitle; }
    public void setExamTitle(String examTitle) { this.examTitle = examTitle; }

    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }

    public String getStudentEnrollmentNo() { return studentEnrollmentNo; }
    public void setStudentEnrollmentNo(String studentEnrollmentNo) { this.studentEnrollmentNo = studentEnrollmentNo; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }

    public RegistrationStatus getRegistrationStatus() { return registrationStatus; }
    public void setRegistrationStatus(RegistrationStatus registrationStatus) { this.registrationStatus = registrationStatus; }

    public EligibilityStatus getEligibilityStatus() { return eligibilityStatus; }
    public void setEligibilityStatus(EligibilityStatus eligibilityStatus) { this.eligibilityStatus = eligibilityStatus; }

    public String getHallTicketNumber() { return hallTicketNumber; }
    public void setHallTicketNumber(String hallTicketNumber) { this.hallTicketNumber = hallTicketNumber; }

    public Instant getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(Instant registeredAt) { this.registeredAt = registeredAt; }
}
