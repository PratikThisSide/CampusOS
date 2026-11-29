-- Clean production install derived from db/migration/V13__finance_and_fees_domain.sql; data mutations omitted.
-- V13__finance_and_fees_domain.sql
-- Smart Fees, Payments, Invoices, Receipts, Scholarships, Waivers & Financial Analytics Domain

-- 1. Late Fee Policies
CREATE TABLE IF NOT EXISTS late_fee_policies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL,
    policy_type VARCHAR(30) NOT NULL, -- 'FIXED_AMOUNT', 'PERCENTAGE', 'DAILY_CHARGE'
    amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    percentage DECIMAL(5, 2) DEFAULT 0.00,
    grace_period_days INTEGER NOT NULL DEFAULT 0,
    max_late_fee DECIMAL(12, 2),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 2. Fee Structures
CREATE TABLE IF NOT EXISTS fee_structures (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL,
    academic_term_id UUID NOT NULL REFERENCES academic_terms(id) ON DELETE CASCADE,
    department_id UUID REFERENCES departments(id) ON DELETE SET NULL,
    fee_type VARCHAR(50) NOT NULL, -- 'TUITION', 'EXAMINATION', 'LIBRARY', 'HOSTEL', 'TRANSPORT', 'LABORATORY', 'DEVELOPMENT', 'SPORTS', 'OTHER'
    amount DECIMAL(12, 2) NOT NULL CHECK (amount >= 0),
    due_date DATE NOT NULL,
    description TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_fee_structures_term ON fee_structures(academic_term_id);
CREATE INDEX IF NOT EXISTS idx_fee_structures_dept ON fee_structures(department_id);
CREATE INDEX IF NOT EXISTS idx_fee_structures_type ON fee_structures(fee_type);
CREATE INDEX IF NOT EXISTS idx_fee_structures_active ON fee_structures(active);

-- 3. Student Fee Assignments
CREATE TABLE IF NOT EXISTS student_fee_assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    fee_structure_id UUID NOT NULL REFERENCES fee_structures(id) ON DELETE CASCADE,
    original_amount DECIMAL(12, 2) NOT NULL CHECK (original_amount >= 0),
    scholarship_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00 CHECK (scholarship_amount >= 0),
    waiver_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00 CHECK (waiver_amount >= 0),
    late_fee DECIMAL(12, 2) NOT NULL DEFAULT 0.00 CHECK (late_fee >= 0),
    final_amount DECIMAL(12, 2) NOT NULL CHECK (final_amount >= 0),
    paid_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00 CHECK (paid_amount >= 0),
    status VARCHAR(30) NOT NULL DEFAULT 'ISSUED', -- 'DRAFT', 'ISSUED', 'PARTIALLY_PAID', 'PAID', 'OVERDUE', 'WAIVED', 'CANCELLED'
    due_date DATE NOT NULL,
    assigned_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_student_fee_structure UNIQUE (student_id, fee_structure_id)
);

CREATE INDEX IF NOT EXISTS idx_fee_assign_student ON student_fee_assignments(student_id);
CREATE INDEX IF NOT EXISTS idx_fee_assign_structure ON student_fee_assignments(fee_structure_id);
CREATE INDEX IF NOT EXISTS idx_fee_assign_status ON student_fee_assignments(status);
CREATE INDEX IF NOT EXISTS idx_fee_assign_due ON student_fee_assignments(due_date);

