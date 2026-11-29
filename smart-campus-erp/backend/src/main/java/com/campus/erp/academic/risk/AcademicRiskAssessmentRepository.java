package com.campus.erp.academic.risk;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AcademicRiskAssessmentRepository extends JpaRepository<AcademicRiskAssessment, UUID> {

    @Query("SELECT a FROM AcademicRiskAssessment a " +
           "LEFT JOIN FETCH a.factorEvidences " +
           "LEFT JOIN FETCH a.student s " +
           "LEFT JOIN FETCH s.department " +
           "WHERE a.id = :id")
    Optional<AcademicRiskAssessment> findByIdWithEvidence(@Param("id") UUID id);

    @Query("SELECT a FROM AcademicRiskAssessment a " +
           "LEFT JOIN FETCH a.factorEvidences " +
           "LEFT JOIN FETCH a.student s " +
           "LEFT JOIN FETCH s.department " +
           "WHERE a.student.id = :studentId " +
           "ORDER BY a.assessedAt DESC")
    List<AcademicRiskAssessment> findByStudentIdOrderByAssessedAtDescWithEvidence(@Param("studentId") UUID studentId);

    Optional<AcademicRiskAssessment> findFirstByStudentIdOrderByAssessedAtDesc(UUID studentId);

    Page<AcademicRiskAssessment> findByStudentIdOrderByAssessedAtDesc(UUID studentId, Pageable pageable);

    @Query("SELECT a FROM AcademicRiskAssessment a " +
           "LEFT JOIN FETCH a.factorEvidences " +
           "LEFT JOIN FETCH a.student s " +
           "LEFT JOIN FETCH s.department d " +
           "WHERE (:enforceScope = false OR s.id IN :accessibleIds) " +
           "AND (:riskLevel IS NULL OR a.riskLevel = :riskLevel) " +
           "AND (:departmentId IS NULL OR d.id = :departmentId) " +
           "ORDER BY a.assessedAt DESC")
    Page<AcademicRiskAssessment> findAllScoped(
            @Param("enforceScope") boolean enforceScope,
            @Param("accessibleIds") Collection<UUID> accessibleIds,
            @Param("riskLevel") RiskLevel riskLevel,
            @Param("departmentId") UUID departmentId,
            Pageable pageable
    );

    @Query("SELECT COUNT(a) FROM AcademicRiskAssessment a " +
           "WHERE (:enforceScope = false OR a.student.id IN :accessibleIds)")
    long countScoped(
            @Param("enforceScope") boolean enforceScope,
            @Param("accessibleIds") Collection<UUID> accessibleIds
    );

    @Query("SELECT COUNT(a) FROM AcademicRiskAssessment a " +
           "WHERE (:enforceScope = false OR a.student.id IN :accessibleIds) " +
           "AND a.riskLevel = :riskLevel")
    long countScopedByRiskLevel(
            @Param("enforceScope") boolean enforceScope,
            @Param("accessibleIds") Collection<UUID> accessibleIds,
            @Param("riskLevel") RiskLevel riskLevel
    );

    @Query("SELECT AVG(a.riskScore) FROM AcademicRiskAssessment a " +
           "WHERE (:enforceScope = false OR a.student.id IN :accessibleIds)")
    Double averageScoreScoped(
            @Param("enforceScope") boolean enforceScope,
            @Param("accessibleIds") Collection<UUID> accessibleIds
    );
}
