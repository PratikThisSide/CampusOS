package com.campus.erp.ai.llm;

import com.campus.erp.ai.AiProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Service
public class GeminiLlmProvider implements LlmProvider {
    private static final Logger log = LoggerFactory.getLogger(GeminiLlmProvider.class);
    private final AiProperties properties;
    private final GeminiApiClient apiClient;
    private final ObjectMapper objectMapper;
    private volatile long healthCheckedAt;
    private volatile boolean lastHealthResult;

    public GeminiLlmProvider(AiProperties properties, GeminiApiClient apiClient, ObjectMapper objectMapper) {
        this.properties = properties;
        this.apiClient = apiClient;
        this.objectMapper = objectMapper;
    }

    @Override public String getName() { return "gemini"; }

    @Override
    public boolean isAvailable() {
        if (!apiClient.isConfigured()) return false;
        long now = System.currentTimeMillis();
        if (now - healthCheckedAt < properties.getHealthCacheMs()) return lastHealthResult;
        synchronized (this) {
            now = System.currentTimeMillis();
            if (now - healthCheckedAt >= properties.getHealthCacheMs()) {
                lastHealthResult = apiClient.modelAvailable(properties.getModel());
                healthCheckedAt = now;
            }
        }
        return lastHealthResult;
    }

    @Override
    public String getStatusMessage() {
        if (!properties.isEnabled()) return "Gemini AI is disabled";
        if (properties.getApiKey() == null || properties.getApiKey().isBlank()) return "Gemini API key is not configured";
        return isAvailable() ? "Gemini API available" : "Gemini API unavailable or model access denied";
    }

    @Override
    public LlmResponse chat(ChatRequest request) {
        long start = System.currentTimeMillis();
        String model = properties.getModel();
        if (!properties.isEnabled()) return LlmResponse.failure("ai_disabled", model, 0);
        if (!apiClient.isConfigured()) return LlmResponse.failure("gemini_not_configured", model, 0);

        try {
            String encodedModel = URLEncoder.encode(model, StandardCharsets.UTF_8);
            var payload = objectMapper.createObjectNode();
            if (request.systemPrompt() != null && !request.systemPrompt().isBlank()) {
                payload.putObject("systemInstruction").putArray("parts").addObject().put("text", request.systemPrompt());
            }

            var contents = payload.putArray("contents");
            if (request.history() != null) {
                for (ChatMessage message : request.history()) {
                    if (message == null || message.content() == null || message.content().isBlank()) continue;
                    String role = "assistant".equalsIgnoreCase(message.role()) ? "model" : message.role();
                    if (!"user".equalsIgnoreCase(role) && !"model".equalsIgnoreCase(role)) continue;
                    contents.addObject().put("role", role).putArray("parts").addObject().put("text", message.content());
                }
            }
            contents.addObject().put("role", "user").putArray("parts").addObject().put("text", request.userMessage());

            var response = apiClient.post("/models/" + encodedModel + ":generateContent",
                objectMapper.writeValueAsString(payload), Duration.ofMillis(properties.getTimeoutMs()));
            long latency = System.currentTimeMillis() - start;
            if (response.statusCode() != 200) {
                String error = apiClient.safeError(response.statusCode(), response.body());
                log.warn("Gemini generation failed: providerError={}, status={}", error, response.statusCode());
                return LlmResponse.failure(error, model, latency);
            }

            JsonNode root = objectMapper.readTree(response.body());
            String text = extractText(root.path("candidates").path(0).path("content").path("parts"));
            if (text.isBlank()) return LlmResponse.failure("gemini_empty_response", model, latency);
            return LlmResponse.ok(text, model, latency);
        } catch (HttpTimeoutException e) {
            return LlmResponse.failure("gemini_request_timeout", model, System.currentTimeMillis() - start);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return LlmResponse.failure("gemini_request_interrupted", model, System.currentTimeMillis() - start);
        } catch (Exception e) {
            log.warn("Gemini request failed with {}", e.getClass().getSimpleName());
            return LlmResponse.failure("gemini_request_failed", model, System.currentTimeMillis() - start);
        }
    }

    private String extractText(JsonNode parts) {
        List<String> textParts = new ArrayList<>();
        if (parts != null && parts.isArray()) {
            for (JsonNode part : parts) {
                JsonNode text = part.get("text");
                if (text != null && text.isTextual() && !text.asText().isBlank()) textParts.add(text.asText());
            }
        }
        return String.join("", textParts).trim();
    }
}