-- 4. Invoices
CREATE TABLE IF NOT EXISTS invoices (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    invoice_number VARCHAR(50) NOT NULL UNIQUE,
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    assignment_id UUID NOT NULL REFERENCES student_fee_assignments(id) ON DELETE CASCADE,
    amount DECIMAL(12, 2) NOT NULL CHECK (amount >= 0),
    paid_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00 CHECK (paid_amount >= 0),
    due_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ISSUED', -- 'DRAFT', 'ISSUED', 'PARTIALLY_PAID', 'PAID', 'OVERDUE', 'WAIVED', 'CANCELLED'
    issued_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    paid_at TIMESTAMP WITH TIME ZONE,
    notes TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_invoices_student ON invoices(student_id);
CREATE INDEX IF NOT EXISTS idx_invoices_assignment ON invoices(assignment_id);
CREATE INDEX IF NOT EXISTS idx_invoices_status ON invoices(status);
CREATE INDEX IF NOT EXISTS idx_invoices_due ON invoices(due_date);
CREATE INDEX IF NOT EXISTS idx_invoices_number ON invoices(invoice_number);

-- 5. Payments
CREATE TABLE IF NOT EXISTS payments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    invoice_id UUID NOT NULL REFERENCES invoices(id) ON DELETE CASCADE,
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    amount DECIMAL(12, 2) NOT NULL CHECK (amount > 0),
    payment_method VARCHAR(30) NOT NULL, -- 'CASH', 'UPI', 'CARD', 'BANK_TRANSFER', 'ONLINE', 'OTHER'
    transaction_reference VARCHAR(100) UNIQUE,
    payment_status VARCHAR(30) NOT NULL DEFAULT 'SUCCESS', -- 'SUCCESS', 'PENDING', 'FAILED', 'REFUNDED'
    paid_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    recorded_by UUID REFERENCES users(id) ON DELETE SET NULL,
    remarks TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_payments_invoice ON payments(invoice_id);
CREATE INDEX IF NOT EXISTS idx_payments_student ON payments(student_id);
CREATE INDEX IF NOT EXISTS idx_payments_date ON payments(paid_at);
CREATE INDEX IF NOT EXISTS idx_payments_method ON payments(payment_method);
CREATE INDEX IF NOT EXISTS idx_payments_reference ON payments(transaction_reference);

-- 6. Receipts
CREATE TABLE IF NOT EXISTS receipts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    payment_id UUID NOT NULL UNIQUE REFERENCES payments(id) ON DELETE CASCADE,
    receipt_number VARCHAR(50) NOT NULL UNIQUE,
    generated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    notes TEXT
);

CREATE INDEX IF NOT EXISTS idx_receipts_payment ON receipts(payment_id);
CREATE INDEX IF NOT EXISTS idx_receipts_number ON receipts(receipt_number);

-- 7. Scholarships
CREATE TABLE IF NOT EXISTS scholarships (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    name VARCHAR(150) NOT NULL,
    type VARCHAR(50) NOT NULL, -- 'MERIT', 'NEED_BASED', 'SPORTS', 'SPECIAL_CATEGORY', 'INSTITUTIONAL'
    amount DECIMAL(12, 2) CHECK (amount >= 0),
    percentage DECIMAL(5, 2) CHECK (percentage >= 0 AND percentage <= 100),
    valid_from DATE NOT NULL,
    valid_until DATE,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE', -- 'ACTIVE', 'EXPIRED', 'REVOKED'
    approved_by UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_scholarships_student ON scholarships(student_id);
CREATE INDEX IF NOT EXISTS idx_scholarships_status ON scholarships(status);

-- 8. Fee Waivers
CREATE TABLE IF NOT EXISTS fee_waivers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    assignment_id UUID NOT NULL REFERENCES student_fee_assignments(id) ON DELETE CASCADE,
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    amount DECIMAL(12, 2) NOT NULL CHECK (amount > 0),
    reason TEXT NOT NULL,
    approved_by UUID REFERENCES users(id) ON DELETE SET NULL,
    approved_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_fee_waivers_assignment ON fee_waivers(assignment_id);
CREATE INDEX IF NOT EXISTS idx_fee_waivers_student ON fee_waivers(student_id);

-- 9. Finance Audit Log
CREATE TABLE IF NOT EXISTS finance_audit_log (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    actor_id UUID REFERENCES users(id) ON DELETE SET NULL,
    entity_type VARCHAR(50) NOT NULL, -- 'FEE_STRUCTURE', 'FEE_ASSIGNMENT', 'INVOICE', 'PAYMENT', 'SCHOLARSHIP', 'WAIVER'
    entity_id UUID NOT NULL,
    action VARCHAR(50) NOT NULL, -- 'CREATE', 'ASSIGN', 'RECORD_PAYMENT', 'WAIVE', 'APPLY_SCHOLARSHIP', 'CANCEL', 'APPLY_LATE_FEE'
    old_value TEXT,
    new_value TEXT,
    reason TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_finance_audit_entity ON finance_audit_log(entity_type, entity_id);
CREATE INDEX IF NOT EXISTS idx_finance_audit_actor ON finance_audit_log(actor_id);
CREATE INDEX IF NOT EXISTS idx_finance_audit_created ON finance_audit_log(created_at);
