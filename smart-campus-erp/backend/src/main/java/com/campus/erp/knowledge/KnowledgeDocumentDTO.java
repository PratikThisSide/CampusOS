package com.campus.erp.knowledge;

import java.time.Instant;
import java.util.UUID;

public record KnowledgeDocumentDTO(
    UUID id,
    String title,
    String documentType,
    String source,
    String version,
    String fileName,
    String mimeType,
    Long fileSize,
    String checksum,
    String status,
    UUID uploadedBy,
    String errorMessage,
    Instant createdAt,
    Instant updatedAt,
    long chunkCount,
    long embeddedChunkCount,
    String embeddingStatus
) {
    public static KnowledgeDocumentDTO from(KnowledgeDocument d, long chunkCount, long embeddedCount) {
        String embStatus;
        if (chunkCount == 0) embStatus = "NOT_EMBEDDED";
        else if (embeddedCount == 0) embStatus = "NOT_EMBEDDED";
        else if (embeddedCount == chunkCount) embStatus = "READY";
        else embStatus = "PARTIAL";
        return new KnowledgeDocumentDTO(
            d.getId(), d.getTitle(), d.getDocumentType().name(), d.getSource(), d.getVersion(),
            d.getFileName(), d.getMimeType(), d.getFileSize(), d.getChecksum(),
            d.getStatus().name(), d.getUploadedBy(), d.getErrorMessage(),
            d.getCreatedAt(), d.getUpdatedAt(), chunkCount, embeddedCount, embStatus);
    }
    public static KnowledgeDocumentDTO from(KnowledgeDocument d, long chunkCount) {
        return from(d, chunkCount, 0);
    }
}
