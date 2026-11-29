package com.campus.erp.finance;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentFeeAssignmentRepository extends JpaRepository<StudentFeeAssignment, UUID> {

    Optional<StudentFeeAssignment> findByStudentIdAndFeeStructureId(UUID studentId, UUID feeStructureId);

    List<StudentFeeAssignment> findByStudentId(UUID studentId);

    List<StudentFeeAssignment> findByStudentIdOrderByDueDateAsc(UUID studentId);

    @Query("SELECT sfa FROM StudentFeeAssignment sfa WHERE " +
           "(:studentId IS NULL OR sfa.student.id = :studentId) AND " +
           "(:structureId IS NULL OR sfa.feeStructure.id = :structureId) AND " +
           "(:status IS NULL OR sfa.status = :status) " +
           "ORDER BY sfa.assignedAt DESC")
    Page<StudentFeeAssignment> findFiltered(
        @Param("studentId") UUID studentId,
        @Param("structureId") UUID structureId,
        @Param("status") InvoiceStatus status,
        Pageable pageable
    );

    @Query("SELECT sfa FROM StudentFeeAssignment sfa WHERE sfa.status NOT IN ('PAID', 'CANCELLED', 'WAIVED') AND sfa.dueDate < :currentDate")
    List<StudentFeeAssignment> findOverdueAssignments(@Param("currentDate") LocalDate currentDate);
}
