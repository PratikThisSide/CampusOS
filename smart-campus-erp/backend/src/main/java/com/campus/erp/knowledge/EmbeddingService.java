package com.campus.erp.knowledge;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Primary
public class EmbeddingService implements EmbeddingProvider {
    private final EmbeddingProperties properties;
    private final GeminiEmbeddingProvider geminiProvider;

    public EmbeddingService(EmbeddingProperties properties, GeminiEmbeddingProvider geminiProvider) {
        this.properties = properties;
        this.geminiProvider = geminiProvider;
    }

    private EmbeddingProvider active() {
        if (!"gemini".equalsIgnoreCase(properties.getProvider())) {
            throw new IllegalStateException("Unsupported embedding provider: " + properties.getProvider());
        }
        return geminiProvider;
    }

    @Override public String getName() { return active().getName(); }
    @Override public boolean isAvailable() { return active().isAvailable(); }
    @Override public EmbeddingResult embed(String text) { return active().embed(text); }
    @Override public EmbeddingResult embedDocument(String text) { return active().embedDocument(text); }
    @Override public EmbeddingResult embedQuery(String text) { return active().embedQuery(text); }
    @Override public EmbeddingResult embedBatch(List<String> texts) { return active().embedBatch(texts); }

    public String getActiveProviderName() { return active().getName(); }
    public EmbeddingProperties getProperties() { return properties; }
}
