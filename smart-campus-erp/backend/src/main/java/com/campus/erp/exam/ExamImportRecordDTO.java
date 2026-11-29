package com.campus.erp.exam;

import com.campus.erp.attendance.ImportRecordStatus;
import java.util.UUID;

public class ExamImportRecordDTO {

    private UUID id;
    private int rowNumber;
    private String enrollmentNo;
    private String studentName;
    private String courseCode;
    private Double marksObtained;
    private Double maxMarks;
    private ImportRecordStatus validationStatus;
    private String validationError;

    public ExamImportRecordDTO() {}

    public static ExamImportRecordDTO fromEntity(ExamImportRecord r) {
        ExamImportRecordDTO dto = new ExamImportRecordDTO();
        dto.setId(r.getId());
        dto.setRowNumber(r.getRowNumber());
        dto.setEnrollmentNo(r.getEnrollmentNo());
        dto.setStudentName(r.getStudentName());
        dto.setCourseCode(r.getCourseCode());
        dto.setMarksObtained(r.getMarksObtained());
        dto.setMaxMarks(r.getMaxMarks());
        dto.setValidationStatus(r.getValidationStatus());
        dto.setValidationError(r.getValidationError());
        return dto;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public int getRowNumber() { return rowNumber; }
    public void setRowNumber(int rowNumber) { this.rowNumber = rowNumber; }

    public String getEnrollmentNo() { return enrollmentNo; }
    public void setEnrollmentNo(String enrollmentNo) { this.enrollmentNo = enrollmentNo; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public Double getMarksObtained() { return marksObtained; }
    public void setMarksObtained(Double marksObtained) { this.marksObtained = marksObtained; }

    public Double getMaxMarks() { return maxMarks; }
    public void setMaxMarks(Double maxMarks) { this.maxMarks = maxMarks; }

    public ImportRecordStatus getValidationStatus() { return validationStatus; }
    public void setValidationStatus(ImportRecordStatus validationStatus) { this.validationStatus = validationStatus; }

    public String getValidationError() { return validationError; }
    public void setValidationError(String validationError) { this.validationError = validationError; }
}
