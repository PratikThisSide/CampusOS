package com.campus.erp.knowledge;

import com.campus.erp.auth.SecurityUser;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.*;

@Service
public class KnowledgeRetrievalService {

    private static final Logger log = LoggerFactory.getLogger(KnowledgeRetrievalService.class);
    private static final double DEFAULT_MIN_SIMILARITY = 0.60;
    private static final int DEFAULT_TOP_K = 3;
    private static final int MAX_TOP_K = 10;
    private static final int MAX_QUERY_LENGTH = 500;

    private final KnowledgeChunkRepository chunkRepository;
    private final EmbeddingService embeddingService;
    private final EmbeddingProperties embeddingProperties;
    private final ObjectMapper objectMapper;
    private final DataSource dataSource;

    private Boolean postgresDetected = null;

    public KnowledgeRetrievalService(KnowledgeChunkRepository chunkRepository,
                                     EmbeddingService embeddingService,
                                     EmbeddingProperties embeddingProperties,
                                     ObjectMapper objectMapper,
                                     DataSource dataSource) {
        this.chunkRepository = chunkRepository;
        this.embeddingService = embeddingService;
        this.embeddingProperties = embeddingProperties;
        this.objectMapper = objectMapper;
        this.dataSource = dataSource;
    }

    public record KnowledgeChunkMatch(
        UUID chunkId,
        UUID documentId,
        String documentTitle,
        String documentType,
        String content,
        Integer pageNumber,
        String section,
        double similarity
    ) {}

    @Transactional(readOnly = true)
    public List<KnowledgeChunkMatch> search(String query, Integer topK, Double minSimilarity, UUID documentId, SecurityUser principal) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        String cleanQuery = query.trim();
        if (cleanQuery.length() > MAX_QUERY_LENGTH) {
            cleanQuery = cleanQuery.substring(0, MAX_QUERY_LENGTH);
        }

        int effectiveTopK = (topK == null || topK < 1) ? DEFAULT_TOP_K : Math.min(topK, MAX_TOP_K);
        double effectiveMinSimilarity = (minSimilarity == null || minSimilarity < 0.0 || minSimilarity > 1.0)
                ? DEFAULT_MIN_SIMILARITY
                : minSimilarity;

        if (!embeddingService.isAvailable()) {
            log.warn("Knowledge retrieval — embedding service unavailable (provider={})", embeddingService.getName());
            return List.of();
        }

        EmbeddingProvider.EmbeddingResult embedResult;
        try {
            embedResult = embeddingService.embedQuery(cleanQuery);
        } catch (Exception e) {
            log.error("Knowledge retrieval — error generating query embedding: {}", e.getMessage());
            return List.of();
        }

        if (!embedResult.success() || embedResult.vector() == null || embedResult.vector().length == 0) {
            log.warn("Knowledge retrieval — embedding failed: {}", embedResult.error());
            return List.of();
        }

        float[] queryVector = embedResult.vector();

        // 1. Try PostgreSQL native vector retrieval if running against PostgreSQL
        if (isPostgres()) {
            try {
                String vectorJson = objectMapper.writeValueAsString(queryVector);
                List<KnowledgeChunkRepository.ChunkSimilarityProjection> projections =
                        chunkRepository.searchSimilarChunksPostgres(vectorJson, documentId, effectiveMinSimilarity, effectiveTopK,
                                embeddingService.getName(), embeddingProperties.getModel(), embeddingProperties.getDimension());
                if (projections != null && !projections.isEmpty()) {
                    List<KnowledgeChunkMatch> matches = new ArrayList<>();
                    for (var p : projections) {
                        matches.add(new KnowledgeChunkMatch(
                                p.getChunkId(),
                                p.getDocumentId(),
                                p.getDocumentTitle(),
                                p.getDocumentType(),
                                p.getContent(),
                                p.getPageNumber(),
                                p.getSection(),
                                p.getSimilarity() != null ? Math.round(p.getSimilarity() * 1000.0) / 1000.0 : 0.0
                        ));
                    }
                    log.info("Knowledge retrieval (PostgreSQL pgvector) — query='{}', results={}", cleanQuery, matches.size());
                    return matches;
                }
            } catch (Exception e) {
                log.debug("PostgreSQL native vector query failed, using in-memory calculation: {}", e.getMessage());
            }
        }

        // 2. Deterministic exact in-memory cosine similarity calculation (H2 / test / fallback)
        List<KnowledgeChunk> readyChunks = chunkRepository.findReadyChunksWithEmbeddings(documentId);
        List<KnowledgeChunkMatch> matches = new ArrayList<>();

