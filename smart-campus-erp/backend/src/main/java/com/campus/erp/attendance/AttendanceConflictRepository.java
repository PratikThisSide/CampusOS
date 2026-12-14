package com.campus.erp.attendance;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface AttendanceConflictRepository extends JpaRepository<AttendanceConflict, UUID> {

    Page<AttendanceConflict> findByImportRecordIdOrderByCreatedAt(UUID importRecordId, Pageable pageable);

    @Query("SELECT c FROM AttendanceConflict c " +
           "WHERE (:resolution IS NULL OR c.resolution = :resolution) " +
           "ORDER BY c.createdAt DESC")
    Page<AttendanceConflict> findFiltered(@Param("resolution") ConflictResolution resolution, Pageable pageable);

    long countByImportRecord_AttendanceImport_IdAndResolution(UUID importId, ConflictResolution resolution);

    @EntityGraph(attributePaths = {
        "importRecord", "existingRecord", "session", "student", "resolvedBy"
    })
    Page<AttendanceConflict> findByImportRecord_AttendanceImport_IdOrderByCreatedAtDesc(
        UUID importId, Pageable pageable);
}
