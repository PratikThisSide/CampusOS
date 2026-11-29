# Attendance System Documentation

## Overview

The attendance module implements a session-based attendance tracking system for the Smart Campus ERP. It replaces a legacy flat attendance model with a structured domain that ties attendance to discrete teaching sessions, supports batch marking, Excel/CSV import with conflict detection, and a full audit trail.

---

## Table of Contents

1. [Domain Architecture](#domain-architecture)
2. [Session-Based Attendance Model](#session-based-attendance-model)
3. [Batch Attendance Workflow](#batch-attendance-workflow)
4. [Excel/CSV Import Pipeline](#excelcsv-import-pipeline)
5. [Attendance Calculations](#attendance-calculations)
6. [Conflict Resolution](#conflict-resolution)
7. [Audit Trail](#audit-trail)
8. [Authorization Model](#authorization-model)
9. [Performance Strategy](#performance-strategy)
10. [Frontend Architecture](#frontend-architecture)
11. [Database Schema](#database-schema)
12. [API Endpoints Summary](#api-endpoints-summary)

---

## Domain Architecture

The attendance domain consists of six core concepts and one policy table:

```
AttendanceSession ──1:N──▶ AttendanceRecord (per student)
       │
       ▼
AttendanceImport ──1:N──▶ AttendanceImportRecord ──1:N──▶ AttendanceConflict
       │                                                     │
       ▼                                                     ▼
AttendanceAuditLog (every mutation)               AttendanceAuditLog

InstitutionalPolicy (minimum_attendance_percentage)
```

### Core Entities

| Entity | Purpose |
|--------|---------|
| `AttendanceSession` | A single teaching session (class) tied to a course, section, faculty, and academic term |
| `AttendanceRecord` | An individual student's attendance status for a session (PRESENT, ABSENT, EXCUSED) |
| `AttendanceImport` | A batch import job tracking file upload, parsing, validation, and confirmation |
| `AttendanceImportRecord` | Each row from an imported file, with validation status and matched entities |
| `AttendanceConflict` | Created when an imported record conflicts with an existing attendance record |
| `AttendanceAuditLog` | Immutable log of every mutation in the attendance domain |
| `InstitutionalPolicy` | Key-value store for institutional policies (e.g., minimum attendance percentage) |

---

## Session-Based Attendance Model

### Why Sessions Replace Flat Attendance

The legacy `attendance` table was a flat structure that stored attendance records without contextual metadata. The session-based model provides:

- **Temporal context**: Each session has a date, start time, end time, and topic
- **Structural context**: Sessions are linked to courses, sections, faculty, and academic terms
- **Uniqueness guarantee**: The unique constraint `(section_id, academic_term_id, session_date, start_time)` prevents duplicate sessions
- **Status lifecycle**: Sessions progress through `SCHEDULED` → `IN_PROGRESS` → `COMPLETED` (or `CANCELLED`)
- **Auditability**: Every session creation, update, and deletion is logged

### Session Lifecycle

```
SCHEDULED ──▶ IN_PROGRESS ──▶ COMPLETED
    │
    ▼
 CANCELLED
```

### Session Properties

| Property | Type | Description |
|----------|------|-------------|
| `id` | UUID | Primary key |
| `course_id` | UUID → courses | The course being taught |
| `section_id` | UUID → sections | The specific section |
| `faculty_id` | UUID → faculty | The faculty member conducting the session |
| `academic_term_id` | UUID → academic_terms | The academic term |
| `session_date` | DATE | Date of the session |
| `start_time` | TIME | Session start time (optional) |
| `end_time` | TIME | Session end time (optional) |
| `topic` | VARCHAR(200) | Topic covered in the session (optional) |
| `status` | VARCHAR(20) | SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED |
| `created_by` | UUID → users | User who created the session |

---

## Batch Attendance Workflow

Batch attendance allows faculty to mark attendance for an entire section in a single API call rather than recording students one-by-one.

### Flow

1. Faculty selects a session (or creates one)
2. Frontend loads enrolled students for the session's section
3. Faculty marks each student as PRESENT, ABSENT, or EXCUSED (with optional notes)
4. Frontend sends a `BatchAttendanceRequest` with all marks
5. Backend processes each mark:
   - If a record already exists for that student+session, it **updates** the existing record
   - If no record exists, it **creates** a new record
6. Each mutation (create or status change) is logged to the audit trail

### Request Structure

```json
{
  "records": [
    { "studentId": "uuid", "status": "PRESENT", "notes": null },
    { "studentId": "uuid", "status": "ABSENT", "notes": "Absent without notice" },
    { "studentId": "uuid", "status": "EXCUSED", "notes": "Medical leave approved" }
  ]
}
```

### Idempotency

The unique constraint `uq_record_per_session (session_id, student_id)` ensures that submitting batch attendance for the same student+session combination will update rather than duplicate records.

---

## Excel/CSV Import Pipeline

The import system processes attendance data uploaded from Excel (.xlsx) or CSV files through an 8-stage pipeline.

### Pipeline Stages

```
Upload → Parse → Validate → Normalize → Match → Deduplicate → Conflict Detection → Preview → Confirm
```

#### Stage 1: Upload
- User uploads a file via `POST /api/v1/attendance/import`
- Column mapping is provided as form parameters (which column index maps to enrollment number, student name, course code, section name, date, status)
- An `AttendanceImport` record is created with status `UPLOADED`

#### Stage 2: Parse
- Status changes to `PROCESSING`
- Excel files: parsed using Apache POI (`XSSFWorkbook`), skipping the header row
- CSV files: parsed line-by-line with quoted-field support
- Each row becomes a `String[]` array

#### Stage 3: Validate
Each row is processed by `processRow()` which performs:
1. **Field extraction**: Enrollment number, student name, course code, section name, date, and status are extracted using the column mapping
2. **Date parsing**: Session date is parsed with `yyyy-MM-dd` format; invalid dates mark the row as `INVALID`
3. **Status normalization**: Raw status strings are normalized to `PRESENT`, `ABSENT`, or `EXCUSED`

#### Stage 4: Normalize
Status values are mapped from multiple accepted formats:

| Normalized | Accepted Inputs |
|------------|----------------|
| PRESENT | PRESENT, P, YES, Y, 1, TRUE, ATTENDED |
| ABSENT | ABSENT, A, NO, N, 0, FALSE, MISSING |
| EXCUSED | EXCUSED, E, LATE, L |

#### Stage 5: Match
- **Student matching**: Enrollment number is looked up in the `students` table
  - No match → `UNKNOWN_STUDENT`
- **Session matching**: Session is looked up by section ID and session date
  - No match → `INVALID` with error message

#### Stage 6: Deduplicate
- If a record already exists for the matched student+session with the **same** status → `DUPLICATE`

#### Stage 7: Conflict Detection
- If a record already exists for the matched student+session with a **different** status → `CONFLICT`
- An `AttendanceConflict` record is created capturing both the existing and imported statuses

#### Stage 8: Preview → Confirm
- Import status becomes `PREVIEW_READY` with row counts (valid, invalid, duplicate, conflict, unknown_student, unknown_course)
- User reviews the preview via `GET /api/v1/attendance/import/{id}/records`
- User resolves conflicts individually via `POST /api/v1/attendance/conflicts/{id}/resolve`
- User confirms the import via `POST /api/v1/attendance/import/{id}/confirm`
- Only `VALID` rows are committed to `attendance_records`

### Import Record Validation Statuses

| Status | Meaning |
|--------|---------|
| `PENDING` | Not yet processed |
| `VALID` | All checks passed; ready for import |
| `INVALID` | Date, status, or required field is malformed |
| `DUPLICATE` | Record already exists with same status |
| `CONFLICT` | Record exists with different status; requires resolution |
| `UNKNOWN_STUDENT` | Enrollment number not found in system |
| `UNKNOWN_COURSE` | Course code not found in system |

---

## Attendance Calculations

### Attendance Percentage

```
attendance_percentage = (present_count / total_sessions) * 100
```

Where:
- `total_sessions = present + absent + excused`
- `present_count` = number of PRESENT records
- EXCUSED records count toward total sessions but do not count as present

### Below-Threshold Flag

```
belowThreshold = (attendance_percentage < minimum_attendance_percentage)
```

The minimum attendance percentage is stored in `institutional_policies` with key `minimum_attendance_percentage` (default: 75%).

### Summary DTO Structure

```json
{
  "studentId": "uuid",
  "enrollmentNo": "STU-0001",
  "studentName": "Aarav Sharma",
  "departmentName": "Computer Science",
  "totalSessions": 24,
  "presentCount": 20,
  "absentCount": 3,
  "excusedCount": 1,
  "attendancePercentage": 83.33,
  "belowThreshold": false
}
```

---

## Conflict Resolution

When an imported record conflicts with an existing attendance record, a conflict is created and must be resolved before the import can be confirmed.

### Resolution Strategies

| Resolution | Behavior |
|------------|----------|
| `KEEP_EXISTING` | The existing attendance record is unchanged; the imported value is discarded |
| `USE_IMPORTED` | The existing attendance record is updated to the imported status |
| `PENDING` | Default state; conflict is unresolved |

### Resolution Flow

1. User views conflicts via `GET /api/v1/attendance/import/{importId}/conflicts`
2. User resolves each conflict via `POST /api/v1/attendance/conflicts/{conflictId}/resolve`
3. If resolution is `USE_IMPORTED`:
   - The existing `attendance_records` row status is updated to the imported status
4. An audit log entry is created for each resolution
5. Once all conflicts are resolved, the user can confirm the import

### Request Structure

```json
{
  "resolution": "USE_IMPORTED",
  "reason": "Imported data overrides manual entry - verified with student"
}
```

---

## Audit Trail

Every mutation in the attendance domain is logged to the `attendance_audit_log` table. The audit trail is append-only and immutable.

### Logged Operations

| Operation | Resource Type | Trigger |
|-----------|---------------|---------|
| `SESSION_CREATED` | SESSION | New session created |
| `SESSION_UPDATED` | SESSION | Session status changed |
| `SESSION_DELETED` | SESSION | Session deleted |
| `ATTENDANCE_MARKED` | RECORD | New attendance record created (batch or import) |
| `ATTENDANCE_MODIFIED` | RECORD | Existing attendance record status changed |
| `ATTENDANCE_DELETED` | RECORD | Attendance record deleted |
| `IMPORT_CREATED` | IMPORT | File import uploaded and processed |
| `IMPORT_CONFIRMED` | IMPORT | Import confirmed; valid records committed |
| `IMPORT_FAILED` | IMPORT | Import processing failed |
| `CONFLICT_RESOLVED` | CONFLICT | Conflict resolution applied |
| `SESSION_UPDATED` | POLICY | Attendance threshold policy updated |

### Audit Log Structure

Each audit entry captures:
- `user_id`: Who performed the action
- `operation`: What was done
- `resource_type`: What kind of resource was affected
- `resource_id`: Which specific resource was affected
- `before_state`: JSON snapshot of state before mutation (nullable)
- `after_state`: JSON snapshot of state after mutation (nullable)
- `created_at`: Timestamp of the mutation

### Querying Audit Logs

Audit logs can be queried with filters via `GET /api/v1/attendance/audit`:
- Filter by operation type
- Filter by resource type
- Filter by specific resource ID
- Filter by date range (from/to)

---

## Authorization Model

Authorization is enforced via `AuthorizationService` methods called at the beginning of each service method.

### Permission Checks

| Operation | Authorization Check | Description |
|-----------|---------------------|-------------|
| Create session | `checkCreateAttendanceSession()` | Faculty/admin can create sessions |
| Update session | `checkUpdateAttendanceSession()` | Faculty/admin can update session status |
| Delete session | `checkDeleteAttendanceSession()` | Admin can delete sessions |
| Mark attendance | `checkMarkAttendance()` | Faculty can mark attendance for their sections |
| Update record | `checkUpdateAttendanceRecord()` | Faculty can update individual records |
| Delete record | `checkDeleteAttendanceRecord()` | Admin can delete records |
| Access student attendance | `checkStudentAttendanceAccess(studentId)` | Students can view own; faculty/admin can view any |
| Import attendance | `checkImportAttendance()` | Admin/faculty with import permission |
| Confirm import | `checkConfirmImport()` | Admin can confirm imports |
| Resolve conflict | `checkResolveConflict()` | Admin/faculty can resolve conflicts |
| Update policy | `checkUpdatePolicy()` | Admin only |

### Who Can Do What

| Role | Create Sessions | Mark Attendance | Import Files | Resolve Conflicts | Update Policy |
|------|----------------|-----------------|-------------|-------------------|---------------|
| Admin | Yes | Yes | Yes | Yes | Yes |
| Faculty | Yes (own sections) | Yes (own sections) | Yes | Yes | No |
| Student | No | No | No | No | No (view only) |

---

## Performance Strategy

### Batch API

The `submitBatchAttendance` endpoint accepts an array of attendance marks in a single request, reducing the number of round-trips between frontend and backend. This is critical for fast attendance marking where a section may have 30-60 students.

### Debounced Search

Frontend search inputs for students, courses, and sections use debounced API calls to avoid excessive requests during typing.

### Memoization

The frontend `AttendanceApi` class centralizes all API calls, enabling:
- Shared request/response patterns
- Consistent error handling
- Single source of truth for endpoint URLs

### Indexed Queries

Database indexes are strategically placed on:
- Foreign keys (`session_id`, `student_id`, `course_id`, `section_id`, `faculty_id`, `academic_term_id`)
- Composite indexes for common query patterns (`student_id, session_id` for lookups; `section_id, session_date` for session queries)
- Status columns for filtered queries
- Timestamp columns for audit log range queries

---

## Frontend Architecture

### TypeScript Types (`src/types/attendance.ts`)

Core type definitions mirror the backend DTOs:
- `AttendanceSession`: Full session data with course/section/faculty/term details and attendance counts
- `AttendanceRecord`: Individual student record with status and notes
- `AttendanceSummary`: Student attendance summary with percentage and threshold flag
- `AttendanceImport`: Import job with row count breakdowns
- `AttendanceImportRecord`: Individual row from an import with validation status
- `AttendanceConflict`: Conflict between existing and imported records
- `AttendanceMark`: Input type for batch attendance submission

### API Client (`src/api/attendance.ts`)

The `AttendanceApi` class provides typed methods for all endpoints:
- Session CRUD with filtered listing
- Record retrieval and batch submission
- Student attendance and summary queries
- Section and course summary aggregation
- Policy threshold management
- Import upload (multipart/form-data), listing, record retrieval, confirmation
- Conflict resolution
- Reference data (sections, terms, courses)

### Import Wizard UI

The import wizard guides users through:
1. **File selection**: Upload Excel or CSV file
2. **Column mapping**: Map file columns to system fields (enrollment number, student name, course code, section name, date, status)
3. **Preview**: View parsed rows with validation status indicators
4. **Conflict resolution**: Resolve any detected conflicts before confirmation
5. **Confirm**: Commit valid records to the database

---

## Database Schema

### Table: `attendance_sessions`

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | UUID | PRIMARY KEY, DEFAULT gen_random_uuid() | Session identifier |
| `course_id` | UUID | NOT NULL, FK → courses(id) | Course |
| `section_id` | UUID | NOT NULL, FK → sections(id) | Section |
| `faculty_id` | UUID | NOT NULL, FK → faculty(id) | Faculty member |
| `academic_term_id` | UUID | NOT NULL, FK → academic_terms(id) | Academic term |
| `session_date` | DATE | NOT NULL | Date of session |
| `start_time` | TIME | | Session start time |
| `end_time` | TIME | | Session end time |
| `topic` | VARCHAR(200) | | Topic covered |
| `status` | VARCHAR(20) | NOT NULL, DEFAULT 'SCHEDULED' | SCHEDULED/IN_PROGRESS/COMPLETED/CANCELLED |
| `created_by` | UUID | FK → users(id) | Created by user |
| `created_at` | TIMESTAMPTZ | NOT NULL, DEFAULT now() | Creation timestamp |
| `updated_at` | TIMESTAMPTZ | NOT NULL, DEFAULT now() | Last update timestamp |

**Unique constraint:** `(section_id, academic_term_id, session_date, start_time)`

**Indexes:** course_id, section_id, faculty_id, academic_term_id, session_date, (section_id, session_date)

### Table: `attendance_records`

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | UUID | PRIMARY KEY, DEFAULT gen_random_uuid() | Record identifier |
| `session_id` | UUID | NOT NULL, FK → attendance_sessions(id) ON DELETE CASCADE | Session |
| `student_id` | UUID | NOT NULL, FK → students(id) | Student |
| `status` | VARCHAR(10) | NOT NULL | PRESENT/ABSENT/EXCUSED |
| `marked_by` | UUID | FK → users(id) | Who marked attendance |
| `notes` | VARCHAR(200) | | Optional notes |
| `created_at` | TIMESTAMPTZ | NOT NULL, DEFAULT now() | Creation timestamp |
| `updated_at` | TIMESTAMPTZ | NOT NULL, DEFAULT now() | Last update timestamp |

**Unique constraint:** `(session_id, student_id)`

**Indexes:** session_id, student_id, status, (student_id, session_id)

### Table: `attendance_imports`

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | UUID | PRIMARY KEY, DEFAULT gen_random_uuid() | Import identifier |
| `filename` | VARCHAR(255) | NOT NULL | Original filename |
| `source` | VARCHAR(20) | NOT NULL | MANUAL/EXCEL/CSV/GOOGLE_SHEETS |
| `uploaded_by` | UUID | NOT NULL, FK → users(id) | Uploader |
| `status` | VARCHAR(20) | NOT NULL, DEFAULT 'UPLOADED' | Import status |
| `total_rows` | INTEGER | DEFAULT 0 | Total rows in file |
| `valid_rows` | INTEGER | DEFAULT 0 | Rows that passed validation |
| `invalid_rows` | INTEGER | DEFAULT 0 | Rows with errors |
| `duplicate_rows` | INTEGER | DEFAULT 0 | Duplicate records |
| `conflict_rows` | INTEGER | DEFAULT 0 | Conflicting records |
| `unknown_students` | INTEGER | DEFAULT 0 | Unmatched enrollment numbers |
| `unknown_courses` | INTEGER | DEFAULT 0 | Unmatched course codes |
| `error_message` | TEXT | | Error details if FAILED |
| `created_at` | TIMESTAMPTZ | NOT NULL, DEFAULT now() | Creation timestamp |
| `updated_at` | TIMESTAMPTZ | NOT NULL, DEFAULT now() | Last update timestamp |

**Indexes:** uploaded_by, status

### Table: `attendance_import_records`

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | UUID | PRIMARY KEY, DEFAULT gen_random_uuid() | Record identifier |
| `import_id` | UUID | NOT NULL, FK → attendance_imports(id) ON DELETE CASCADE | Parent import |
| `row_number` | INTEGER | NOT NULL | Row number in source file |
| `enrollment_no` | VARCHAR(20) | | Student enrollment number |
| `student_name` | VARCHAR(100) | | Student name from file |
| `course_code` | VARCHAR(15) | | Course code from file |
| `section_name` | VARCHAR(10) | | Section name from file |
| `session_date` | DATE | | Session date from file |
| `status` | VARCHAR(10) | | Raw status from file |
| `normalized_status` | VARCHAR(10) | | Status after normalization |
| `matched_student_id` | UUID | FK → students(id) | Matched student |
| `matched_session_id` | UUID | FK → attendance_sessions(id) | Matched session |
| `validation_status` | VARCHAR(20) | NOT NULL, DEFAULT 'PENDING' | Validation result |
| `validation_errors` | TEXT | | Error details |
| `created_at` | TIMESTAMPTZ | NOT NULL, DEFAULT now() | Creation timestamp |

**Indexes:** import_id, validation_status

### Table: `attendance_conflicts`

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | UUID | PRIMARY KEY, DEFAULT gen_random_uuid() | Conflict identifier |
| `import_record_id` | UUID | NOT NULL, FK → attendance_import_records(id) | Source import record |
| `existing_record_id` | UUID | FK → attendance_records(id) | Existing record in conflict |
| `session_id` | UUID | NOT NULL, FK → attendance_sessions(id) | Session |
| `student_id` | UUID | NOT NULL, FK → students(id) | Student |
| `existing_status` | VARCHAR(10) | NOT NULL | Current status in DB |
| `imported_status` | VARCHAR(10) | NOT NULL | Status from import file |
| `resolution` | VARCHAR(20) | | KEEP_EXISTING/USE_IMPORTED/PENDING |
| `resolved_by` | UUID | FK → users(id) | Who resolved |
| `resolved_at` | TIMESTAMPTZ | | Resolution timestamp |
| `reason` | VARCHAR(200) | | Resolution reason |
| `created_at` | TIMESTAMPTZ | NOT NULL, DEFAULT now() | Creation timestamp |

**Indexes:** import_record_id, session_id, resolution

### Table: `attendance_audit_log`

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | UUID | PRIMARY KEY, DEFAULT gen_random_uuid() | Log identifier |
| `user_id` | UUID | FK → users(id) | User who performed action |
| `operation` | VARCHAR(30) | NOT NULL | Operation type |
| `resource_type` | VARCHAR(30) | NOT NULL | Resource type |
| `resource_id` | UUID | NOT NULL | Affected resource |
| `before_state` | JSONB | | State before mutation |
| `after_state` | JSONB | | State after mutation |
| `details` | VARCHAR(500) | | Human-readable details |
| `created_at` | TIMESTAMPTZ | NOT NULL, DEFAULT now() | Mutation timestamp |

**Indexes:** user_id, operation, (resource_type, resource_id), created_at

### Table: `institutional_policies`

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | UUID | PRIMARY KEY, DEFAULT gen_random_uuid() | Policy identifier |
| `policy_key` | VARCHAR(50) | NOT NULL, UNIQUE | Policy key |
| `policy_value` | VARCHAR(200) | NOT NULL | Policy value |
| `description` | VARCHAR(200) | | Human-readable description |
| `updated_by` | UUID | FK → users(id) | Last updated by |
| `created_at` | TIMESTAMPTZ | NOT NULL, DEFAULT now() | Creation timestamp |
| `updated_at` | TIMESTAMPTZ | NOT NULL, DEFAULT now() | Last update timestamp |

---

## API Endpoints Summary

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/api/v1/attendance/sessions` | Create attendance session |
| `GET` | `/api/v1/attendance/sessions` | List sessions (filtered, paginated) |
| `GET` | `/api/v1/attendance/sessions/{id}` | Get session by ID |
| `PATCH` | `/api/v1/attendance/sessions/{id}/status` | Update session status |
| `DELETE` | `/api/v1/attendance/sessions/{id}` | Delete session |
| `GET` | `/api/v1/attendance/sessions/{sessionId}/records` | Get session records (paginated) |
| `POST` | `/api/v1/attendance/sessions/{sessionId}/records` | Submit batch attendance |
| `PATCH` | `/api/v1/attendance/records/{recordId}` | Update single record |
| `DELETE` | `/api/v1/attendance/records/{recordId}` | Delete single record |
| `GET` | `/api/v1/attendance/student/{studentId}` | Get student attendance (paginated) |
| `GET` | `/api/v1/attendance/student/{studentId}/summary` | Get student summary for term |
| `GET` | `/api/v1/attendance/section/{sectionId}/summary` | Get section summary for term |
| `GET` | `/api/v1/attendance/course/{courseId}/summary` | Get course summary for term |
| `GET` | `/api/v1/attendance/policy/threshold` | Get minimum attendance threshold |
| `PUT` | `/api/v1/attendance/policy/threshold` | Update minimum attendance threshold |
| `POST` | `/api/v1/attendance/import` | Upload import file |
| `GET` | `/api/v1/attendance/import` | List imports (paginated) |
| `GET` | `/api/v1/attendance/import/{id}` | Get import by ID |
| `GET` | `/api/v1/attendance/import/{id}/records` | Get import records |
| `POST` | `/api/v1/attendance/import/{id}/confirm` | Confirm import |
| `GET` | `/api/v1/attendance/import/{id}/conflicts` | Get import conflicts |
| `POST` | `/api/v1/attendance/conflicts/{id}/resolve` | Resolve conflict |
| `GET` | `/api/v1/attendance/audit` | Query audit logs |
