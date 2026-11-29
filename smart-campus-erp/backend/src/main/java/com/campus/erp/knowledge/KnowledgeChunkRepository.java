package com.campus.erp.knowledge;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface KnowledgeChunkRepository extends JpaRepository<KnowledgeChunk, UUID> {

    List<KnowledgeChunk> findByDocumentIdOrderByChunkIndex(UUID documentId);

    long countByDocumentId(UUID documentId);

    long countByDocumentIdAndEmbeddingIsNotNull(UUID documentId);

    List<KnowledgeChunk> findByDocumentIdAndEmbeddingIsNull(UUID documentId);

    void deleteByDocumentId(UUID documentId);

    interface ChunkSimilarityProjection {
        UUID getChunkId();
        UUID getDocumentId();
        String getDocumentTitle();
        String getDocumentType();
        String getContent();
        Integer getPageNumber();
        String getSection();
        Double getSimilarity();
    }

    @Query(value = """
        SELECT kc.id AS chunkId,
               kd.id AS documentId,
               kd.title AS documentTitle,
               kd.document_type AS documentType,
               kc.content AS content,
               kc.page_number AS pageNumber,
               kc.section AS section,
               (1.0 - (CAST(kc.embedding AS vector) <=> CAST(:queryEmbedding AS vector))) AS similarity
        FROM knowledge_chunks kc
        JOIN knowledge_documents kd ON kc.document_id = kd.id
        WHERE kd.status = 'READY'
          AND kc.embedding IS NOT NULL
          AND kc.embedding_provider = :provider
          AND kc.embedding_model = :model
          AND kc.embedding_dimension = :dimension
          AND (:documentId IS NULL OR kd.id = :documentId)
          AND (1.0 - (CAST(kc.embedding AS vector) <=> CAST(:queryEmbedding AS vector))) >= :minSimilarity
        ORDER BY (CAST(kc.embedding AS vector) <=> CAST(:queryEmbedding AS vector)) ASC
        LIMIT :topK
    """, nativeQuery = true)
    List<ChunkSimilarityProjection> searchSimilarChunksPostgres(
        @Param("queryEmbedding") String queryEmbedding,
        @Param("documentId") UUID documentId,
        @Param("minSimilarity") double minSimilarity,
        @Param("topK") int topK,
        @Param("provider") String provider,
        @Param("model") String model,
        @Param("dimension") int dimension
    );

    @Query("""
        SELECT kc FROM KnowledgeChunk kc
        JOIN FETCH kc.document kd
        WHERE kd.status = com.campus.erp.knowledge.DocumentStatus.READY
          AND kc.embedding IS NOT NULL
          AND (:documentId IS NULL OR kd.id = :documentId)
        ORDER BY kd.createdAt DESC, kc.chunkIndex ASC
    """)
    List<KnowledgeChunk> findReadyChunksWithEmbeddings(@Param("documentId") UUID documentId);
}
