package com.campus.erp.ai.dto;

import java.util.List;

/**
 * Structured AI response — never raw LLM output.
 * For 4.2: sources/actions are empty, metadata contains provider info.
 */
public record AiChatResponse(
    String answer,
    List<Source> sources,
    List<Action> actions,
    Metadata metadata
) {
    public record Source(
        String title,
        String section,
        String page,
        String chunkId
    ) {}

    public record Action(
        String type,
        String description,
        String status
    ) {}

    public record Metadata(
        String provider,
        String model,
        long latencyMs,
        boolean success,
        String error
    ) {}

    public static AiChatResponse ok(String answer, String provider, String model, long latencyMs) {
        return new AiChatResponse(answer, List.of(), List.of(), new Metadata(provider, model, latencyMs, true, null));
    }

    public static AiChatResponse failure(String answer, String provider, String model, long latencyMs, String error) {
        return new AiChatResponse(answer, List.of(), List.of(), new Metadata(provider, model, latencyMs, false, error));
    }
}
