package com.campus.erp.knowledge;

/** Raised when the configured embedding provider cannot produce a valid vector. */
public class KnowledgeEmbeddingException extends RuntimeException {
    public KnowledgeEmbeddingException(String message) {
        super(message);
    }
}
