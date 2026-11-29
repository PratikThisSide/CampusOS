package com.campus.erp.finance;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    Optional<Payment> findByTransactionReference(String transactionReference);

    List<Payment> findByInvoiceId(UUID invoiceId);

    List<Payment> findByStudentIdOrderByPaidAtDesc(UUID studentId);

    @Query("SELECT p FROM Payment p WHERE " +
           "(:studentId IS NULL OR p.student.id = :studentId) AND " +
           "(:method IS NULL OR p.paymentMethod = :method) AND " +
           "(:status IS NULL OR p.paymentStatus = :status) " +
           "ORDER BY p.paidAt DESC")
    Page<Payment> findFiltered(
        @Param("studentId") UUID studentId,
        @Param("method") PaymentMethod method,
        @Param("status") PaymentStatus status,
        Pageable pageable
    );

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.student.id = :studentId AND p.paymentStatus = 'SUCCESS'")
    BigDecimal sumPaidByStudentId(@Param("studentId") UUID studentId);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.paymentStatus = 'SUCCESS'")
    BigDecimal sumTotalSuccessfulPayments();
}
