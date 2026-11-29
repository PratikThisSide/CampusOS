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

-- Seed default late fee policy
INSERT INTO late_fee_policies (name, policy_type, amount, percentage, grace_period_days, max_late_fee, active) VALUES
('Standard 7-Day Grace Fixed Penalty', 'FIXED_AMOUNT', 500.00, 0.0, 7, 500.00, TRUE),
('1% Per Week Escalating Penalty', 'PERCENTAGE', 0.00, 1.0, 3, 2500.00, TRUE);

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

-- 10. Seed Realistic Demo Fee Structures, Assignments, Invoices & Payments
DO $$
DECLARE
    term_rec RECORD;
    cs_dept_id UUID;
    ec_dept_id UUID;
    s1_id UUID;
    s2_id UUID;
    s3_id UUID;
    admin_id UUID;
    fs_tuition_id UUID := '3a111111-1111-4111-8111-111111111111'::uuid;
    fs_exam_id UUID    := '3a222222-2222-4222-8222-222222222222'::uuid;
    fs_hostel_id UUID  := '3a333333-3333-4333-8333-333333333333'::uuid;
    fs_lab_id UUID     := '3a444444-4444-4444-8444-444444444444'::uuid;
    
    as1_id UUID := '4a111111-1111-4111-8111-111111111111'::uuid;
    as2_id UUID := '4a222222-2222-4222-8222-222222222222'::uuid;
    as3_id UUID := '4a333333-3333-4333-8333-333333333333'::uuid;
    as4_id UUID := '4a444444-4444-4444-8444-444444444444'::uuid;
    
    inv1_id UUID := '5a111111-1111-4111-8111-111111111111'::uuid;
    inv2_id UUID := '5a222222-2222-4222-8222-222222222222'::uuid;
    inv3_id UUID := '5a333333-3333-4333-8333-333333333333'::uuid;
    inv4_id UUID := '5a444444-4444-4444-8444-444444444444'::uuid;

    pay1_id UUID := '6a111111-1111-4111-8111-111111111111'::uuid;
    pay2_id UUID := '6a222222-2222-4222-8222-222222222222'::uuid;
