package com.campus.erp.knowledge;

import java.util.UUID;

public record KnowledgeSearchRequest(
    String query,
    Integer topK,
    Double minSimilarity,
    UUID documentId
) {}
