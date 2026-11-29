-- Clean production install derived from db/migration/V22__phase10_5_2_academic_intervention_engine.sql; data mutations omitted.
-- ======================================================================
-- CampusOS Phase 10.5.2: Academic Intervention Engine & Workflow
-- Tables: academic_interventions, academic_intervention_events
-- ======================================================================

-- 1. Academic Interventions Table
CREATE TABLE IF NOT EXISTS academic_interventions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    source_assessment_id UUID NOT NULL REFERENCES academic_risk_assessments(id) ON DELETE CASCADE,
    
    intervention_type VARCHAR(40) NOT NULL,
    priority VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'RECOMMENDED',
    
    title VARCHAR(200) NOT NULL,
    description TEXT,
    
    -- Assignment & Ownership
    assigned_faculty_id UUID REFERENCES faculty(id) ON DELETE SET NULL,
    assigned_by UUID REFERENCES users(id) ON DELETE SET NULL,
    assigned_at TIMESTAMP WITH TIME ZONE,
    due_date TIMESTAMP WITH TIME ZONE,
    
    -- Workflow Milestones
    acknowledged_at TIMESTAMP WITH TIME ZONE,
    acknowledged_by UUID REFERENCES users(id) ON DELETE SET NULL,
    
    started_at TIMESTAMP WITH TIME ZONE,
    
    completed_at TIMESTAMP WITH TIME ZONE,
    completed_by UUID REFERENCES users(id) ON DELETE SET NULL,
    resolution_notes TEXT,
    
    -- Escalation
    escalated_at TIMESTAMP WITH TIME ZONE,
    escalated_by UUID REFERENCES users(id) ON DELETE SET NULL,
    escalation_reason TEXT,
    
    -- Cancellation
    cancelled_at TIMESTAMP WITH TIME ZONE,
    cancelled_by UUID REFERENCES users(id) ON DELETE SET NULL,
    cancellation_reason TEXT,
    
    -- Reassessment & Outcome
    reassessment_id UUID REFERENCES academic_risk_assessments(id) ON DELETE SET NULL,
    initial_risk_score DOUBLE PRECISION NOT NULL,
    initial_risk_level VARCHAR(20) NOT NULL,
    reassessment_risk_score DOUBLE PRECISION,
    reassessment_risk_level VARCHAR(20),
    score_delta DOUBLE PRECISION,
    outcome VARCHAR(30),
    
    -- Concurrency & Audit
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    -- Constraints
    CONSTRAINT chk_intervention_type CHECK (
        intervention_type IN (
            'FACULTY_MENTORING',
            'REMEDIAL_CLASS',
            'ATTENDANCE_INTERVENTION',
            'BACKLOG_RECOVERY',
            'ACADEMIC_COUNSELLING',
            'ASSIGNMENT_SUPPORT',
            'HOD_ESCALATION'
        )
    ),
    CONSTRAINT chk_intervention_priority CHECK (
        priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')
    ),
    CONSTRAINT chk_intervention_status CHECK (
        status IN (
            'RECOMMENDED',
            'ASSIGNED',
            'ACKNOWLEDGED',
            'IN_PROGRESS',
            'COMPLETED',
            'REASSESSED',
            'RESOLVED',
            'ESCALATED',
            'CANCELLED'
        )
    ),
    CONSTRAINT chk_intervention_outcome CHECK (
        outcome IS NULL OR outcome IN ('IMPROVED', 'STABLE', 'DETERIORATED', 'UNRESOLVED')
    )
);

-- Partial Unique Index for Database-Level Idempotency:
-- Exactly one active (non-terminal) intervention of a given type per student
CREATE UNIQUE INDEX IF NOT EXISTS uq_active_student_intervention
    ON academic_interventions (student_id, intervention_type)
    WHERE status NOT IN ('RESOLVED', 'CANCELLED');

-- Query & Workflow Indexes
CREATE INDEX IF NOT EXISTS idx_intervention_student ON academic_interventions(student_id);
CREATE INDEX IF NOT EXISTS idx_intervention_source_assessment ON academic_interventions(source_assessment_id);
CREATE INDEX IF NOT EXISTS idx_intervention_status ON academic_interventions(status);
CREATE INDEX IF NOT EXISTS idx_intervention_priority ON academic_interventions(priority);
CREATE INDEX IF NOT EXISTS idx_intervention_type ON academic_interventions(intervention_type);
CREATE INDEX IF NOT EXISTS idx_intervention_faculty ON academic_interventions(assigned_faculty_id);
CREATE INDEX IF NOT EXISTS idx_intervention_due_date ON academic_interventions(due_date);

-- 2. Academic Intervention Events (Immutable Audit Trail)
CREATE TABLE IF NOT EXISTS academic_intervention_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    intervention_id UUID NOT NULL REFERENCES academic_interventions(id) ON DELETE CASCADE,
    actor_id UUID REFERENCES users(id) ON DELETE SET NULL,
    actor_role VARCHAR(30),
    actor_name VARCHAR(100),
    
    from_status VARCHAR(30),
    to_status VARCHAR(30) NOT NULL,
    action VARCHAR(50) NOT NULL,
    notes TEXT,
    
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_intervention_events_intervention ON academic_intervention_events(intervention_id);
CREATE INDEX IF NOT EXISTS idx_intervention_events_created_at ON academic_intervention_events(created_at);
