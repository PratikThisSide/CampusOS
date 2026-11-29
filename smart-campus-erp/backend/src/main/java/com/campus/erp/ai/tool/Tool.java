package com.campus.erp.ai.tool;

import com.campus.erp.auth.SecurityUser;
import com.fasterxml.jackson.databind.JsonNode;

/**
 * Tool abstraction — LLM can SELECT a tool, never access DB directly.
 */
public interface Tool {

    String getName();

    String getDescription();

    /**
     * JSON schema description for the LLM (human-readable, not strict JSON schema).
     * Example: "{}" or "{\"topic\":\"attendance\"}"
     */
    String getInputSchema();

    /**
     * Authorization check using the authenticated principal.
     * Must not trust any identity from rawInput.
     */
    boolean isAuthorized(ToolContext context, JsonNode input);

    /**
     * Execute the tool. Only called after isAuthorized and input validation.
     * Returns structured ToolResult (never throws raw exception to LLM).
     */
    ToolResult execute(ToolContext context, JsonNode input);

    /**
     * Validates raw input (null allowed for no-arg tools).
     * Returns null if valid, or error message if invalid.
     */
    default String validateInput(JsonNode input) { return null; }
}
