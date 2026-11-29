package com.campus.erp.knowledge;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface KnowledgeDocumentRepository extends JpaRepository<KnowledgeDocument, UUID> {
    Optional<KnowledgeDocument> findByChecksum(String checksum);
    boolean existsByChecksum(String checksum);
    Page<KnowledgeDocument> findAllByOrderByCreatedAtDesc(Pageable pageable);
    Page<KnowledgeDocument> findByStatusOrderByCreatedAtDesc(DocumentStatus status, Pageable pageable);
}
