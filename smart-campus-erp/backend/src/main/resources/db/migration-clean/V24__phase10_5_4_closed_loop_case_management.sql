-- Clean production install derived from db/migration/V24__phase10_5_4_closed_loop_case_management.sql; data mutations omitted.
-- ======================================================================
-- CampusOS Phase 10.5.4: Closed-Loop Intervention Intelligence & Case Management
-- Migration: V24__phase10_5_4_closed_loop_case_management.sql
-- ======================================================================

-- 1. Evolve academic_interventions table
ALTER TABLE academic_interventions
    ADD COLUMN IF NOT EXISTS health VARCHAR(30) NOT NULL DEFAULT 'ON_TRACK',
    ADD COLUMN IF NOT EXISTS previous_intervention_id UUID REFERENCES academic_interventions(id) ON DELETE SET NULL,
    ADD COLUMN IF NOT EXISTS is_recurring BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS recurrence_reason TEXT,
    ADD COLUMN IF NOT EXISTS recurrence_interval_days INT,
    ADD COLUMN IF NOT EXISTS ack_sla_due_at TIMESTAMP WITH TIME ZONE,
    ADD COLUMN IF NOT EXISTS start_sla_due_at TIMESTAMP WITH TIME ZONE,
    ADD COLUMN IF NOT EXISTS completion_sla_due_at TIMESTAMP WITH TIME ZONE,
    ADD COLUMN IF NOT EXISTS effectiveness_percentage_change DOUBLE PRECISION,
    ADD COLUMN IF NOT EXISTS factor_effectiveness_json TEXT;

-- Update outcome check constraint to support FAILED and INSUFFICIENT_DATA
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'chk_intervention_outcome'
    ) THEN
        ALTER TABLE academic_interventions DROP CONSTRAINT chk_intervention_outcome;
    END IF;

    ALTER TABLE academic_interventions
        ADD CONSTRAINT chk_intervention_outcome
        CHECK (outcome IS NULL OR outcome IN ('IMPROVED', 'STABLE', 'DETERIORATED', 'UNRESOLVED', 'FAILED', 'INSUFFICIENT_DATA'));
END $$;

-- Add health check constraint
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'chk_intervention_health'
    ) THEN
        ALTER TABLE academic_interventions
            ADD CONSTRAINT chk_intervention_health
            CHECK (health IN ('ON_TRACK', 'AT_RISK', 'OVERDUE', 'STALLED', 'ESCALATED', 'COMPLETED', 'RESOLVED'));
    END IF;
END $$;

-- Indexes on academic_interventions
CREATE INDEX IF NOT EXISTS idx_intervention_health ON academic_interventions(health);
CREATE INDEX IF NOT EXISTS idx_intervention_prev_id ON academic_interventions(previous_intervention_id);
CREATE INDEX IF NOT EXISTS idx_intervention_is_recurring ON academic_interventions(is_recurring);
CREATE INDEX IF NOT EXISTS idx_intervention_ack_sla ON academic_interventions(ack_sla_due_at);
CREATE INDEX IF NOT EXISTS idx_intervention_comp_sla ON academic_interventions(completion_sla_due_at);

-- 2. Evolve academic_intervention_events table
ALTER TABLE academic_intervention_events
    ADD COLUMN IF NOT EXISTS visibility VARCHAR(30) NOT NULL DEFAULT 'INTERNAL';

-- Add visibility check constraint
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'chk_intervention_event_visibility'
    ) THEN
        ALTER TABLE academic_intervention_events
            ADD CONSTRAINT chk_intervention_event_visibility
            CHECK (visibility IN ('STUDENT_VISIBLE', 'INTERNAL'));
    END IF;
END $$;

-- Index on visibility
CREATE INDEX IF NOT EXISTS idx_intervention_events_visibility ON academic_intervention_events(visibility);
