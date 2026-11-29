-- Clean production install derived from db/migration/V15__student_documents_domain.sql; data mutations omitted.
-- ============================================================
-- V15__student_documents_domain.sql
-- CampusOS — Student Documents & Certificate Center
-- ============================================================

CREATE TABLE IF NOT EXISTS student_documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    document_type VARCHAR(50) NOT NULL,
    document_number VARCHAR(60) NOT NULL UNIQUE,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    mime_type VARCHAR(100) NOT NULL DEFAULT 'application/pdf',
    file_size BIGINT NOT NULL DEFAULT 0,
    academic_year VARCHAR(30),
    semester INT,
    issue_date DATE,
    status VARCHAR(30) NOT NULL DEFAULT 'ISSUED' CHECK (status IN ('REQUESTED', 'PROCESSING', 'APPROVED', 'ISSUED', 'REVOKED', 'REJECTED')),
    verification_code VARCHAR(64) NOT NULL UNIQUE,
    uploaded_by VARCHAR(100),
    uploaded_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    approved_by VARCHAR(100),
    approved_at TIMESTAMP WITH TIME ZONE,
    verified_at TIMESTAMP WITH TIME ZONE,
    revoked_at TIMESTAMP WITH TIME ZONE,
    rejection_reason TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_student_docs_student ON student_documents(student_id);
CREATE INDEX IF NOT EXISTS idx_student_docs_type ON student_documents(document_type);
CREATE INDEX IF NOT EXISTS idx_student_docs_status ON student_documents(status);
CREATE INDEX IF NOT EXISTS idx_student_docs_ver_code ON student_documents(verification_code);
CREATE INDEX IF NOT EXISTS idx_student_docs_doc_num ON student_documents(document_number);

CREATE TABLE IF NOT EXISTS document_audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    document_id UUID REFERENCES student_documents(id) ON DELETE SET NULL,
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    actor_user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    actor_username VARCHAR(100),
    action VARCHAR(50) NOT NULL,
    old_status VARCHAR(30),
    new_status VARCHAR(30),
    notes TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_doc_audit_student ON document_audit_logs(student_id);
CREATE INDEX IF NOT EXISTS idx_doc_audit_document ON document_audit_logs(document_id);
CREATE INDEX IF NOT EXISTS idx_doc_audit_created ON document_audit_logs(created_at DESC);
