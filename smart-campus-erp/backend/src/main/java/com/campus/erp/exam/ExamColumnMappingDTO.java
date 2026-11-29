package com.campus.erp.exam;

import java.util.UUID;

public class ExamColumnMappingDTO {

    private UUID examId;
    private String enrollmentNoColumn;
    private String studentNameColumn;
    private String marksColumn;
    private String maxMarksColumn;

    public ExamColumnMappingDTO() {}

    public UUID getExamId() { return examId; }
    public void setExamId(UUID examId) { this.examId = examId; }

    public String getEnrollmentNoColumn() { return enrollmentNoColumn; }
    public void setEnrollmentNoColumn(String enrollmentNoColumn) { this.enrollmentNoColumn = enrollmentNoColumn; }

    public String getStudentNameColumn() { return studentNameColumn; }
    public void setStudentNameColumn(String studentNameColumn) { this.studentNameColumn = studentNameColumn; }

    public String getMarksColumn() { return marksColumn; }
    public void setMarksColumn(String marksColumn) { this.marksColumn = marksColumn; }

    public String getMaxMarksColumn() { return maxMarksColumn; }
    public void setMaxMarksColumn(String maxMarksColumn) { this.maxMarksColumn = maxMarksColumn; }
}
