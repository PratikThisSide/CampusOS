package com.campus.erp.exam;

import com.campus.erp.attendance.ImportRecordStatus;
import com.campus.erp.student.Student;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "exam_import_records", indexes = {
    @Index(name = "idx_exam_import_records_import", columnList = "import_id"),
    @Index(name = "idx_exam_import_records_status", columnList = "validation_status")
})
public class ExamImportRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "import_id", nullable = false)
    private ExamImport examImport;

    @Column(name = "row_number", nullable = false)
    private int rowNumber;

    @Column(name = "enrollment_no", length = 50)
    private String enrollmentNo;

    @Column(name = "student_name", length = 100)
    private String studentName;

    @Column(name = "course_code", length = 20)
    private String courseCode;

    @Column(name = "marks_obtained")
    private Double marksObtained;

    @Column(name = "max_marks")
    private Double maxMarks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "matched_student_id")
    private Student matchedStudent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "matched_exam_id")
    private Exam matchedExam;

    @Enumerated(EnumType.STRING)
    @Column(name = "validation_status", nullable = false, length = 20)
    private ImportRecordStatus validationStatus = ImportRecordStatus.PENDING;

    @Column(name = "validation_error", length = 255)
    private String validationError;

    @CreationTimestamp
    private Instant createdAt;

    public ExamImportRecord() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public ExamImport getExamImport() { return examImport; }
    public void setExamImport(ExamImport examImport) { this.examImport = examImport; }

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

    public Student getMatchedStudent() { return matchedStudent; }
    public void setMatchedStudent(Student matchedStudent) { this.matchedStudent = matchedStudent; }

    public Exam getMatchedExam() { return matchedExam; }
    public void setMatchedExam(Exam matchedExam) { this.matchedExam = matchedExam; }

    public ImportRecordStatus getValidationStatus() { return validationStatus; }
    public void setValidationStatus(ImportRecordStatus validationStatus) { this.validationStatus = validationStatus; }

    public String getValidationError() { return validationError; }
    public void setValidationError(String validationError) { this.validationError = validationError; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
