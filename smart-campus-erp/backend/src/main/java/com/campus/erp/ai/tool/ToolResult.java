package com.campus.erp.ai.tool;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Structured tool result — LLM receives only safe data.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ToolResult(
    Status status,
    Object data,
    String message
) {
    public enum Status {
        SUCCESS,
        NOT_FOUND,
        UNAUTHORIZED,
        INVALID_INPUT,
        ERROR
    }

    public static ToolResult success(Object data) {
        return new ToolResult(Status.SUCCESS, data, null);
    }

    public static ToolResult unauthorized(String msg) {
        return new ToolResult(Status.UNAUTHORIZED, null, msg);
    }

    public static ToolResult notFound(String msg) {
        return new ToolResult(Status.NOT_FOUND, null, msg);
    }

    public static ToolResult invalidInput(String msg) {
        return new ToolResult(Status.INVALID_INPUT, null, msg);
    }

    public static ToolResult error(String msg) {
        return new ToolResult(Status.ERROR, null, msg);
    }

    public boolean isSuccess() { return status == Status.SUCCESS; }
}
