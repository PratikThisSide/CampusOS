package com.campus.erp.academic.intervention;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AcademicInterventionRepository extends JpaRepository<AcademicIntervention, UUID> {

    List<AcademicIntervention> findByStudentIdOrderByCreatedAtDesc(UUID studentId);

    Page<AcademicIntervention> findByStudentIdOrderByCreatedAtDesc(UUID studentId, Pageable pageable);

    @Query("SELECT ai FROM AcademicIntervention ai WHERE ai.student.id = :studentId AND ai.status NOT IN :terminalStatuses")
    List<AcademicIntervention> findActiveByStudentId(
            @Param("studentId") UUID studentId,
            @Param("terminalStatuses") Collection<InterventionStatus> terminalStatuses
    );

    boolean existsByStudentIdAndInterventionTypeAndStatusNotIn(
            UUID studentId,
            InterventionType interventionType,
            Collection<InterventionStatus> terminalStatuses
    );

    @Query("SELECT ai FROM AcademicIntervention ai " +
           "WHERE (:studentId IS NULL OR ai.student.id = :studentId) " +
           "AND (:deptId IS NULL OR ai.student.department.id = :deptId) " +
           "AND (:status IS NULL OR ai.status = :status) " +
           "AND (:priority IS NULL OR ai.priority = :priority) " +
           "AND (:type IS NULL OR ai.interventionType = :type) " +
           "AND (:facultyId IS NULL OR ai.assignedFaculty.id = :facultyId) " +
           "AND (:studentIds IS NULL OR ai.student.id IN :studentIds) " +
           "AND (:overdueOnly = FALSE OR (ai.dueDate IS NOT NULL AND ai.dueDate < :now AND ai.status NOT IN :terminalStatuses)) " +
           "ORDER BY ai.createdAt DESC")
    Page<AcademicIntervention> findFiltered(
            @Param("studentId") UUID studentId,
            @Param("deptId") UUID deptId,
            @Param("status") InterventionStatus status,
            @Param("priority") InterventionPriority priority,
            @Param("type") InterventionType type,
            @Param("facultyId") UUID facultyId,
            @Param("studentIds") Collection<UUID> studentIds,
            @Param("overdueOnly") boolean overdueOnly,
            @Param("now") Instant now,
            @Param("terminalStatuses") Collection<InterventionStatus> terminalStatuses,
            Pageable pageable
    );

    @Query("SELECT COUNT(ai) FROM AcademicIntervention ai WHERE ai.status NOT IN :terminalStatuses")
    long countActive(@Param("terminalStatuses") Collection<InterventionStatus> terminalStatuses);

    @Query("SELECT COUNT(ai) FROM AcademicIntervention ai WHERE ai.dueDate IS NOT NULL AND ai.dueDate < :now AND ai.status NOT IN :terminalStatuses")
    long countOverdue(@Param("now") Instant now, @Param("terminalStatuses") Collection<InterventionStatus> terminalStatuses);

    long countByStatus(InterventionStatus status);

    long countByPriority(InterventionPriority priority);

    @Query("SELECT ai FROM AcademicIntervention ai WHERE ai.status NOT IN :terminalStatuses AND ai.dueDate IS NOT NULL AND ai.dueDate < :cutoff")
    List<AcademicIntervention> findOverdueInterventions(
            @Param("cutoff") Instant cutoff,
            @Param("terminalStatuses") Collection<InterventionStatus> terminalStatuses
    );

    @Query("SELECT ai FROM AcademicIntervention ai WHERE ai.status = :status AND ai.acknowledgedAt IS NULL AND ai.assignedAt IS NOT NULL AND ai.assignedAt < :cutoff")
    List<AcademicIntervention> findUnacknowledgedInterventions(
            @Param("status") InterventionStatus status,
            @Param("cutoff") Instant cutoff
    );

    long countByHealth(InterventionHealth health);

    @Query("SELECT COUNT(ai) FROM AcademicIntervention ai WHERE ai.isRecurring = TRUE")
    long countRecurring();

    @Query("SELECT COUNT(ai) FROM AcademicIntervention ai WHERE ai.assignedFaculty.id = :facultyId AND ai.status NOT IN :terminalStatuses")
    long countActiveByFacultyId(
            @Param("facultyId") UUID facultyId,
            @Param("terminalStatuses") Collection<InterventionStatus> terminalStatuses
    );

    @Query("SELECT ai FROM AcademicIntervention ai WHERE ai.student.id = :studentId AND ai.interventionType = :type AND ai.status = 'RESOLVED' ORDER BY ai.updatedAt DESC")
    List<AcademicIntervention> findResolvedByStudentIdAndType(
            @Param("studentId") UUID studentId,
            @Param("type") InterventionType type
    );

    @Query("SELECT ai FROM AcademicIntervention ai WHERE ai.status NOT IN :terminalStatuses")
    List<AcademicIntervention> findAllActive(@Param("terminalStatuses") Collection<InterventionStatus> terminalStatuses);

    @Query("SELECT ai FROM AcademicIntervention ai " +
           "WHERE (:search IS NULL OR LOWER(ai.student.firstName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR LOWER(ai.student.lastName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR LOWER(ai.student.enrollmentNo) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR LOWER(ai.title) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))) " +
           "AND (:studentId IS NULL OR ai.student.id = :studentId) " +
           "AND (:deptId IS NULL OR ai.student.department.id = :deptId) " +
           "AND (:status IS NULL OR ai.status = :status) " +
           "AND (:priority IS NULL OR ai.priority = :priority) " +
           "AND (:type IS NULL OR ai.interventionType = :type) " +
           "AND (:health IS NULL OR ai.health = :health) " +
           "AND (:facultyId IS NULL OR ai.assignedFaculty.id = :facultyId) " +
           "AND (:isRecurring IS NULL OR ai.isRecurring = :isRecurring) " +
           "AND (:studentIds IS NULL OR ai.student.id IN :studentIds) " +
           "AND (:overdueOnly = FALSE OR ((ai.dueDate IS NOT NULL AND ai.dueDate < :now) OR (ai.completionSlaDueAt IS NOT NULL AND ai.completionSlaDueAt < :now)) AND ai.status NOT IN :terminalStatuses) " +
           "ORDER BY ai.createdAt DESC")
    Page<AcademicIntervention> findAdvancedFiltered(
            @Param("search") String search,
            @Param("studentId") UUID studentId,
            @Param("deptId") UUID deptId,
            @Param("status") InterventionStatus status,
            @Param("priority") InterventionPriority priority,
            @Param("type") InterventionType type,
            @Param("health") InterventionHealth health,
            @Param("facultyId") UUID facultyId,
            @Param("isRecurring") Boolean isRecurring,
            @Param("studentIds") Collection<UUID> studentIds,
            @Param("overdueOnly") boolean overdueOnly,
            @Param("now") Instant now,
            @Param("terminalStatuses") Collection<InterventionStatus> terminalStatuses,
            Pageable pageable
    );
}
