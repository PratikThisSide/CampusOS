package com.campus.erp.ai;

import com.campus.erp.ai.llm.GeminiLlmProvider;
import com.campus.erp.ai.llm.LlmProvider;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service
@Primary
public class AiService implements LlmProvider {
    private final AiProperties properties;
    private final GeminiLlmProvider geminiProvider;

    public AiService(AiProperties properties, GeminiLlmProvider geminiProvider) {
        this.properties = properties;
        this.geminiProvider = geminiProvider;
    }

    @Override public String getName() { return geminiProvider.getName(); }
    @Override public boolean isAvailable() { return properties.isEnabled() && geminiProvider.isAvailable(); }
    @Override public LlmResponse chat(ChatRequest request) {
        if (!properties.isEnabled()) return LlmResponse.failure("ai_disabled", properties.getModel(), 0);
        return geminiProvider.chat(request);
    }
    @Override public String getStatusMessage() { return geminiProvider.getStatusMessage(); }
    public String getActiveProviderName() { return "gemini"; }
    public AiProperties getProperties() { return properties; }
}