BEGIN
    SELECT id INTO term_rec FROM academic_terms WHERE active = TRUE LIMIT 1;
    IF term_rec IS NULL THEN
        SELECT id INTO term_rec FROM academic_terms LIMIT 1;
    END IF;

    SELECT id INTO cs_dept_id FROM departments WHERE code = 'CSE' LIMIT 1;
    SELECT id INTO ec_dept_id FROM departments WHERE code = 'ECE' LIMIT 1;
    
    SELECT id INTO s1_id FROM students ORDER BY enrollment_no ASC LIMIT 1;
    SELECT id INTO s2_id FROM students ORDER BY enrollment_no ASC OFFSET 1 LIMIT 1;
    SELECT id INTO s3_id FROM students ORDER BY enrollment_no ASC OFFSET 2 LIMIT 1;
    
    SELECT id INTO admin_id FROM users WHERE username = 'admin' LIMIT 1;

    IF term_rec.id IS NOT NULL AND s1_id IS NOT NULL THEN
        -- Seed Fee Structures
        INSERT INTO fee_structures (id, name, academic_term_id, department_id, fee_type, amount, due_date, description, active)
        VALUES
        (fs_tuition_id, 'Semester Tuition Fee', term_rec.id, cs_dept_id, 'TUITION', 65000.00, CURRENT_DATE + INTERVAL '30 days', 'Standard undergraduate semester tuition', TRUE),
        (fs_exam_id, 'End-Semester Examination Fee', term_rec.id, NULL, 'EXAMINATION', 3500.00, CURRENT_DATE + INTERVAL '45 days', 'Official university examination & evaluation fee', TRUE),
        (fs_hostel_id, 'Campus Hostel & Mess Fee', term_rec.id, NULL, 'HOSTEL', 42000.00, CURRENT_DATE - INTERVAL '10 days', 'Standard residential campus lodging and meals', TRUE),
        (fs_lab_id, 'Advanced Computing Laboratory Fee', term_rec.id, cs_dept_id, 'LABORATORY', 8000.00, CURRENT_DATE + INTERVAL '20 days', 'Consumables, high-performance compute access and lab maintenance', TRUE)
        ON CONFLICT (id) DO NOTHING;

        -- Seed Student 1 Fee Assignment (Full Paid)
        INSERT INTO student_fee_assignments (id, student_id, fee_structure_id, original_amount, scholarship_amount, waiver_amount, late_fee, final_amount, paid_amount, status, due_date)
        VALUES
        (as1_id, s1_id, fs_tuition_id, 65000.00, 15000.00, 0.00, 0.00, 50000.00, 50000.00, 'PAID', CURRENT_DATE + INTERVAL '30 days')
        ON CONFLICT (id) DO NOTHING;

        INSERT INTO invoices (id, invoice_number, student_id, assignment_id, amount, paid_amount, due_date, status, paid_at)
        VALUES
        (inv1_id, 'INV-2026-0001', s1_id, as1_id, 50000.00, 50000.00, CURRENT_DATE + INTERVAL '30 days', 'PAID', CURRENT_TIMESTAMP - INTERVAL '2 days')
        ON CONFLICT (id) DO NOTHING;

        INSERT INTO payments (id, invoice_id, student_id, amount, payment_method, transaction_reference, payment_status, paid_at, recorded_by, remarks)
        VALUES
        (pay1_id, inv1_id, s1_id, 50000.00, 'UPI', 'TXN-UPI-984729182', 'SUCCESS', CURRENT_TIMESTAMP - INTERVAL '2 days', admin_id, 'Online UPI settlement')
        ON CONFLICT (id) DO NOTHING;

        INSERT INTO receipts (payment_id, receipt_number, generated_at, notes)
        VALUES
        (pay1_id, 'REC-2026-0001', CURRENT_TIMESTAMP - INTERVAL '2 days', 'Official receipt for semester tuition')
        ON CONFLICT (payment_id) DO NOTHING;

        -- Seed Student 1 Exam Fee (Issued / Pending)
        INSERT INTO student_fee_assignments (id, student_id, fee_structure_id, original_amount, scholarship_amount, waiver_amount, late_fee, final_amount, paid_amount, status, due_date)
        VALUES
        (as2_id, s1_id, fs_exam_id, 3500.00, 0.00, 0.00, 0.00, 3500.00, 0.00, 'ISSUED', CURRENT_DATE + INTERVAL '45 days')
        ON CONFLICT (id) DO NOTHING;

        INSERT INTO invoices (id, invoice_number, student_id, assignment_id, amount, paid_amount, due_date, status)
        VALUES
        (inv2_id, 'INV-2026-0002', s1_id, as2_id, 3500.00, 0.00, CURRENT_DATE + INTERVAL '45 days', 'ISSUED')
        ON CONFLICT (id) DO NOTHING;

        -- Seed Student 2 (Partially Paid Tuition)
        IF s2_id IS NOT NULL THEN
            INSERT INTO student_fee_assignments (id, student_id, fee_structure_id, original_amount, scholarship_amount, waiver_amount, late_fee, final_amount, paid_amount, status, due_date)
            VALUES
            (as3_id, s2_id, fs_tuition_id, 65000.00, 0.00, 5000.00, 0.00, 60000.00, 35000.00, 'PARTIALLY_PAID', CURRENT_DATE + INTERVAL '30 days')
            ON CONFLICT (id) DO NOTHING;

            INSERT INTO invoices (id, invoice_number, student_id, assignment_id, amount, paid_amount, due_date, status)
            VALUES
            (inv3_id, 'INV-2026-0003', s2_id, as3_id, 60000.00, 35000.00, CURRENT_DATE + INTERVAL '30 days', 'PARTIALLY_PAID')
            ON CONFLICT (id) DO NOTHING;

            INSERT INTO payments (id, invoice_id, student_id, amount, payment_method, transaction_reference, payment_status, paid_at, recorded_by, remarks)
            VALUES
            (pay2_id, inv3_id, s2_id, 35000.00, 'BANK_TRANSFER', 'TXN-NEFT-49182749', 'SUCCESS', CURRENT_TIMESTAMP - INTERVAL '5 days', admin_id, 'NEFT partial payment')
            ON CONFLICT (id) DO NOTHING;

            INSERT INTO receipts (payment_id, receipt_number, generated_at, notes)
            VALUES
            (pay2_id, 'REC-2026-0002', CURRENT_TIMESTAMP - INTERVAL '5 days', 'Partial payment receipt')
            ON CONFLICT (payment_id) DO NOTHING;
        END IF;

        -- Seed Student 3 (Overdue Hostel Fee with Late Penalty)
        IF s3_id IS NOT NULL THEN
            INSERT INTO student_fee_assignments (id, student_id, fee_structure_id, original_amount, scholarship_amount, waiver_amount, late_fee, final_amount, paid_amount, status, due_date)
            VALUES
            (as4_id, s3_id, fs_hostel_id, 42000.00, 0.00, 0.00, 500.00, 42500.00, 0.00, 'OVERDUE', CURRENT_DATE - INTERVAL '10 days')
            ON CONFLICT (id) DO NOTHING;

            INSERT INTO invoices (id, invoice_number, student_id, assignment_id, amount, paid_amount, due_date, status)
            VALUES
            (inv4_id, 'INV-2026-0004', s3_id, as4_id, 42500.00, 0.00, CURRENT_DATE - INTERVAL '10 days', 'OVERDUE')
            ON CONFLICT (id) DO NOTHING;
        END IF;

        -- Seed Sample Merit Scholarship for Student 1
        INSERT INTO scholarships (student_id, name, type, amount, percentage, valid_from, status, approved_by)
        VALUES
        (s1_id, 'Academic Merit Scholarship', 'MERIT', 15000.00, 23.08, CURRENT_DATE - INTERVAL '60 days', 'ACTIVE', admin_id)
        ON CONFLICT DO NOTHING;

        -- Seed Initial Finance Audit Logs
        INSERT INTO finance_audit_log (actor_id, entity_type, entity_id, action, old_value, new_value, reason)
        VALUES
        (admin_id, 'FEE_STRUCTURE', fs_tuition_id, 'CREATE', NULL, 'Semester Tuition Fee: Rs 65000.00', 'Term fee initialization'),
        (admin_id, 'PAYMENT', pay1_id, 'RECORD_PAYMENT', NULL, 'Amount: Rs 50000.00 via UPI', 'Full settlement for INV-2026-0001');
    END IF;
END $$;
