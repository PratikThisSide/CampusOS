package com.campus.erp.exam;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AcademicAnomalyRepository extends JpaRepository<AcademicAnomaly, UUID> {

    List<AcademicAnomaly> findByExamId(UUID examId);

    List<AcademicAnomaly> findByCourseId(UUID courseId);

    List<AcademicAnomaly> findByStatus(AcademicAnomaly.AnomalyStatus status);

    void deleteByExamIdAndStatus(UUID examId, AcademicAnomaly.AnomalyStatus status);

    @Query("SELECT a FROM AcademicAnomaly a " +
           "LEFT JOIN FETCH a.exam e " +
           "LEFT JOIN FETCH a.course c " +
           "LEFT JOIN FETCH a.academicTerm t " +
           "LEFT JOIN FETCH a.resolvedBy u " +
           "WHERE a.status = :status ORDER BY a.createdAt DESC")
    List<AcademicAnomaly> findByStatusWithDetails(@Param("status") AcademicAnomaly.AnomalyStatus status);

    @Query("SELECT a FROM AcademicAnomaly a " +
           "LEFT JOIN FETCH a.exam e " +
           "LEFT JOIN FETCH a.course c " +
           "LEFT JOIN FETCH a.academicTerm t " +
           "LEFT JOIN FETCH a.resolvedBy u " +
           "ORDER BY a.createdAt DESC")
    List<AcademicAnomaly> findAllWithDetails();

    @Query("SELECT a FROM AcademicAnomaly a " +
           "LEFT JOIN FETCH a.exam e " +
           "LEFT JOIN FETCH a.course c " +
           "LEFT JOIN FETCH a.academicTerm t " +
           "LEFT JOIN FETCH a.resolvedBy u " +
           "WHERE a.id = :id")
    java.util.Optional<AcademicAnomaly> findByIdWithDetails(@Param("id") UUID id);
}
