package com.campus.erp.attendance;

import com.campus.erp.auth.User;
import com.campus.erp.student.Student;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "attendance_conflicts", indexes = {
    @Index(name = "idx_conflicts_import", columnList = "import_record_id"),
    @Index(name = "idx_conflicts_session", columnList = "session_id"),
    @Index(name = "idx_conflicts_resolution", columnList = "resolution")
})
public class AttendanceConflict {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "import_record_id", nullable = false)
    private AttendanceImportRecord importRecord;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "existing_record_id")
    private AttendanceRecord existingRecord;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private AttendanceSession session;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Enumerated(EnumType.STRING)
    @Column(name = "existing_status", nullable = false, length = 10)
    private AttendanceStatus existingStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "imported_status", nullable = false, length = 10)
    private AttendanceStatus importedStatus;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ConflictResolution resolution;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resolved_by")
    private User resolvedBy;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @Column(length = 200)
    private String reason;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    public AttendanceConflict() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public AttendanceImportRecord getImportRecord() { return importRecord; }
    public void setImportRecord(AttendanceImportRecord importRecord) { this.importRecord = importRecord; }

    public AttendanceRecord getExistingRecord() { return existingRecord; }
    public void setExistingRecord(AttendanceRecord existingRecord) { this.existingRecord = existingRecord; }

    public AttendanceSession getSession() { return session; }
    public void setSession(AttendanceSession session) { this.session = session; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public AttendanceStatus getExistingStatus() { return existingStatus; }
    public void setExistingStatus(AttendanceStatus existingStatus) { this.existingStatus = existingStatus; }

    public AttendanceStatus getImportedStatus() { return importedStatus; }
    public void setImportedStatus(AttendanceStatus importedStatus) { this.importedStatus = importedStatus; }

    public ConflictResolution getResolution() { return resolution; }
    public void setResolution(ConflictResolution resolution) { this.resolution = resolution; }

    public User getResolvedBy() { return resolvedBy; }
    public void setResolvedBy(User resolvedBy) { this.resolvedBy = resolvedBy; }

    public Instant getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(Instant resolvedAt) { this.resolvedAt = resolvedAt; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public Instant getCreatedAt() { return createdAt; }
}