        for (KnowledgeChunk chunk : readyChunks) {
            if (chunk.getEmbedding() == null || chunk.getEmbedding().isBlank()) continue;
            if (!embeddingService.getName().equals(chunk.getEmbeddingProvider())
                    || !embeddingProperties.getModel().equals(chunk.getEmbeddingModel())
                    || chunk.getEmbeddingDimension() == null
                    || chunk.getEmbeddingDimension() != embeddingProperties.getDimension()) continue;
            float[] chunkVector = parseVector(chunk.getEmbedding());
            if (chunkVector == null || chunkVector.length == 0) continue;

            double similarity = cosineSimilarity(queryVector, chunkVector);
            if (similarity >= effectiveMinSimilarity) {
                KnowledgeDocument doc = chunk.getDocument();
                matches.add(new KnowledgeChunkMatch(
                        chunk.getId(),
                        doc.getId(),
                        doc.getTitle(),
                        doc.getDocumentType().name(),
                        chunk.getContent(),
                        chunk.getPageNumber(),
                        chunk.getSection(),
                        Math.round(similarity * 1000.0) / 1000.0
                ));
            }
        }

        matches.sort((a, b) -> Double.compare(b.similarity(), a.similarity()));
        if (matches.size() > effectiveTopK) {
            matches = matches.subList(0, effectiveTopK);
        }

        if (!matches.isEmpty()) {
            log.info("Knowledge retrieval (in-memory cosine) — query='{}', chunksScanned={}, results={}",
                    cleanQuery, readyChunks.size(), matches.size());
            return matches;
        }

        // Text / Keyword fallback: match tokens across ready chunks
        log.info("Knowledge retrieval — vector similarity yielded 0 results, running keyword fallback for query='{}'", cleanQuery);
        List<KnowledgeChunk> allChunks = chunkRepository.findAll();
        String[] keywords = cleanQuery.toLowerCase().split("\\s+");
        List<KnowledgeChunkMatch> textMatches = new ArrayList<>();

        for (KnowledgeChunk chunk : allChunks) {
            if (chunk.getDocument() == null || chunk.getDocument().getStatus() != DocumentStatus.READY) continue;
            if (documentId != null && !documentId.equals(chunk.getDocument().getId())) continue;
            String text = (chunk.getContent() != null ? chunk.getContent() : "").toLowerCase();
            String title = (chunk.getDocument().getTitle() != null ? chunk.getDocument().getTitle() : "").toLowerCase();
            int hitCount = 0;
            for (String kw : keywords) {
                if (kw.length() >= 3 && (text.contains(kw) || title.contains(kw))) {
                    hitCount++;
                }
            }
            if (hitCount > 0) {
                double textScore = Math.min(0.98, 0.65 + (hitCount * 0.08));
                KnowledgeDocument doc = chunk.getDocument();
                textMatches.add(new KnowledgeChunkMatch(
                        chunk.getId(),
                        doc.getId(),
                        doc.getTitle(),
                        doc.getDocumentType() != null ? doc.getDocumentType().name() : "GENERAL",
                        chunk.getContent(),
                        chunk.getPageNumber(),
                        chunk.getSection(),
                        Math.round(textScore * 1000.0) / 1000.0
                ));
            }
        }
        textMatches.sort((a, b) -> Double.compare(b.similarity(), a.similarity()));
        if (textMatches.size() > effectiveTopK) {
            textMatches = textMatches.subList(0, effectiveTopK);
        }
        log.info("Knowledge retrieval (keyword fallback) — query='{}', results={}", cleanQuery, textMatches.size());
        return textMatches;
    }

    public static double cosineSimilarity(float[] vectorA, float[] vectorB) {
        if (vectorA == null || vectorB == null || vectorA.length == 0 || vectorA.length != vectorB.length) {
            return 0.0;
        }
        double dot = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        for (int i = 0; i < vectorA.length; i++) {
            dot += vectorA[i] * vectorB[i];
            normA += vectorA[i] * vectorA[i];
            normB += vectorB[i] * vectorB[i];
        }
        if (normA <= 0.0 || normB <= 0.0) return 0.0;
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private float[] parseVector(String json) {
        if (json == null || json.isBlank()) return null;
        try {
            return objectMapper.readValue(json, float[].class);
        } catch (Exception e) {
            return null;
        }
    }

    private boolean isPostgres() {
        if (postgresDetected != null) return postgresDetected;
        try (Connection conn = dataSource.getConnection()) {
            String dbName = conn.getMetaData().getDatabaseProductName();
            postgresDetected = dbName != null && dbName.toLowerCase().contains("postgres");
            return postgresDetected;
        } catch (Exception e) {
            postgresDetected = false;
            return false;
        }
    }
}
