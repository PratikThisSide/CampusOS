package com.campus.erp.attendance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface AttendanceImportRecordRepository extends JpaRepository<AttendanceImportRecord, UUID> {

    List<AttendanceImportRecord> findByAttendanceImportIdOrderByRowNumber(UUID importId);

    @Query("SELECT r FROM AttendanceImportRecord r " +
           "WHERE r.attendanceImport.id = :importId " +
           "AND r.validationStatus = :status " +
           "ORDER BY r.rowNumber")
    List<AttendanceImportRecord> findByImportIdAndStatus(@Param("importId") UUID importId, @Param("status") ImportRecordStatus status);

    long countByAttendanceImportIdAndValidationStatus(UUID importId, ImportRecordStatus status);

    @Query("SELECT r.validationStatus, COUNT(r) FROM AttendanceImportRecord r " +
           "WHERE r.attendanceImport.id = :importId " +
           "GROUP BY r.validationStatus")
    List<Object[]> countByValidationStatus(@Param("importId") UUID importId);
}
