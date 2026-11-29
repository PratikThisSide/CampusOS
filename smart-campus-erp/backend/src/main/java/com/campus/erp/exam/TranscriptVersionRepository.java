package com.campus.erp.exam;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TranscriptVersionRepository extends JpaRepository<TranscriptVersion, UUID> {

    List<TranscriptVersion> findByStudentIdOrderByVersionNumberDesc(UUID studentId);

    Optional<TranscriptVersion> findByVerificationCode(String verificationCode);

    @Query("SELECT tv FROM TranscriptVersion tv " +
           "WHERE tv.student.id = :studentId AND tv.isOfficial = true AND tv.isInvalidated = false " +
           "ORDER BY tv.versionNumber DESC")
    List<TranscriptVersion> findCurrentOfficialByStudentId(@Param("studentId") UUID studentId);

    @Query("SELECT COALESCE(MAX(tv.versionNumber), 0) FROM TranscriptVersion tv WHERE tv.student.id = :studentId")
    Integer findMaxVersionNumberByStudentId(@Param("studentId") UUID studentId);
}
