-- Clean production install derived from db/migration/V17__ai_event_and_automation_foundation.sql; data mutations omitted.
-- V17: AI Event & Automation Foundation
CREATE TABLE IF NOT EXISTS ai_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_type VARCHAR(60) NOT NULL,
    source_module VARCHAR(60) NOT NULL,
    severity VARCHAR(20) NOT NULL DEFAULT 'INFO',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    actor_id UUID REFERENCES users(id),
    actor_username VARCHAR(100),
    actor_role VARCHAR(30),
    target_entity_type VARCHAR(60),
    target_entity_id UUID,
    idempotency_key VARCHAR(255) NOT NULL,
    metadata TEXT,
    error_message TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    processed_at TIMESTAMPTZ,
    CONSTRAINT uq_ai_event_idempotency UNIQUE (idempotency_key)
);

CREATE INDEX IF NOT EXISTS idx_ai_events_type_status ON ai_events(event_type, status);
CREATE INDEX IF NOT EXISTS idx_ai_events_target ON ai_events(target_entity_type, target_entity_id);
CREATE INDEX IF NOT EXISTS idx_ai_events_actor ON ai_events(actor_id);
CREATE INDEX IF NOT EXISTS idx_ai_events_created ON ai_events(created_at DESC);

CREATE TABLE IF NOT EXISTS ai_decisions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id UUID NOT NULL REFERENCES ai_events(id) ON DELETE CASCADE,
    decision_type VARCHAR(60) NOT NULL,
    summary VARCHAR(500) NOT NULL,
    reasoning TEXT,
    confidence DOUBLE PRECISION,
    autonomy_level VARCHAR(30) NOT NULL,
    handler_name VARCHAR(100) NOT NULL,
    ai_provider_used VARCHAR(50),
    ai_model_used VARCHAR(50),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_ai_decisions_event ON ai_decisions(event_id);
CREATE INDEX IF NOT EXISTS idx_ai_decisions_type ON ai_decisions(decision_type);
CREATE INDEX IF NOT EXISTS idx_ai_decisions_created ON ai_decisions(created_at DESC);

CREATE TABLE IF NOT EXISTS ai_actions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id UUID NOT NULL REFERENCES ai_events(id) ON DELETE CASCADE,
    decision_id UUID REFERENCES ai_decisions(id) ON DELETE CASCADE,
    action_type VARCHAR(60) NOT NULL,
    action_status VARCHAR(30) NOT NULL DEFAULT 'PROPOSED',
    target_entity_type VARCHAR(60),
    target_entity_id UUID,
    action_payload TEXT,
    execution_result TEXT,
    error_message TEXT,
    actor_id UUID REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    executed_at TIMESTAMPTZ
);

CREATE INDEX IF NOT EXISTS idx_ai_actions_event ON ai_actions(event_id);
CREATE INDEX IF NOT EXISTS idx_ai_actions_decision ON ai_actions(decision_id);
CREATE INDEX IF NOT EXISTS idx_ai_actions_status ON ai_actions(action_status);
CREATE INDEX IF NOT EXISTS idx_ai_actions_target ON ai_actions(target_entity_type, target_entity_id);
CREATE INDEX IF NOT EXISTS idx_ai_actions_created ON ai_actions(created_at DESC);
