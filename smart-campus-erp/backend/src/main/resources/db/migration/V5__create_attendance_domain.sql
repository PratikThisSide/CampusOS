-- Drop old flat attendance table
DROP TABLE IF EXISTS attendance CASCADE;

-- Attendance session - one teaching session
CREATE TABLE attendance_sessions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    course_id UUID NOT NULL REFERENCES courses(id),
    section_id UUID NOT NULL REFERENCES sections(id),
    faculty_id UUID NOT NULL REFERENCES faculty(id),
    academic_term_id UUID NOT NULL REFERENCES academic_terms(id),
    session_date DATE NOT NULL,
    start_time TIME,
    end_time TIME,
    topic VARCHAR(200),
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',  -- SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED
    created_by UUID REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    
    CONSTRAINT uq_session_unique UNIQUE (section_id, academic_term_id, session_date, start_time)
);

CREATE INDEX idx_sessions_course ON attendance_sessions(course_id);
CREATE INDEX idx_sessions_section ON attendance_sessions(section_id);
CREATE INDEX idx_sessions_faculty ON attendance_sessions(faculty_id);
CREATE INDEX idx_sessions_term ON attendance_sessions(academic_term_id);
CREATE INDEX idx_sessions_date ON attendance_sessions(session_date);
CREATE INDEX idx_sessions_section_date ON attendance_sessions(section_id, session_date);

-- Attendance record - individual student attendance
CREATE TABLE attendance_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id UUID NOT NULL REFERENCES attendance_sessions(id) ON DELETE CASCADE,
    student_id UUID NOT NULL REFERENCES students(id),
    status VARCHAR(10) NOT NULL,  -- PRESENT, ABSENT, EXCUSED
    marked_by UUID REFERENCES users(id),
    notes VARCHAR(200),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    
    CONSTRAINT uq_record_per_session UNIQUE (session_id, student_id)
);

CREATE INDEX idx_records_session ON attendance_records(session_id);
CREATE INDEX idx_records_student ON attendance_records(student_id);
CREATE INDEX idx_records_status ON attendance_records(status);
CREATE INDEX idx_records_student_session ON attendance_records(student_id, session_id);

-- Attendance import tracking
CREATE TABLE attendance_imports (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    filename VARCHAR(255) NOT NULL,
    source VARCHAR(20) NOT NULL,  -- MANUAL, EXCEL, CSV, GOOGLE_SHEETS
    uploaded_by UUID NOT NULL REFERENCES users(id),
    status VARCHAR(20) NOT NULL DEFAULT 'UPLOADED',  -- UPLOADED, PROCESSING, PREVIEW_READY, CONFIRMED, COMPLETED, FAILED
    total_rows INTEGER DEFAULT 0,
    valid_rows INTEGER DEFAULT 0,
    invalid_rows INTEGER DEFAULT 0,
    duplicate_rows INTEGER DEFAULT 0,
    conflict_rows INTEGER DEFAULT 0,
    unknown_students INTEGER DEFAULT 0,
    unknown_courses INTEGER DEFAULT 0,
    error_message TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_imports_uploaded_by ON attendance_imports(uploaded_by);
CREATE INDEX idx_imports_status ON attendance_imports(status);

-- Import record rows
CREATE TABLE attendance_import_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    import_id UUID NOT NULL REFERENCES attendance_imports(id) ON DELETE CASCADE,
    row_number INTEGER NOT NULL,
    enrollment_no VARCHAR(20),
    student_name VARCHAR(100),
    course_code VARCHAR(15),
    section_name VARCHAR(10),
    session_date DATE,
    status VARCHAR(10),
    normalized_status VARCHAR(10),  -- after normalization
    matched_student_id UUID REFERENCES students(id),
    matched_session_id UUID REFERENCES attendance_sessions(id),
    validation_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',  -- PENDING, VALID, INVALID, DUPLICATE, CONFLICT, UNKNOWN_STUDENT, UNKNOWN_COURSE
    validation_errors TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_import_records_import ON attendance_import_records(import_id);
CREATE INDEX idx_import_records_validation ON attendance_import_records(validation_status);

-- Conflict tracking
CREATE TABLE attendance_conflicts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    import_record_id UUID NOT NULL REFERENCES attendance_import_records(id),
    existing_record_id UUID REFERENCES attendance_records(id),
    session_id UUID NOT NULL REFERENCES attendance_sessions(id),
    student_id UUID NOT NULL REFERENCES students(id),
    existing_status VARCHAR(10) NOT NULL,
    imported_status VARCHAR(10) NOT NULL,
    resolution VARCHAR(20),  -- KEEP_EXISTING, USE_IMPORTED, PENDING
    resolved_by UUID REFERENCES users(id),
    resolved_at TIMESTAMPTZ,
    reason VARCHAR(200),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_conflicts_import ON attendance_conflicts(import_record_id);
CREATE INDEX idx_conflicts_session ON attendance_conflicts(session_id);
CREATE INDEX idx_conflicts_resolution ON attendance_conflicts(resolution);

-- Attendance audit log
CREATE TABLE attendance_audit_log (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id),
    operation VARCHAR(30) NOT NULL,  -- SESSION_CREATED, ATTENDANCE_MARKED, ATTENDANCE_MODIFIED, ATTENDANCE_DELETED, IMPORT_CREATED, IMPORT_CONFIRMED, CONFLICT_RESOLVED
    resource_type VARCHAR(30) NOT NULL,  -- SESSION, RECORD, IMPORT, CONFLICT
    resource_id UUID NOT NULL,
    before_state JSONB,
    after_state JSONB,
    details VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_audit_user ON attendance_audit_log(user_id);
CREATE INDEX idx_audit_operation ON attendance_audit_log(operation);
CREATE INDEX idx_audit_resource ON attendance_audit_log(resource_type, resource_id);
CREATE INDEX idx_audit_created ON attendance_audit_log(created_at);

-- Institutional attendance policy
CREATE TABLE institutional_policies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    policy_key VARCHAR(50) NOT NULL UNIQUE,
    policy_value VARCHAR(200) NOT NULL,
    description VARCHAR(200),
    updated_by UUID REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Default attendance threshold
INSERT INTO institutional_policies (policy_key, policy_value, description)
VALUES ('minimum_attendance_percentage', '75', 'Minimum attendance percentage required for students')
ON CONFLICT (policy_key) DO NOTHING;
