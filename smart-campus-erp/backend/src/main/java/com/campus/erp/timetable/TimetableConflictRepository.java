package com.campus.erp.timetable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TimetableConflictRepository extends JpaRepository<TimetableConflict, UUID> {

    @Query("SELECT tc FROM TimetableConflict tc " +
           "JOIN FETCH tc.academicTerm t " +
           "JOIN FETCH tc.entry1 e1 " +
           "JOIN FETCH e1.course " +
           "JOIN FETCH e1.section " +
           "JOIN FETCH e1.faculty " +
           "JOIN FETCH e1.classroom " +
           "JOIN FETCH e1.timeSlot " +
           "LEFT JOIN FETCH tc.entry2 e2 " +
           "LEFT JOIN FETCH e2.course " +
           "LEFT JOIN FETCH e2.section " +
           "LEFT JOIN FETCH e2.faculty " +
           "LEFT JOIN FETCH e2.classroom " +
           "LEFT JOIN FETCH e2.timeSlot " +
           "WHERE (:termId IS NULL OR tc.academicTerm.id = :termId) " +
           "AND (:status IS NULL OR tc.status = :status) " +
           "ORDER BY tc.detectedAt DESC")
    List<TimetableConflict> findConflictsWithDetails(
            @Param("termId") UUID termId,
            @Param("status") ConflictStatus status
    );

    List<TimetableConflict> findByAcademicTermIdAndStatus(UUID academicTermId, ConflictStatus status);

    long countByAcademicTermIdAndStatus(UUID academicTermId, ConflictStatus status);

    long countByStatus(ConflictStatus status);
}
