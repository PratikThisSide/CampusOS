-- Clean production install derived from db/migration/V23__phase10_5_3_intervention_notifications.sql; data mutations omitted.
-- ====================================================================
-- CampusOS Phase 10.5.3: Intervention Notifications & Escalation Automation
-- Migration: V23__phase10_5_3_intervention_notifications.sql
-- ====================================================================

-- 1. Evolve notifications table with intervention & lifecycle fields
ALTER TABLE notifications
    ADD COLUMN IF NOT EXISTS priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    ADD COLUMN IF NOT EXISTS status VARCHAR(20) NOT NULL DEFAULT 'UNREAD',
    ADD COLUMN IF NOT EXISTS read_at TIMESTAMP WITH TIME ZONE,
    ADD COLUMN IF NOT EXISTS dismissed_at TIMESTAMP WITH TIME ZONE,
    ADD COLUMN IF NOT EXISTS intervention_id UUID REFERENCES academic_interventions(id) ON DELETE SET NULL,
    ADD COLUMN IF NOT EXISTS event_id UUID REFERENCES academic_intervention_events(id) ON DELETE SET NULL,
    ADD COLUMN IF NOT EXISTS idempotency_key VARCHAR(150),
    ADD COLUMN IF NOT EXISTS deep_link VARCHAR(255),
    ADD COLUMN IF NOT EXISTS source_event_type VARCHAR(50);

-- Add constraints for priority and status
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'chk_notification_priority'
    ) THEN
        ALTER TABLE notifications
            ADD CONSTRAINT chk_notification_priority
            CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL'));
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'chk_notification_status'
    ) THEN
        ALTER TABLE notifications
            ADD CONSTRAINT chk_notification_status
            CHECK (status IN ('UNREAD', 'READ', 'DISMISSED'));
    END IF;
END $$;

-- Enforce database-level idempotency to prevent duplicate notifications
CREATE UNIQUE INDEX IF NOT EXISTS uq_notification_idempotency
    ON notifications (idempotency_key)
    WHERE idempotency_key IS NOT NULL;

-- Optimize inbox queries: recipient + status + created_at
CREATE INDEX IF NOT EXISTS idx_notifications_recipient_status_created
    ON notifications (recipient_user_id, status, created_at DESC);

-- Optimize intervention notifications lookup
CREATE INDEX IF NOT EXISTS idx_notifications_intervention_type
    ON notifications (intervention_id, notification_type);

-- 2. Create Academic Intervention Escalation Policies Table
CREATE TABLE IF NOT EXISTS academic_intervention_escalation_policies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    policy_version VARCHAR(20) NOT NULL UNIQUE,
    is_active BOOLEAN NOT NULL DEFAULT FALSE,
    ack_reminder_delay_hours INT NOT NULL DEFAULT 48,
    overdue_threshold_days INT NOT NULL DEFAULT 0,
    escalation_delay_days INT NOT NULL DEFAULT 3,
    critical_risk_immediate_escalation BOOLEAN NOT NULL DEFAULT TRUE,
    max_reminder_frequency_hours INT NOT NULL DEFAULT 24,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_ack_reminder_delay CHECK (ack_reminder_delay_hours >= 0),
    CONSTRAINT chk_overdue_threshold CHECK (overdue_threshold_days >= 0),
    CONSTRAINT chk_escalation_delay CHECK (escalation_delay_days >= 0),
    CONSTRAINT chk_max_reminder_freq CHECK (max_reminder_frequency_hours >= 1)
);

-- Ensure only one policy can be active at a time
CREATE UNIQUE INDEX IF NOT EXISTS uq_active_intervention_escalation_policy
    ON academic_intervention_escalation_policies (is_active)
    WHERE is_active = TRUE;
