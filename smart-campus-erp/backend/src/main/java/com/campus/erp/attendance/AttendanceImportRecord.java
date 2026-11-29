package com.campus.erp.attendance;

import com.campus.erp.student.Student;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "attendance_import_records", indexes = {
    @Index(name = "idx_import_records_import", columnList = "import_id"),
    @Index(name = "idx_import_records_validation", columnList = "validation_status")
})
public class AttendanceImportRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "import_id", nullable = false)
    private AttendanceImport attendanceImport;

    @Column(name = "row_number", nullable = false)
    private int rowNumber;

    @Column(name = "enrollment_no", length = 20)
    private String enrollmentNo;

    @Column(name = "student_name", length = 100)
    private String studentName;

    @Column(name = "course_code", length = 15)
    private String courseCode;

    @Column(name = "section_name", length = 10)
    private String sectionName;

    @Column(name = "session_date")
    private LocalDate sessionDate;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private AttendanceStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "normalized_status", length = 10)
    private AttendanceStatus normalizedStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "matched_student_id")
    private Student matchedStudent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "matched_session_id")
    private AttendanceSession matchedSession;

    @Enumerated(EnumType.STRING)
    @Column(name = "validation_status", nullable = false, length = 20)
    private ImportRecordStatus validationStatus = ImportRecordStatus.PENDING;

    @Column(name = "validation_errors", columnDefinition = "TEXT")
    private String validationErrors;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    public AttendanceImportRecord() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public AttendanceImport getAttendanceImport() { return attendanceImport; }
    public void setAttendanceImport(AttendanceImport attendanceImport) { this.attendanceImport = attendanceImport; }

    public int getRowNumber() { return rowNumber; }
    public void setRowNumber(int rowNumber) { this.rowNumber = rowNumber; }

    public String getEnrollmentNo() { return enrollmentNo; }
    public void setEnrollmentNo(String enrollmentNo) { this.enrollmentNo = enrollmentNo; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getSectionName() { return sectionName; }
    public void setSectionName(String sectionName) { this.sectionName = sectionName; }

    public LocalDate getSessionDate() { return sessionDate; }
    public void setSessionDate(LocalDate sessionDate) { this.sessionDate = sessionDate; }

    public AttendanceStatus getStatus() { return status; }
    public void setStatus(AttendanceStatus status) { this.status = status; }

    public AttendanceStatus getNormalizedStatus() { return normalizedStatus; }
    public void setNormalizedStatus(AttendanceStatus normalizedStatus) { this.normalizedStatus = normalizedStatus; }

    public Student getMatchedStudent() { return matchedStudent; }
    public void setMatchedStudent(Student matchedStudent) { this.matchedStudent = matchedStudent; }

    public AttendanceSession getMatchedSession() { return matchedSession; }
    public void setMatchedSession(AttendanceSession matchedSession) { this.matchedSession = matchedSession; }

    public ImportRecordStatus getValidationStatus() { return validationStatus; }
    public void setValidationStatus(ImportRecordStatus validationStatus) { this.validationStatus = validationStatus; }

    public String getValidationErrors() { return validationErrors; }
    public void setValidationErrors(String validationErrors) { this.validationErrors = validationErrors; }

    public Instant getCreatedAt() { return createdAt; }
}
