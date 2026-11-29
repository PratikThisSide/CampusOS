package com.campus.erp.timetable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TimetableEntryRepository extends JpaRepository<TimetableEntry, UUID> {

    List<TimetableEntry> findByStatus(TimetableEntryStatus status);

    List<TimetableEntry> findByAcademicTermIdAndStatus(UUID academicTermId, TimetableEntryStatus status);

    List<TimetableEntry> findBySectionIdAndStatus(UUID sectionId, TimetableEntryStatus status);

    @Query("SELECT te FROM TimetableEntry te " +
           "JOIN FETCH te.academicTerm t " +
           "JOIN FETCH te.section s " +
           "JOIN FETCH te.course c " +
           "JOIN FETCH te.faculty f " +
           "JOIN FETCH te.classroom cr " +
           "JOIN FETCH te.timeSlot ts " +
           "WHERE te.id = :id")
    Optional<TimetableEntry> findByIdWithDetails(@Param("id") UUID id);

    @Query("SELECT te FROM TimetableEntry te " +
           "JOIN FETCH te.academicTerm t " +
           "JOIN FETCH te.section s " +
           "JOIN FETCH te.course c " +
           "JOIN FETCH te.faculty f " +
           "JOIN FETCH te.classroom cr " +
           "JOIN FETCH te.timeSlot ts " +
           "WHERE te.section.id = :sectionId " +
           "AND (:termId IS NULL OR te.academicTerm.id = :termId) " +
           "AND te.status = :status " +
           "ORDER BY ts.dayOfWeek, ts.slotOrder")
    List<TimetableEntry> findBySectionAndTermWithDetails(
            @Param("sectionId") UUID sectionId,
            @Param("termId") UUID termId,
            @Param("status") TimetableEntryStatus status
    );

    @Query("SELECT te FROM TimetableEntry te " +
           "JOIN FETCH te.academicTerm t " +
           "JOIN FETCH te.section s " +
           "JOIN FETCH te.course c " +
           "JOIN FETCH te.faculty f " +
           "JOIN FETCH te.classroom cr " +
           "JOIN FETCH te.timeSlot ts " +
           "WHERE te.faculty.id = :facultyId " +
           "AND (:termId IS NULL OR te.academicTerm.id = :termId) " +
           "AND te.status = :status " +
           "ORDER BY ts.dayOfWeek, ts.slotOrder")
    List<TimetableEntry> findByFacultyAndTermWithDetails(
            @Param("facultyId") UUID facultyId,
            @Param("termId") UUID termId,
            @Param("status") TimetableEntryStatus status
    );

    @Query("SELECT te FROM TimetableEntry te " +
           "JOIN FETCH te.academicTerm t " +
           "JOIN FETCH te.section s " +
           "JOIN FETCH te.course c " +
           "JOIN FETCH te.faculty f " +
           "JOIN FETCH te.classroom cr " +
           "JOIN FETCH te.timeSlot ts " +
           "WHERE te.classroom.id = :classroomId " +
           "AND (:termId IS NULL OR te.academicTerm.id = :termId) " +
           "AND te.status = :status " +
           "ORDER BY ts.dayOfWeek, ts.slotOrder")
    List<TimetableEntry> findByClassroomAndTermWithDetails(
            @Param("classroomId") UUID classroomId,
            @Param("termId") UUID termId,
            @Param("status") TimetableEntryStatus status
    );

    @Query("SELECT te FROM TimetableEntry te " +
           "JOIN FETCH te.academicTerm t " +
           "JOIN FETCH te.section s " +
           "JOIN FETCH te.course c " +
           "JOIN FETCH te.faculty f " +
           "JOIN FETCH te.classroom cr " +
           "JOIN FETCH te.timeSlot ts " +
           "WHERE te.academicTerm.id = :termId " +
           "AND te.status = :status")
    List<TimetableEntry> findByAcademicTermIdAndStatusWithDetails(
            @Param("termId") UUID termId,
            @Param("status") TimetableEntryStatus status
    );

    @Query("SELECT te FROM TimetableEntry te " +
           "WHERE te.faculty.id = :facultyId AND te.timeSlot.id = :slotId AND te.status = :status")
    List<TimetableEntry> findFacultyClashes(
            @Param("facultyId") UUID facultyId,
            @Param("slotId") UUID slotId,
            @Param("status") TimetableEntryStatus status
    );

    @Query("SELECT te FROM TimetableEntry te " +
           "WHERE te.classroom.id = :classroomId AND te.timeSlot.id = :slotId AND te.status = :status")
    List<TimetableEntry> findClassroomClashes(
            @Param("classroomId") UUID classroomId,
            @Param("slotId") UUID slotId,
            @Param("status") TimetableEntryStatus status
    );

    @Query("SELECT te FROM TimetableEntry te " +
           "WHERE te.section.id = :sectionId AND te.timeSlot.id = :slotId AND te.status = :status")
    List<TimetableEntry> findSectionClashes(
            @Param("sectionId") UUID sectionId,
            @Param("slotId") UUID slotId,
            @Param("status") TimetableEntryStatus status
    );
}
