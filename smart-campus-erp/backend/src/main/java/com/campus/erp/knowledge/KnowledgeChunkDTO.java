package com.campus.erp.knowledge;

import java.time.Instant;
import java.util.UUID;

public record KnowledgeChunkDTO(
    UUID id,
    UUID documentId,
    int chunkIndex,
    String content,
    Integer pageNumber,
    String section,
    int tokenCount,
    Instant createdAt
) {
    public static KnowledgeChunkDTO from(KnowledgeChunk c) {
        return new KnowledgeChunkDTO(c.getId(), c.getDocument().getId(), c.getChunkIndex(), c.getContent(), c.getPageNumber(), c.getSection(), c.getTokenCount(), c.getCreatedAt());
    }
}
