package com.campus.erp.finance;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {

    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

    List<Invoice> findByStudentId(UUID studentId);

    List<Invoice> findByStudentIdOrderByDueDateAsc(UUID studentId);

    Optional<Invoice> findByAssignmentId(UUID assignmentId);

    @Query("SELECT i FROM Invoice i WHERE " +
           "(:studentId IS NULL OR i.student.id = :studentId) AND " +
           "(:status IS NULL OR i.status = :status) AND " +
           "(:deptId IS NULL OR i.student.department.id = :deptId) " +
           "ORDER BY i.issuedAt DESC")
    Page<Invoice> findFiltered(
        @Param("studentId") UUID studentId,
        @Param("status") InvoiceStatus status,
        @Param("deptId") UUID deptId,
        Pageable pageable
    );

    @Query("SELECT i FROM Invoice i WHERE i.student.id = :studentId AND i.status NOT IN ('PAID', 'CANCELLED', 'WAIVED') ORDER BY i.dueDate ASC")
    List<Invoice> findOutstandingByStudentId(@Param("studentId") UUID studentId);

    @Query("SELECT i FROM Invoice i WHERE i.status NOT IN ('PAID', 'CANCELLED', 'WAIVED') AND i.dueDate < :currentDate")
    List<Invoice> findOverdueInvoices(@Param("currentDate") LocalDate currentDate);

    @Query("SELECT COUNT(i) FROM Invoice i WHERE i.status = :status")
    long countByStatus(@Param("status") InvoiceStatus status);

    @Query("SELECT COALESCE(SUM(i.amount), 0) FROM Invoice i WHERE i.status != 'CANCELLED'")
    BigDecimal sumTotalBilled();

    @Query("SELECT COALESCE(SUM(i.paidAmount), 0) FROM Invoice i WHERE i.status != 'CANCELLED'")
    BigDecimal sumTotalCollected();

    @Query("SELECT COALESCE(SUM(i.amount - i.paidAmount), 0) FROM Invoice i WHERE i.status NOT IN ('PAID', 'CANCELLED', 'WAIVED')")
    BigDecimal sumTotalOutstanding();

    @Query("SELECT COALESCE(SUM(i.amount - i.paidAmount), 0) FROM Invoice i WHERE i.status = 'OVERDUE' OR (i.status NOT IN ('PAID', 'CANCELLED', 'WAIVED') AND i.dueDate < CURRENT_DATE)")
    BigDecimal sumTotalOverdue();
}
