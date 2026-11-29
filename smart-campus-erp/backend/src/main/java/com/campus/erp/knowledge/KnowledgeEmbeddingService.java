package com.campus.erp.knowledge;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class KnowledgeEmbeddingService {

    private static final Logger log = LoggerFactory.getLogger(KnowledgeEmbeddingService.class);
    private final KnowledgeDocumentRepository documentRepository;
    private final KnowledgeChunkRepository chunkRepository;
    private final EmbeddingService embeddingService;
    private final EmbeddingProperties embeddingProperties;
    private final ObjectMapper objectMapper;

    public KnowledgeEmbeddingService(KnowledgeDocumentRepository documentRepository,
                                     KnowledgeChunkRepository chunkRepository,
                                     EmbeddingService embeddingService,
                                     EmbeddingProperties embeddingProperties,
                                     ObjectMapper objectMapper) {
        this.documentRepository = documentRepository;
        this.chunkRepository = chunkRepository;
        this.embeddingService = embeddingService;
        this.embeddingProperties = embeddingProperties;
        this.objectMapper = objectMapper;
    }

    public static class EmbedResult {
        private final UUID documentId;
        private final String status;
        private final int embeddedChunks;
        private final int totalChunks;
        private final int dimension;
        private final String provider;
        private final String model;
        public EmbedResult(UUID documentId, String status, int embeddedChunks, int totalChunks, int dimension, String provider, String model) {
            this.documentId = documentId; this.status = status; this.embeddedChunks = embeddedChunks; this.totalChunks = totalChunks;
            this.dimension = dimension; this.provider = provider; this.model = model;
        }
        public UUID getDocumentId() { return documentId; }
        public String getStatus() { return status; }
        public int getEmbeddedChunks() { return embeddedChunks; }
        public int getTotalChunks() { return totalChunks; }
        public int getDimension() { return dimension; }
        public String getProvider() { return provider; }
        public String getModel() { return model; }
    }

    @Transactional
    public EmbedResult embedDocument(UUID documentId) {
        var doc = documentRepository.findById(documentId).orElseThrow(() -> new IllegalArgumentException("Document not found"));
        if (doc.getStatus() != DocumentStatus.READY) {
            throw new IllegalArgumentException("Document must be READY (current: " + doc.getStatus() + ")");
        }
        if (!embeddingService.isAvailable()) {
            throw new KnowledgeEmbeddingException("Gemini embedding service is unavailable; verify AI_ENABLED, GEMINI_API_KEY, and model access");
        }

        String currentProvider = embeddingService.getName();
        String currentModel = embeddingProperties.getModel();
        int currentDimension = embeddingProperties.getDimension();
        for (KnowledgeChunk chunk : chunkRepository.findByDocumentIdOrderByChunkIndex(documentId)) {
            boolean stale = chunk.getEmbedding() != null && (
                !currentProvider.equals(chunk.getEmbeddingProvider())
                    || !currentModel.equals(chunk.getEmbeddingModel())
                    || chunk.getEmbeddingDimension() == null
                    || chunk.getEmbeddingDimension() != currentDimension
            );
            if (stale) {
                chunk.setEmbedding(null);
                chunk.setEmbeddingProvider(null);
                chunk.setEmbeddingModel(null);
                chunk.setEmbeddingDimension(null);
                chunkRepository.save(chunk);
            }
        }

        List<KnowledgeChunk> pending = chunkRepository.findByDocumentIdAndEmbeddingIsNull(documentId);
        int total = (int) chunkRepository.countByDocumentId(documentId);
        int alreadyEmbedded = total - pending.size();
        int batchSize = embeddingProperties.getBatchSize();
        int embeddedThisRun = 0;

        for (int i = 0; i < pending.size(); i++) {
            var chunk = pending.get(i);
            var result = embeddingService.embedDocument(chunk.getContent());
            if (!result.success()) {
                log.warn("Embedding failed for chunk {}: {}", chunk.getId(), result.error());
                // Do not mark document as failed — allow retry
                continue;
            }
            if (result.vector().length != embeddingProperties.getDimension()) {
                throw new KnowledgeEmbeddingException("Embedding dimension mismatch: expected " + embeddingProperties.getDimension() + " got " + result.vector().length);
            }
            try {
                String vectorJson = objectMapper.writeValueAsString(result.vector());
                chunk.setEmbedding(vectorJson);
                chunk.setEmbeddingModel(embeddingProperties.getModel());
                chunk.setEmbeddingProvider(embeddingService.getName());
                chunk.setEmbeddingDimension(result.vector().length);
                chunkRepository.save(chunk);
                embeddedThisRun++;
            } catch (Exception e) {
                log.warn("Failed to serialize vector for chunk {}: {}", chunk.getId(), e.getMessage());
            }
            // Rate control: no parallel storm, sequential with small pause if batch
            if ((i + 1) % batchSize == 0) {
                try { Thread.sleep(50); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
            }
        }

        int nowEmbedded = (int) chunkRepository.countByDocumentIdAndEmbeddingIsNotNull(documentId);
        String status = nowEmbedded == total ? "READY" : nowEmbedded > 0 ? "PARTIAL" : "FAILED";
        log.info("Embedding document {}: {}/{} embedded, status={}, provider={}, model={}, dim={}", documentId, nowEmbedded, total, status, embeddingService.getName(), embeddingProperties.getModel(), embeddingProperties.getDimension());
        return new EmbedResult(documentId, status, nowEmbedded, total, embeddingProperties.getDimension(), embeddingService.getName(), embeddingProperties.getModel());
    }
}
