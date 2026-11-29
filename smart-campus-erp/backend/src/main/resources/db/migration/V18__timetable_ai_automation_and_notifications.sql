-- ====================================================================
-- Flyway Migration V18: Timetable AI Automation & Notifications Subsystem
-- ====================================================================

-- 1. Table: notifications
CREATE TABLE IF NOT EXISTS notifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    recipient_user_id UUID,
    recipient_email VARCHAR(100),
    recipient_role VARCHAR(30),
    title VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    notification_type VARCHAR(50) NOT NULL,
    target_entity_type VARCHAR(50),
    target_entity_id UUID,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_notifications_recipient_read
    ON notifications (recipient_user_id, is_read, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_notifications_recipient_email
    ON notifications (recipient_email, is_read, created_at DESC);

-- 2. Table: timetable_ai_configurations
CREATE TABLE IF NOT EXISTS timetable_ai_configurations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    automation_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    autonomy_level VARCHAR(30) NOT NULL DEFAULT 'AUTO_EXECUTE_LOW_RISK',
    min_confidence_threshold NUMERIC(3,2) NOT NULL DEFAULT 0.75,
    require_approval_for VARCHAR(255) NOT NULL DEFAULT 'EXAM_PERIOD,CROSS_DEPARTMENT',
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_by VARCHAR(100) DEFAULT 'SYSTEM'
);

-- Seed default timetable AI configuration row
INSERT INTO timetable_ai_configurations (id, automation_enabled, autonomy_level, min_confidence_threshold, require_approval_for, updated_at, updated_by)
SELECT 'a0000000-0000-0000-0000-000000000001'::uuid, TRUE, 'AUTO_EXECUTE_LOW_RISK', 0.75, 'EXAM_PERIOD,CROSS_DEPARTMENT', NOW(), 'SYSTEM'
WHERE NOT EXISTS (SELECT 1 FROM timetable_ai_configurations LIMIT 1);
