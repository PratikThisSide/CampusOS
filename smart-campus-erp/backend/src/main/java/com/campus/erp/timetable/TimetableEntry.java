package com.campus.erp.timetable;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.course.Course;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.section.Section;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "timetable_entries")
public class TimetableEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "academic_term_id", nullable = false)
    private AcademicTerm academicTerm;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "section_id", nullable = false)
    private Section section;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "faculty_id", nullable = false)
    private Faculty faculty;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "classroom_id", nullable = false)
    private Classroom classroom;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "time_slot_id", nullable = false)
    private TimeSlot timeSlot;

    @Enumerated(EnumType.STRING)
    @Column(name = "recurrence_type", nullable = false, length = 20)
    private RecurrenceType recurrenceType = RecurrenceType.WEEKLY;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TimetableEntryStatus status = TimetableEntryStatus.ACTIVE;

    @Column(name = "notes", length = 255)
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public TimetableEntry() {}

    public TimetableEntry(AcademicTerm academicTerm, Section section, Course course, Faculty faculty, Classroom classroom, TimeSlot timeSlot, RecurrenceType recurrenceType, TimetableEntryStatus status, String notes) {
        this.academicTerm = academicTerm;
        this.section = section;
        this.course = course;
        this.faculty = faculty;
        this.classroom = classroom;
        this.timeSlot = timeSlot;
        this.recurrenceType = recurrenceType != null ? recurrenceType : RecurrenceType.WEEKLY;
        this.status = status != null ? status : TimetableEntryStatus.ACTIVE;
        this.notes = notes;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private AcademicTerm academicTerm;
        private Section section;
        private Course course;
        private Faculty faculty;
        private Classroom classroom;
        private TimeSlot timeSlot;
        private RecurrenceType recurrenceType = RecurrenceType.WEEKLY;
        private TimetableEntryStatus status = TimetableEntryStatus.ACTIVE;
        private String notes;

        public Builder academicTerm(AcademicTerm academicTerm) { this.academicTerm = academicTerm; return this; }
        public Builder section(Section section) { this.section = section; return this; }
        public Builder course(Course course) { this.course = course; return this; }
        public Builder faculty(Faculty faculty) { this.faculty = faculty; return this; }
        public Builder classroom(Classroom classroom) { this.classroom = classroom; return this; }
        public Builder timeSlot(TimeSlot timeSlot) { this.timeSlot = timeSlot; return this; }
        public Builder recurrenceType(RecurrenceType recurrenceType) { this.recurrenceType = recurrenceType; return this; }
        public Builder status(TimetableEntryStatus status) { this.status = status; return this; }
        public Builder notes(String notes) { this.notes = notes; return this; }
        public TimetableEntry build() {
            return new TimetableEntry(academicTerm, section, course, faculty, classroom, timeSlot, recurrenceType, status, notes);
        }
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public AcademicTerm getAcademicTerm() { return academicTerm; }
    public void setAcademicTerm(AcademicTerm academicTerm) { this.academicTerm = academicTerm; }

    public Section getSection() { return section; }
    public void setSection(Section section) { this.section = section; }

    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }

    public Faculty getFaculty() { return faculty; }
    public void setFaculty(Faculty faculty) { this.faculty = faculty; }

    public Classroom getClassroom() { return classroom; }
    public void setClassroom(Classroom classroom) { this.classroom = classroom; }

    public TimeSlot getTimeSlot() { return timeSlot; }
    public void setTimeSlot(TimeSlot timeSlot) { this.timeSlot = timeSlot; }

    public RecurrenceType getRecurrenceType() { return recurrenceType; }
    public void setRecurrenceType(RecurrenceType recurrenceType) { this.recurrenceType = recurrenceType; }

    public TimetableEntryStatus getStatus() { return status; }
    public void setStatus(TimetableEntryStatus status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
