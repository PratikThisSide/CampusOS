package com.campus.erp.ai.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AiChatRequest(
    @NotBlank(message = "message is required")
    @Size(max = 4000, message = "message must not exceed 4000 characters")
    String message,

    @Size(max = 100, message = "conversationId must not exceed 100 characters")
    String conversationId,

    @Size(max = 200, message = "pageContext must not exceed 200 characters")
    String pageContext
) {}
