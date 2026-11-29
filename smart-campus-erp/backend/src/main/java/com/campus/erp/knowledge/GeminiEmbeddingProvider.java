package com.campus.erp.knowledge;

import com.campus.erp.ai.AiProperties;
import com.campus.erp.ai.llm.GeminiApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

@Service
public class GeminiEmbeddingProvider implements EmbeddingProvider {
    private static final Logger log = LoggerFactory.getLogger(GeminiEmbeddingProvider.class);
    private final EmbeddingProperties properties;
    private final AiProperties aiProperties;
    private final GeminiApiClient apiClient;
    private final ObjectMapper objectMapper;
    private volatile long healthCheckedAt;
    private volatile boolean lastHealthResult;

    public GeminiEmbeddingProvider(EmbeddingProperties properties, AiProperties aiProperties,
                                   GeminiApiClient apiClient, ObjectMapper objectMapper) {
        this.properties = properties;
        this.aiProperties = aiProperties;
        this.apiClient = apiClient;
        this.objectMapper = objectMapper;
    }

    @Override public String getName() { return "gemini"; }

    @Override
    public boolean isAvailable() {
        if (!aiProperties.isEnabled() || aiProperties.getApiKey() == null || aiProperties.getApiKey().isBlank()) return false;
        long now = System.currentTimeMillis();
        if (now - healthCheckedAt < aiProperties.getHealthCacheMs()) return lastHealthResult;
        synchronized (this) {
            now = System.currentTimeMillis();
            if (now - healthCheckedAt >= aiProperties.getHealthCacheMs()) {
                lastHealthResult = apiClient.modelAvailable(properties.getModel());
                healthCheckedAt = now;
            }
        }
        return lastHealthResult;
    }

    @Override public EmbeddingResult embed(String text) { return embedWithTask(text, "SEMANTIC_SIMILARITY"); }
    @Override public EmbeddingResult embedDocument(String text) { return embedWithTask(text, "RETRIEVAL_DOCUMENT"); }
    @Override public EmbeddingResult embedQuery(String text) { return embedWithTask(text, "RETRIEVAL_QUERY"); }

    private EmbeddingResult embedWithTask(String text, String taskType) {
        if (text == null || text.isBlank()) return EmbeddingResult.failure("empty_text");
        if (aiProperties.getApiKey() == null || aiProperties.getApiKey().isBlank()) return EmbeddingResult.failure("gemini_not_configured");
        long timeout = Math.max(properties.getTimeoutMs(), 1000);
        try {
            var payload = objectMapper.createObjectNode();
            payload.putObject("content").putArray("parts").addObject().put("text", text);
            payload.put("taskType", taskType);
            payload.put("outputDimensionality", properties.getDimension());
            String model = URLEncoder.encode(properties.getModel(), StandardCharsets.UTF_8);
            var response = apiClient.post("/models/" + model + ":embedContent",
                objectMapper.writeValueAsString(payload), Duration.ofMillis(timeout));
            if (response.statusCode() != 200) {
                String error = apiClient.safeError(response.statusCode(), response.body());
                log.warn("Gemini embedding failed: providerError={}, status={}", error, response.statusCode());
                return EmbeddingResult.failure(error);
            }

            JsonNode values = objectMapper.readTree(response.body()).path("embedding").path("values");
            if (!values.isArray() || values.isEmpty()) return EmbeddingResult.failure("gemini_empty_embedding");
            float[] vector = new float[values.size()];
            for (int index = 0; index < values.size(); index++) {
                if (!values.get(index).isNumber()) return EmbeddingResult.failure("gemini_invalid_embedding");
                vector[index] = (float) values.get(index).asDouble();
            }
            if (vector.length != properties.getDimension()) {
                return EmbeddingResult.failure("embedding_dimension_mismatch_expected_" + properties.getDimension() + "_got_" + vector.length);
            }
            return EmbeddingResult.ok(vector);
        } catch (HttpTimeoutException e) {
            return EmbeddingResult.failure("gemini_embedding_timeout");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return EmbeddingResult.failure("gemini_embedding_interrupted");
        } catch (Exception e) {
            log.warn("Gemini embedding failed with {}", e.getClass().getSimpleName());
            return EmbeddingResult.failure("gemini_embedding_failed");
        }
    }

    @Override
    public EmbeddingResult embedBatch(List<String> texts) {
        if (texts == null || texts.isEmpty()) return EmbeddingResult.failure("empty_batch");
        java.util.ArrayList<float[]> vectors = new java.util.ArrayList<>(texts.size());
        for (String text : texts) {
            EmbeddingResult result = embed(text);
            if (!result.success()) return result;
            vectors.add(result.vector());
        }
        // The legacy interface can return only one vector. Reject ambiguous batches
        // instead of silently returning a vector for the first input only.
        if (vectors.size() != 1) return EmbeddingResult.failure("batch_result_not_supported_by_interface");
        return EmbeddingResult.ok(vectors.getFirst());
    }
}
