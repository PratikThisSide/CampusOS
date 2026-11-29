package com.campus.erp.document;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DocumentAuditLogRepository extends JpaRepository<DocumentAuditLog, UUID> {
    List<DocumentAuditLog> findByStudentIdOrderByCreatedAtDesc(UUID studentId);
    List<DocumentAuditLog> findByDocumentIdOrderByCreatedAtDesc(UUID documentId);
}
