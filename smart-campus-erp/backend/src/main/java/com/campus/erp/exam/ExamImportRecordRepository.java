package com.campus.erp.exam;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ExamImportRecordRepository extends JpaRepository<ExamImportRecord, UUID> {

    @Query("SELECT r FROM ExamImportRecord r WHERE r.examImport.id = :importId ORDER BY r.rowNumber ASC")
    List<ExamImportRecord> findByImportIdOrderByRowNumberAsc(@Param("importId") UUID importId);
}
