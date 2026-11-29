package com.campus.erp.ai.llm;

import java.util.List;

/**
 * Provider boundary used by ERP AI workflows.
 *
 * Spring Boot -> AiService -> LlmProvider -> Gemini Developer API
 */
public interface LlmProvider {

    /** Provider identifier. */
    String getName();

    /** Whether the provider is currently reachable/configured. Must not throw. */
    boolean isAvailable();

    /** Simple chat without tools — used for explanations, summaries, etc. */
    LlmResponse chat(ChatRequest request);

    /** Returns a short human-readable status for /health or logs. */
    default String getStatusMessage() {
        return isAvailable() ? getName() + " available" : getName() + " unavailable";
    }

    // ---- DTOs ----

    record ChatRequest(
        String systemPrompt,
        String userMessage,
        List<ChatMessage> history,
        Double temperature
    ) {
        public ChatRequest(String systemPrompt, String userMessage) {
            this(systemPrompt, userMessage, List.of(), 0.7);
        }
    }

    record ChatMessage(String role, String content) {
        public static ChatMessage user(String content) { return new ChatMessage("user", content); }
        public static ChatMessage assistant(String content) { return new ChatMessage("assistant", content); }
        public static ChatMessage system(String content) { return new ChatMessage("system", content); }
    }

    record LlmResponse(
        String content,
        String model,
        long latencyMs,
        boolean success,
        String error
    ) {
        public static LlmResponse ok(String content, String model, long latencyMs) {
            return new LlmResponse(content, model, latencyMs, true, null);
        }
        public static LlmResponse failure(String error, String model, long latencyMs) {
            return new LlmResponse(null, model, latencyMs, false, error);
        }
    }
}
