# Attendance Database Schema

This document covers the 7 tables introduced by the `V5__create_attendance_domain.sql` migration and the seed data from `V6__seed_attendance_data.sql`.

---

## Table of Contents

1. [Schema Overview](#schema-overview)
2. [Table Definitions](#table-definitions)
   - [attendance_sessions](#attendance_sessions)
   - [attendance_records](#attendance_records)
   - [attendance_imports](#attendance_imports)
   - [attendance_import_records](#attendance_import_records)
   - [attendance_conflicts](#attendance_conflicts)
   - [attendance_audit_log](#attendance_audit_log)
   - [institutional_policies](#institutional_policies)
3. [Entity Relationships](#entity-relationships)
4. [V5 Migration Details](#v5-migration-details)
5. [V6 Seed Data](#v6-seed-data)
6. [Index Strategy](#index-strategy)

---

## Schema Overview

The attendance domain introduces 7 tables that replace the legacy flat `attendance` table (dropped via `DROP TABLE IF EXISTS attendance CASCADE`).

```
┌──────────────────────┐
│   attendance_sessions │
│──────────────────────│
│ id (PK)             │
│ course_id (FK)       │──────┐
│ section_id (FK)      │      │
│ faculty_id (FK)      │      │
│ academic_term_id (FK)│      │
│ session_date         │      │
│ start_time           │      │
│ end_time             │      │
│ topic                │      │
│ status               │      │
│ created_by (FK)      │      │
│ created_at           │      │
│ updated_at           │      │
└──────────┬───────────┘      │
           │                  │
           │ 1:N              │
           ▼                  │
┌──────────────────────┐      │
│  attendance_records   │      │
│──────────────────────│      │
│ id (PK)             │      │
│ session_id (FK) ◀───┼──────┘
│ student_id (FK)      │
│ status               │
│ marked_by (FK)       │
│ notes                │
│ created_at           │
│ updated_at           │
└──────────────────────┘

┌──────────────────────┐
│  attendance_imports   │
│──────────────────────│
│ id (PK)             │
│ filename             │
│ source               │
│ uploaded_by (FK)     │
│ status               │
│ total_rows           │
│ valid_rows           │
│ invalid_rows         │
│ duplicate_rows       │
│ conflict_rows        │
│ unknown_students     │
│ unknown_courses      │
│ error_message        │
│ created_at           │
│ updated_at           │
└──────────┬───────────┘
           │ 1:N
           ▼
┌────────────────────────────┐
│ attendance_import_records   │
│────────────────────────────│
│ id (PK)                   │
│ import_id (FK)            │
│ row_number                 │
│ enrollment_no              │
│ student_name               │
│ course_code                │
│ section_name               │
│ session_date               │
│ status                     │
│ normalized_status          │
│ matched_student_id (FK)    │
│ matched_session_id (FK)    │
│ validation_status          │
│ validation_errors          │
│ created_at                 │
└──────────┬─────────────────┘
           │ 1:N
           ▼
┌──────────────────────────┐
│   attendance_conflicts    │
│──────────────────────────│
│ id (PK)                 │
│ import_record_id (FK)    │
│ existing_record_id (FK)  │
│ session_id (FK)          │
│ student_id (FK)          │
│ existing_status          │
│ imported_status          │
│ resolution               │
│ resolved_by (FK)         │
│ resolved_at              │
│ reason                   │
│ created_at               │
└──────────────────────────┘

┌──────────────────────────┐
│  attendance_audit_log     │
│──────────────────────────│
│ id (PK)                 │
│ user_id (FK)             │
│ operation                │
│ resource_type            │
│ resource_id              │
│ before_state (JSONB)     │
│ after_state (JSONB)      │
│ details                  │
│ created_at               │
└──────────────────────────┘

┌──────────────────────────┐
│  institutional_policies   │
│──────────────────────────│
│ id (PK)                 │
│ policy_key (UNIQUE)      │
│ policy_value             │
│ description              │
│ updated_by (FK)          │
│ created_at               │
│ updated_at               │
└──────────────────────────┘
```

---

## Table Definitions

### attendance_sessions

Stores individual teaching sessions tied to a course, section, faculty, and academic term.

| Column | Type | Nullable | Default | Description |
|--------|------|----------|---------|-------------|
| `id` | UUID | No | gen_random_uuid() | Primary key |
| `course_id` | UUID | No | | FK → `courses(id)` |
| `section_id` | UUID | No | | FK → `sections(id)` |
| `faculty_id` | UUID | No | | FK → `faculty(id)` |
| `academic_term_id` | UUID | No | | FK → `academic_terms(id)` |
| `session_date` | DATE | No | | Date of the session |
| `start_time` | TIME | Yes | | Session start time |
| `end_time` | TIME | Yes | | Session end time |
| `topic` | VARCHAR(200) | Yes | | Topic covered in session |
| `status` | VARCHAR(20) | No | 'SCHEDULED' | SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED |
| `created_by` | UUID | Yes | | FK → `users(id)` |
| `created_at` | TIMESTAMPTZ | No | now() | Row creation time |
| `updated_at` | TIMESTAMPTZ | No | now() | Last update time |

**Constraints:**

```sql
CONSTRAINT uq_session_unique UNIQUE (section_id, academic_term_id, session_date, start_time)
```

This unique constraint ensures that no two sessions can exist for the same section on the same date at the same start time within the same academic term.

---

### attendance_records

Individual student attendance records linked to a session.

| Column | Type | Nullable | Default | Description |
|--------|------|----------|---------|-------------|
| `id` | UUID | No | gen_random_uuid() | Primary key |
| `session_id` | UUID | No | | FK → `attendance_sessions(id)` ON DELETE CASCADE |
| `student_id` | UUID | No | | FK → `students(id)` |
| `status` | VARCHAR(10) | No | | PRESENT, ABSENT, EXCUSED |
| `marked_by` | UUID | Yes | | FK → `users(id)` |
| `notes` | VARCHAR(200) | Yes | | Optional notes (e.g., "Medical leave approved") |
| `created_at` | TIMESTAMPTZ | No | now() | Row creation time |
| `updated_at` | TIMESTAMPTZ | No | now() | Last update time |

**Constraints:**

```sql
CONSTRAINT uq_record_per_session UNIQUE (session_id, student_id)
```

The `ON DELETE CASCADE` on `session_id` ensures that when a session is deleted, all its attendance records are automatically removed.

---

### attendance_imports

Tracks batch import jobs from Excel/CSV file uploads.

| Column | Type | Nullable | Default | Description |
|--------|------|----------|---------|-------------|
| `id` | UUID | No | gen_random_uuid() | Primary key |
| `filename` | VARCHAR(255) | No | | Original filename |
| `source` | VARCHAR(20) | No | | MANUAL, EXCEL, CSV, GOOGLE_SHEETS |
| `uploaded_by` | UUID | No | | FK → `users(id)` |
| `status` | VARCHAR(20) | No | 'UPLOADED' | UPLOADED, PROCESSING, PREVIEW_READY, CONFIRMED, COMPLETED, FAILED |
| `total_rows` | INTEGER | Yes | 0 | Total rows parsed from file |
| `valid_rows` | INTEGER | Yes | 0 | Rows that passed all validation checks |
| `invalid_rows` | INTEGER | Yes | 0 | Rows with format or data errors |
| `duplicate_rows` | INTEGER | Yes | 0 | Rows that duplicate existing records |
| `conflict_rows` | INTEGER | Yes | 0 | Rows that conflict with existing records |
| `unknown_students` | INTEGER | Yes | 0 | Rows with unresolvable enrollment numbers |
| `unknown_courses` | INTEGER | Yes | 0 | Rows with unresolvable course codes |
| `error_message` | TEXT | Yes | | Error details if status is FAILED |
| `created_at` | TIMESTAMPTZ | No | now() | Row creation time |
| `updated_at` | TIMESTAMPTZ | No | now() | Last update time |

---

### attendance_import_records

Each row from an imported file, with validation results and matched entity references.

| Column | Type | Nullable | Default | Description |
|--------|------|----------|---------|-------------|
| `id` | UUID | No | gen_random_uuid() | Primary key |
| `import_id` | UUID | No | | FK → `attendance_imports(id)` ON DELETE CASCADE |
| `row_number` | INTEGER | No | | Row number in source file (1-indexed) |
| `enrollment_no` | VARCHAR(20) | Yes | | Student enrollment number from file |
| `student_name` | VARCHAR(100) | Yes | | Student name from file |
| `course_code` | VARCHAR(15) | Yes | | Course code from file |
| `section_name` | VARCHAR(10) | Yes | | Section name from file |
| `session_date` | DATE | Yes | | Session date from file |
| `status` | VARCHAR(10) | Yes | | Raw status value from file |
| `normalized_status` | VARCHAR(10) | Yes | | Status after normalization (PRESENT/ABSENT/EXCUSED) |
| `matched_student_id` | UUID | Yes | | FK → `students(id)` — matched student |
| `matched_session_id` | UUID | Yes | | FK → `attendance_sessions(id)` — matched session |
| `validation_status` | VARCHAR(20) | No | 'PENDING' | PENDING, VALID, INVALID, DUPLICATE, CONFLICT, UNKNOWN_STUDENT, UNKNOWN_COURSE |
| `validation_errors` | TEXT | Yes | | Error description if validation failed |
| `created_at` | TIMESTAMPTZ | No | now() | Row creation time |

**ON DELETE CASCADE:** When the parent import is deleted, all its import records are also deleted.

---

### attendance_conflicts

Created when an imported attendance record conflicts with an existing record in the database.

| Column | Type | Nullable | Default | Description |
|--------|------|----------|---------|-------------|
| `id` | UUID | No | gen_random_uuid() | Primary key |
| `import_record_id` | UUID | No | | FK → `attendance_import_records(id)` |
| `existing_record_id` | UUID | Yes | | FK → `attendance_records(id)` — the conflicting record |
| `session_id` | UUID | No | | FK → `attendance_sessions(id)` |
| `student_id` | UUID | No | | FK → `students(id)` |
| `existing_status` | VARCHAR(10) | No | | Current status in database |
| `imported_status` | VARCHAR(10) | No | | Status from the import file |
| `resolution` | VARCHAR(20) | Yes | | KEEP_EXISTING, USE_IMPORTED, PENDING |
| `resolved_by` | UUID | Yes | | FK → `users(id)` — who resolved |
| `resolved_at` | TIMESTAMPTZ | Yes | | Timestamp of resolution |
| `reason` | VARCHAR(200) | Yes | | Human-readable reason for resolution |
| `created_at` | TIMESTAMPTZ | No | now() | Row creation time |

---

### attendance_audit_log

Immutable append-only log of every mutation in the attendance domain.

| Column | Type | Nullable | Default | Description |
|--------|------|----------|---------|-------------|
| `id` | UUID | No | gen_random_uuid() | Primary key |
| `user_id` | UUID | Yes | | FK → `users(id)` — who performed the action |
| `operation` | VARCHAR(30) | No | | Operation type (see below) |
| `resource_type` | VARCHAR(30) | No | | Resource type (see below) |
| `resource_id` | UUID | No | | ID of the affected resource |
| `before_state` | JSONB | Yes | | JSON snapshot of state before mutation |
| `after_state` | JSONB | Yes | | JSON snapshot of state after mutation |
| `details` | VARCHAR(500) | Yes | | Human-readable description |
| `created_at` | TIMESTAMPTZ | No | now() | Mutation timestamp |

**Operation Values:**

| Operation | Resource Type | Description |
|-----------|---------------|-------------|
| SESSION_CREATED | SESSION | New session created |
| SESSION_UPDATED | SESSION | Session status changed |
| SESSION_DELETED | SESSION | Session deleted |
| ATTENDANCE_MARKED | RECORD | New attendance record created |
| ATTENDANCE_MODIFIED | RECORD | Record status changed |
| ATTENDANCE_DELETED | RECORD | Record deleted |
| IMPORT_CREATED | IMPORT | File import uploaded and processed |
| IMPORT_CONFIRMED | IMPORT | Import confirmed; records committed |
| IMPORT_FAILED | IMPORT | Import processing failed |
| CONFLICT_RESOLVED | CONFLICT | Conflict resolution applied |
| SESSION_UPDATED | POLICY | Attendance threshold policy updated |

---

### institutional_policies

Key-value store for institutional-level configuration.

| Column | Type | Nullable | Default | Description |
|--------|------|----------|---------|-------------|
| `id` | UUID | No | gen_random_uuid() | Primary key |
| `policy_key` | VARCHAR(50) | No | | Unique key identifier |
| `policy_value` | VARCHAR(200) | No | | Policy value |
| `description` | VARCHAR(200) | Yes | | Human-readable description |
| `updated_by` | UUID | Yes | | FK → `users(id)` |
| `created_at` | TIMESTAMPTZ | No | now() | Row creation time |
| `updated_at` | TIMESTAMPTZ | No | now() | Last update time |

**Constraints:**

```sql
CONSTRAINT institutional_policies_policy_key_key UNIQUE (policy_key)
```

---

## Entity Relationships

### External References (outgoing FKs)

| Table | Column | References |
|-------|--------|------------|
| attendance_sessions | course_id | courses(id) |
| attendance_sessions | section_id | sections(id) |
| attendance_sessions | faculty_id | faculty(id) |
| attendance_sessions | academic_term_id | academic_terms(id) |
| attendance_sessions | created_by | users(id) |
| attendance_records | session_id | attendance_sessions(id) |
| attendance_records | student_id | students(id) |
| attendance_records | marked_by | users(id) |
| attendance_imports | uploaded_by | users(id) |
| attendance_import_records | import_id | attendance_imports(id) |
| attendance_import_records | matched_student_id | students(id) |
| attendance_import_records | matched_session_id | attendance_sessions(id) |
| attendance_conflicts | import_record_id | attendance_import_records(id) |
| attendance_conflicts | existing_record_id | attendance_records(id) |
| attendance_conflicts | session_id | attendance_sessions(id) |
| attendance_conflicts | student_id | students(id) |
| attendance_conflicts | resolved_by | users(id) |
| attendance_audit_log | user_id | users(id) |
| institutional_policies | updated_by | users(id) |

### Internal Relationships (within attendance domain)

```
attendance_sessions ──1:N──▶ attendance_records
       │                         │
       │                         └── referenced by ▶ attendance_conflicts.session_id
       │
       └── referenced by ▶ attendance_import_records.matched_session_id

attendance_imports ──1:N──▶ attendance_import_records
       │                         │
       │                         ├── referenced by ▶ attendance_conflicts.import_record_id
       │                         │
       │                         └── referenced by ▶ attendance_records (via matched_session_id + matched_student_id)

attendance_records ──referenced by──▶ attendance_conflicts.existing_record_id
```

---

## V5 Migration Details

### Migration Script: `V5__create_attendance_domain.sql`

1. **Drops legacy table:**
   ```sql
   DROP TABLE IF EXISTS attendance CASCADE;
   ```
   The old flat `attendance` table is removed. The `CASCADE` ensures dependent objects (indexes, constraints) are also dropped.

2. **Creates 7 tables** with all columns, constraints, and indexes as documented above.

3. **Seeds default policy:**
   ```sql
   INSERT INTO institutional_policies (policy_key, policy_value, description)
   VALUES ('minimum_attendance_percentage', '75', 'Minimum attendance percentage required for students')
   ON CONFLICT (policy_key) DO NOTHING;
   ```
   This ensures a 75% minimum attendance threshold exists by default. The `ON CONFLICT` clause makes the migration idempotent.

---

## V6 Seed Data

### Migration Script: `V6__seed_attendance_data.sql`

The V6 migration seeds the attendance domain with test data across 8 parts:

#### Part 1: Sections (13 sections)
- Creates named sections (ATT-A through ATT-J) for Fall 2025 and Spring 2026
- Sections span 9 courses: CS101, CS201, CS301, CS302, CS401, CS402, EE101, EE201, EE301, IT101
- Each section has a max capacity of 60 and current enrollment between 20-30

#### Part 2: Enrollments (50 students)
- Enrolls up to 50 students (STU-001 through STU-050) across the ATT sections
- Uses a deterministic distribution: `(rn % 5) < 3` means 60% of students are enrolled in each section
- Generates random internal/external marks and grades
- Random attendance percentages between 50-98%

#### Part 3: Sessions (32 sessions)
- **Fall 2025**: 22 sessions (8 per section × ~3 sections), 3 days apart, starting at term start_date
  - Time: 09:00–10:00
  - Status: COMPLETED
  - Topics cycle through: Course Introduction, Fundamentals Part 1/2, Mid-term Review, Advanced Topics, Guest Lecture
- **Spring 2026**: 10 sessions (4 per section), 3 days apart
  - Time: 10:00–11:00
  - First 3 sessions: COMPLETED; remaining: SCHEDULED
  - Topics: Semester Kickoff, Core Module Part 1/2, Lab Session

#### Part 4: Attendance Records (300+ records)
- Generates attendance records for each session × enrolled student
- Distribution: 80% PRESENT, 10% ABSENT, 10% EXCUSED (via modulo 10 on row number)
- ABSENT records get note "Absent without notice"
- EXCUSED records get note "Medical leave approved"
- Skips students that already have records (idempotent)

#### Part 5: Import Records (50 rows)
- Creates one completed import: `attendance_fall2025_batch1.csv`
- 50 import records with validation breakdown:
  - 43 VALID
  - 2 INVALID
  - 3 DUPLICATE
  - 1 CONFLICT
  - 1 UNKNOWN_STUDENT
- Records span all 10 course sections with dates from August–October 2025

#### Part 6: Conflicts (1 conflict)
- Creates one conflict record for the CONFLICT validation status row
- Resolution: `USE_IMPORTED` with reason "Imported data overrides manual entry - verified with student"

#### Part 7: Audit Log (20 entries)
- Creates audit entries for SESSION_CREATED and SESSION_UPDATED operations
- Cross-joined with ATT sections to generate up to 20 log entries

#### Part 8: Policy
- Ensures the `minimum_attendance_percentage` policy exists with value 75
- Idempotent via `WHERE NOT EXISTS` check

---

## Index Strategy

### Indexes per Table

#### attendance_sessions (6 indexes)

| Index Name | Columns | Purpose |
|------------|---------|---------|
| idx_sessions_course | course_id | Query sessions by course |
| idx_sessions_section | section_id | Query sessions by section |
| idx_sessions_faculty | faculty_id | Query sessions by faculty |
| idx_sessions_term | academic_term_id | Query sessions by academic term |
| idx_sessions_date | session_date | Query sessions by date range |
| idx_sessions_section_date | section_id, session_date | Composite: find session for a section on a specific date (used in import matching) |

#### attendance_records (4 indexes)

| Index Name | Columns | Purpose |
|------------|---------|---------|
| idx_records_session | session_id | Get all records for a session |
| idx_records_student | student_id | Get all records for a student |
| idx_records_status | status | Filter by attendance status |
| idx_records_student_session | student_id, session_id | Composite: lookup specific student+session (used in batch attendance deduplication) |

#### attendance_imports (2 indexes)

| Index Name | Columns | Purpose |
|------------|---------|---------|
| idx_imports_uploaded_by | uploaded_by | Query imports by uploader |
| idx_imports_status | status | Filter by import status |

#### attendance_import_records (2 indexes)

| Index Name | Columns | Purpose |
|------------|---------|---------|
| idx_import_records_import | import_id | Get all records for an import |
| idx_import_records_validation | validation_status | Filter by validation status (e.g., get all VALID rows) |

#### attendance_conflicts (3 indexes)

| Index Name | Columns | Purpose |
|------------|---------|---------|
| idx_conflicts_import | import_record_id | Get conflicts for an import record |
| idx_conflicts_session | session_id | Get conflicts for a session |
| idx_conflicts_resolution | resolution | Filter by resolution status (e.g., get all PENDING) |

#### attendance_audit_log (4 indexes)

| Index Name | Columns | Purpose |
|------------|---------|---------|
| idx_audit_user | user_id | Query audit logs by user |
| idx_audit_operation | operation | Filter by operation type |
| idx_audit_resource | resource_type, resource_id | Composite: find all logs for a specific resource |
| idx_audit_created | created_at | Range queries on timestamps (date filters) |

### Index Design Rationale

- **Foreign key indexes**: Every FK column is indexed to speed up JOIN operations and cascading deletes
- **Composite indexes**: Designed for the most common query patterns (e.g., `section_id + session_date` for import matching, `student_id + session_id` for batch attendance deduplication)
- **Status indexes**: Enable fast filtered queries on status columns (session status, record status, validation status, resolution status)
- **Audit timestamp index**: Supports date-range queries on the audit log, which is expected to grow unbounded
- **No full-text indexes**: The schema does not use full-text search; all lookups are by structured fields
