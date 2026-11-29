package com.campus.erp.exam;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class MarksEntryRowDTO {

    @NotNull(message = "Student ID is required")
    private UUID studentId;

    private String enrollmentNo;
    private String studentName;
    private Double marksObtained;
    private Double maxMarks;
    private ResultStatus resultStatus = ResultStatus.PASS;
    private String remarks;

    public MarksEntryRowDTO() {}

    public MarksEntryRowDTO(UUID studentId, Double marksObtained, ResultStatus resultStatus) {
        this.studentId = studentId;
        this.marksObtained = marksObtained;
        this.resultStatus = resultStatus != null ? resultStatus : ResultStatus.PASS;
    }

    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }

    public String getEnrollmentNo() { return enrollmentNo; }
    public void setEnrollmentNo(String enrollmentNo) { this.enrollmentNo = enrollmentNo; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public Double getMarksObtained() { return marksObtained; }
    public void setMarksObtained(Double marksObtained) { this.marksObtained = marksObtained; }

    public Double getMaxMarks() { return maxMarks; }
    public void setMaxMarks(Double maxMarks) { this.maxMarks = maxMarks; }

    public ResultStatus getResultStatus() { return resultStatus; }
    public void setResultStatus(ResultStatus resultStatus) { this.resultStatus = resultStatus; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
