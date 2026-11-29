package com.campus.erp.knowledge;

import java.util.List;

public interface EmbeddingProvider {

    String getName();

    boolean isAvailable();

    EmbeddingResult embed(String text);

    default EmbeddingResult embedDocument(String text) { return embed(text); }

    default EmbeddingResult embedQuery(String text) { return embed(text); }

    EmbeddingResult embedBatch(List<String> texts);

    record EmbeddingResult(boolean success, float[] vector, String error, int dimension) {
        public static EmbeddingResult ok(float[] vector) {
            return new EmbeddingResult(true, vector, null, vector != null ? vector.length : 0);
        }
        public static EmbeddingResult failure(String error) {
            return new EmbeddingResult(false, null, error, 0);
        }
    }
}
