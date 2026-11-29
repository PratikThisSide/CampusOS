package com.campus.erp.ai.agent;

import java.util.List;

public interface AiAutomationHandler {

    AiEventType getSupportedEventType();

    boolean canHandle(AiEvent event);

    AiDecision evaluate(AiEvent event, AiExecutionContext context);

    List<AiAction> createProposedActions(AiEvent event, AiDecision decision, AiExecutionContext context);
}
