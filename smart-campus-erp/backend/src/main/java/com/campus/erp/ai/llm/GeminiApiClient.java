package com.campus.erp.ai.llm;

import com.campus.erp.ai.AiProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Component
public class GeminiApiClient {
    private final AiProperties properties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public GeminiApiClient(AiProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofMillis(Math.min(properties.getTimeoutMs(), 5000)))
            .build();
    }

    public boolean isConfigured() {
        return properties.isEnabled()
            && "gemini".equalsIgnoreCase(properties.getProvider())
            && properties.getApiKey() != null && !properties.getApiKey().isBlank()
            && properties.getModel() != null && !properties.getModel().isBlank();
    }

    public HttpResponse<String> post(String path, String json, Duration timeout) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(trimSlash(properties.getBaseUrl()) + path))
            .timeout(timeout)
            .header("Content-Type", "application/json")
            .header("x-goog-api-key", properties.getApiKey())
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    public boolean modelAvailable(String model) {
        if (!isConfigured()) return false;
        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(trimSlash(properties.getBaseUrl()) + "/models/" + model))
                .timeout(Duration.ofMillis(Math.min(properties.getTimeoutMs(), 2500)))
                .header("x-goog-api-key", properties.getApiKey())
                .GET()
                .build();
            return httpClient.send(request, HttpResponse.BodyHandlers.discarding()).statusCode() == 200;
        } catch (Exception ignored) {
            return false;
        }
    }

    public String safeError(int statusCode, String responseBody) {
        String status = "";
        String message = "";
        try {
            JsonNode error = objectMapper.readTree(responseBody).path("error");
            status = error.path("status").asText("");
            message = error.path("message").asText("");
        } catch (Exception ignored) {
            // Do not expose upstream bodies, which can contain request details.
        }
        String normalized = (status + " " + message).toLowerCase();
        if (statusCode == 429 || "resource_exhausted".equalsIgnoreCase(status)) {
            return normalized.contains("quota") || normalized.contains("billing")
                ? "quota_exceeded" : "rate_limit_exceeded";
        }
        if (statusCode == 401 || statusCode == 403) return "gemini_authentication_failed";
        if (statusCode == 408) return "gemini_request_timeout";
        if (statusCode >= 500) return "gemini_service_unavailable";
        if (statusCode == 400) return "gemini_invalid_request";
        return "gemini_request_failed";
    }

    private static String trimSlash(String value) {
        return value == null ? "" : value.replaceAll("/+$", "");
    }
}
