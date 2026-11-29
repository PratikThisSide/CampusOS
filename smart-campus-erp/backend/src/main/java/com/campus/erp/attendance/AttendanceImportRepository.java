package com.campus.erp.attendance;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface AttendanceImportRepository extends JpaRepository<AttendanceImport, UUID> {

    Page<AttendanceImport> findByUploadedByIdOrderByCreatedAtDesc(UUID uploadedBy, Pageable pageable);

    Page<AttendanceImport> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("SELECT i FROM AttendanceImport i WHERE " +
           "(:status IS NULL OR i.status = :status) " +
           "ORDER BY i.createdAt DESC")
    Page<AttendanceImport> findFiltered(@Param("status") ImportStatus status, Pageable pageable);

    @Query("SELECT i FROM AttendanceImport i WHERE i.uploadedBy.id = :uploadedById " +
           "AND (:status IS NULL OR i.status = :status) ORDER BY i.createdAt DESC")
    Page<AttendanceImport> findFilteredByUploader(
            @Param("uploadedById") UUID uploadedById,
            @Param("status") ImportStatus status,
            Pageable pageable);
}
