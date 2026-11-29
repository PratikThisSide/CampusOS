package com.campus.erp.exam;

import java.time.Instant;
import java.util.UUID;

public class ExamResultDTO {

    private UUID id;
    private UUID examId;
    private String examTitle;
    private String courseCode;
    private String courseName;
    private Integer courseCredits;
    private UUID studentId;
    private String studentEnrollmentNo;
    private String studentName;
    private Double marksObtained;
    private Double maxMarks;
    private Double percentage;
    private String grade;
    private Double gradePoint;
    private ResultStatus resultStatus;
    private String remarks;
    private Instant publishedAt;

    public ExamResultDTO() {}

    public static ExamResultDTO fromEntity(ExamResult r) {
        ExamResultDTO dto = new ExamResultDTO();
        dto.setId(r.getId());
        if (r.getExam() != null) {
            dto.setExamId(r.getExam().getId());
            dto.setExamTitle(r.getExam().getTitle());
            if (r.getExam().getCourse() != null) {
                dto.setCourseCode(r.getExam().getCourse().getCode());
                dto.setCourseName(r.getExam().getCourse().getName());
                dto.setCourseCredits(r.getExam().getCourse().getCredits());
            }
        }
        if (r.getStudent() != null) {
            dto.setStudentId(r.getStudent().getId());
            dto.setStudentEnrollmentNo(r.getStudent().getEnrollmentNo());
            dto.setStudentName(r.getStudent().getFirstName() + " " + r.getStudent().getLastName());
        }
        dto.setMarksObtained(r.getMarksObtained());
        dto.setMaxMarks(r.getMaxMarks());
        dto.setPercentage(r.getPercentage());
        dto.setGrade(r.getGrade());
        dto.setGradePoint(r.getGradePoint());
        dto.setResultStatus(r.getResultStatus());
        dto.setRemarks(r.getRemarks());
        dto.setPublishedAt(r.getPublishedAt());
        return dto;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getExamId() { return examId; }
    public void setExamId(UUID examId) { this.examId = examId; }

    public String getExamTitle() { return examTitle; }
    public void setExamTitle(String examTitle) { this.examTitle = examTitle; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public Integer getCourseCredits() { return courseCredits; }
    public void setCourseCredits(Integer courseCredits) { this.courseCredits = courseCredits; }

    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }

    public String getStudentEnrollmentNo() { return studentEnrollmentNo; }
    public void setStudentEnrollmentNo(String studentEnrollmentNo) { this.studentEnrollmentNo = studentEnrollmentNo; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public Double getMarksObtained() { return marksObtained; }
    public void setMarksObtained(Double marksObtained) { this.marksObtained = marksObtained; }

    public Double getMaxMarks() { return maxMarks; }
    public void setMaxMarks(Double maxMarks) { this.maxMarks = maxMarks; }

    public Double getPercentage() { return percentage; }
    public void setPercentage(Double percentage) { this.percentage = percentage; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public Double getGradePoint() { return gradePoint; }
    public void setGradePoint(Double gradePoint) { this.gradePoint = gradePoint; }

    public ResultStatus getResultStatus() { return resultStatus; }
    public void setResultStatus(ResultStatus resultStatus) { this.resultStatus = resultStatus; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public Instant getPublishedAt() { return publishedAt; }
    public void setPublishedAt(Instant publishedAt) { this.publishedAt = publishedAt; }
}
