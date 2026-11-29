package com.campus.erp.ai.agent;

import java.util.UUID;

public record AiEventSpringWrapper(
    UUID eventId,
    AiExecutionContext executionContext
) {}
