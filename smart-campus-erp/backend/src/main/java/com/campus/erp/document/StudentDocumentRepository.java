package com.campus.erp.document;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public interface StudentDocumentRepository extends JpaRepository<StudentDocument, UUID> {

    List<StudentDocument> findByStudentId(UUID studentId);

    List<StudentDocument> findByStudentIdAndStatus(UUID studentId, DocumentStatus status);

    Optional<StudentDocument> findByStudentIdAndDocumentType(UUID studentId, DocumentType documentType);

    Optional<StudentDocument> findByVerificationCode(String verificationCode);

    Optional<StudentDocument> findByDocumentNumber(String documentNumber);

    Page<StudentDocument> findByStatus(DocumentStatus status, Pageable pageable);

    @Query("SELECT d FROM StudentDocument d WHERE d.status = :status AND d.student.id IN :studentIds")
    Page<StudentDocument> findByStatusAndStudentIdIn(@Param("status") DocumentStatus status,
                                                     @Param("studentIds") Set<UUID> studentIds,
                                                     Pageable pageable);

    @Query("SELECT d FROM StudentDocument d WHERE " +
            "(:status IS NULL OR d.status = :status) AND " +
            "(:docType IS NULL OR d.documentType = :docType) AND " +
            "(:query IS NULL OR CAST(:query AS string) = '' OR " +
            "LOWER(d.student.firstName) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR " +
            "LOWER(d.student.lastName) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR " +
            "LOWER(d.student.enrollmentNo) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR " +
            "LOWER(d.documentNumber) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR " +
            "LOWER(d.title) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')))")
    Page<StudentDocument> searchDocuments(@Param("status") DocumentStatus status,
                                          @Param("docType") DocumentType docType,
                                          @Param("query") String query,
                                          Pageable pageable);

    @Query("SELECT d FROM StudentDocument d WHERE d.student.id IN :studentIds AND " +
            "(:status IS NULL OR d.status = :status) AND " +
            "(:docType IS NULL OR d.documentType = :docType) AND " +
            "(:query IS NULL OR CAST(:query AS string) = '' OR " +
            "LOWER(d.student.firstName) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR " +
            "LOWER(d.student.lastName) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR " +
            "LOWER(d.student.enrollmentNo) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR " +
            "LOWER(d.documentNumber) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR " +
            "LOWER(d.title) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%'))) ")
    Page<StudentDocument> searchDocumentsWithinStudentScope(@Param("status") DocumentStatus status,
                                                            @Param("docType") DocumentType docType,
                                                            @Param("query") String query,
                                                            @Param("studentIds") Set<UUID> studentIds,
                                                            Pageable pageable);

    long countByStatus(DocumentStatus status);

    long countByStudentId(UUID studentId);

    long countByStudentIdAndStatus(UUID studentId, DocumentStatus status);
}
