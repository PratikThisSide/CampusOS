# Attendance API Reference

Base URL: `/api/v1/attendance`

All endpoints require authentication. Timestamps use ISO 8601 format. UUIDs are used for all resource identifiers.

---

## Table of Contents

1. [Sessions](#sessions)
2. [Records](#records)
3. [Student Attendance](#student-attendance)
4. [Summaries](#summaries)
5. [Policy](#policy)
6. [Import](#import)
7. [Conflicts](#conflicts)
8. [Audit](#audit)
9. [Reference Data](#reference-data)

---

## Sessions

### POST /sessions

Create a new attendance session.

**Request Body:**

```json
{
  "courseId": "550e8400-e29b-41d4-a716-446655440000",
  "sectionId": "550e8400-e29b-41d4-a716-446655440001",
  "facultyId": "550e8400-e29b-41d4-a716-446655440002",
  "academicTermId": "550e8400-e29b-41d4-a716-446655440003",
  "sessionDate": "2025-09-15",
  "startTime": "09:00:00",
  "endTime": "10:00:00",
  "topic": "Fundamentals - Part 1"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| courseId | UUID | Yes | Course ID |
| sectionId | UUID | Yes | Section ID |
| facultyId | UUID | Yes | Faculty member ID |
| academicTermId | UUID | Yes | Academic term ID |
| sessionDate | string (date) | Yes | Session date (`YYYY-MM-DD`) |
| startTime | string (time) | No | Start time (`HH:mm:ss`) |
| endTime | string (time) | No | End time (`HH:mm:ss`) |
| topic | string | No | Topic description (max 200 chars) |

**Response:** `200 OK`

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440010",
  "courseId": "550e8400-e29b-41d4-a716-446655440000",
  "courseCode": "CS101",
  "courseName": "Introduction to Computer Science",
  "sectionId": "550e8400-e29b-41d4-a716-446655440001",
  "sectionName": "ATT-A",
  "facultyId": "550e8400-e29b-41d4-a716-446655440002",
  "facultyName": "Dr. Sharma",
  "academicTermId": "550e8400-e29b-41d4-a716-446655440003",
  "termName": "Fall 2025",
  "sessionDate": "2025-09-15",
  "startTime": "09:00:00",
  "endTime": "10:00:00",
  "topic": "Fundamentals - Part 1",
  "status": "SCHEDULED",
  "totalStudents": 0,
  "presentCount": 0,
  "absentCount": 0,
  "excusedCount": 0,
  "createdAt": "2025-09-15T04:30:00Z"
}
```

**Errors:**
- `409 Conflict` — A session already exists for this section on the given date/time

---

### GET /sessions

List attendance sessions with optional filters.

**Query Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| courseId | UUID | No | Filter by course |
| sectionId | UUID | No | Filter by section |
| facultyId | UUID | No | Filter by faculty |
| termId | UUID | No | Filter by academic term |
| dateFrom | string (date) | No | Sessions on or after this date |
| dateTo | string (date) | No | Sessions on or before this date |
| status | string | No | Filter by status (SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED) |
| page | integer | No | Page number (default: 0) |
| size | integer | No | Page size (default: 20) |

**Response:** `200 OK`

```json
{
  "content": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440010",
      "courseId": "550e8400-e29b-41d4-a716-446655440000",
      "courseCode": "CS101",
      "courseName": "Introduction to Computer Science",
      "sectionId": "550e8400-e29b-41d4-a716-446655440001",
      "sectionName": "ATT-A",
      "facultyId": "550e8400-e29b-41d4-a716-446655440002",
      "facultyName": "Dr. Sharma",
      "academicTermId": "550e8400-e29b-41d4-a716-446655440003",
      "termName": "Fall 2025",
      "sessionDate": "2025-09-15",
      "startTime": "09:00:00",
      "endTime": "10:00:00",
      "topic": "Fundamentals - Part 1",
      "status": "COMPLETED",
      "totalStudents": 30,
      "presentCount": 25,
      "absentCount": 4,
      "excusedCount": 1,
      "createdAt": "2025-09-15T04:30:00Z"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 32,
  "totalPages": 2
}
```

---

### GET /sessions/{id}

Get a single attendance session by ID.

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| id | UUID | Session ID |

**Response:** `200 OK` — Same structure as single session in list response.

**Errors:**
- `404 Not Found` — Session not found

---

### PATCH /sessions/{id}/status

Update the status of an attendance session.

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| id | UUID | Session ID |

**Request Body:**

```json
{
  "status": "COMPLETED"
}
```

| Field | Type | Required | Valid Values |
|-------|------|----------|--------------|
| status | string | Yes | SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED |

**Response:** `200 OK` — Updated session DTO.

---

### DELETE /sessions/{id}

Delete an attendance session. Requires admin privileges.

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| id | UUID | Session ID |

**Response:** `204 No Content`

**Errors:**
- `404 Not Found` — Session not found

---

## Records

### GET /sessions/{sessionId}/records

Get attendance records for a session.

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| sessionId | UUID | Session ID |

**Query Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| page | integer | No | Page number (default: 0) |
| size | integer | No | Page size (default: 200) |

**Response:** `200 OK`

```json
{
  "content": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440020",
      "sessionId": "550e8400-e29b-41d4-a716-446655440010",
      "studentId": "550e8400-e29b-41d4-a716-446655440030",
      "enrollmentNo": "STU-0001",
      "studentName": "Aarav Sharma",
      "status": "PRESENT",
      "notes": null,
      "markedBy": "admin",
      "createdAt": "2025-09-15T05:00:00Z"
    },
    {
      "id": "550e8400-e29b-41d4-a716-446655440021",
      "sessionId": "550e8400-e29b-41d4-a716-446655440010",
      "studentId": "550e8400-e29b-41d4-a716-446655440031",
      "enrollmentNo": "STU-0002",
      "studentName": "Diya Patel",
      "status": "ABSENT",
      "notes": "Absent without notice",
      "markedBy": "admin",
      "createdAt": "2025-09-15T05:00:00Z"
    }
  ],
  "page": 0,
  "size": 200,
  "totalElements": 30,
  "totalPages": 1
}
```

---

### POST /sessions/{sessionId}/records

Submit batch attendance for a session. If a record already exists for a student, it is updated. If not, a new record is created.

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| sessionId | UUID | Session ID |

**Request Body:**

```json
{
  "records": [
    {
      "studentId": "550e8400-e29b-41d4-a716-446655440030",
      "status": "PRESENT",
      "notes": null
    },
    {
      "studentId": "550e8400-e29b-41d4-a716-446655440031",
      "status": "ABSENT",
      "notes": "Absent without notice"
    },
    {
      "studentId": "550e8400-e29b-41d4-a716-446655440032",
      "status": "EXCUSED",
      "notes": "Medical leave approved"
    }
  ]
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| records | array | Yes | Array of attendance marks |
| records[].studentId | UUID | Yes | Student ID |
| records[].status | string | Yes | PRESENT, ABSENT, or EXCUSED |
| records[].notes | string | No | Optional notes (max 200 chars) |

**Response:** `200 OK`

---

### PATCH /records/{recordId}

Update a single attendance record.

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| recordId | UUID | Record ID |

**Request Body:**

```json
{
  "status": "EXCUSED",
  "notes": "Medical leave approved"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| status | string | Yes | PRESENT, ABSENT, or EXCUSED |
| notes | string | No | Optional notes |

**Response:** `200 OK`

---

### DELETE /records/{recordId}

Delete a single attendance record. Requires admin privileges.

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| recordId | UUID | Record ID |

**Response:** `204 No Content`

---

## Student Attendance

### GET /student/{studentId}

Get all attendance records for a student (paginated).

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| studentId | UUID | Student ID |

**Query Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| page | integer | No | Page number (default: 0) |
| size | integer | No | Page size (default: 50) |

**Response:** `200 OK` — Paginated list of `AttendanceRecordDTO`.

---

### GET /student/{studentId}/summary

Get attendance summary for a student in a specific academic term.

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| studentId | UUID | Student ID |

**Query Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| termId | UUID | Yes | Academic term ID |

**Response:** `200 OK`

```json
{
  "studentId": "550e8400-e29b-41d4-a716-446655440030",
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

## Summaries

### GET /section/{sectionId}/summary

Get attendance summary for all students in a section for a specific term.

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| sectionId | UUID | Section ID |

**Query Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| termId | UUID | Yes | Academic term ID |

**Response:** `200 OK`

```json
[
  {
    "studentId": "550e8400-e29b-41d4-a716-446655440030",
    "enrollmentNo": "STU-0001",
    "studentName": "Aarav Sharma",
    "departmentName": "Computer Science",
    "totalSessions": 24,
    "presentCount": 20,
    "absentCount": 3,
    "excusedCount": 1,
    "attendancePercentage": 83.33,
    "belowThreshold": false
  },
  {
    "studentId": "550e8400-e29b-41d4-a716-446655440031",
    "enrollmentNo": "STU-0002",
    "studentName": "Diya Patel",
    "departmentName": "Computer Science",
    "totalSessions": 24,
    "presentCount": 18,
    "absentCount": 4,
    "excusedCount": 2,
    "attendancePercentage": 75.0,
    "belowThreshold": false
  }
]
```

---

### GET /course/{courseId}/summary

Get attendance summary for all students enrolled in a course for a specific term.

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| courseId | UUID | Course ID |

**Query Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| termId | UUID | Yes | Academic term ID |

**Response:** `200 OK` — Array of `AttendanceSummaryDTO` (same structure as section summary).

---

## Policy

### GET /policy/threshold

Get the current minimum attendance percentage threshold.

**Response:** `200 OK`

```json
{
  "minimumAttendancePercentage": 75.0
}
```

---

### PUT /policy/threshold

Update the minimum attendance percentage threshold. Requires admin privileges.

**Request Body:**

```json
{
  "policyValue": "80"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| policyValue | string | Yes | New threshold value (as string) |

**Response:** `200 OK`

---

## Import

### POST /import

Upload an attendance file for import. Sends a multipart form with the file and column mapping parameters.

**Content-Type:** `multipart/form-data`

**Form Parameters:**

| Parameter | Type | Required | Default | Description |
|-----------|------|----------|---------|-------------|
| file | file | Yes | — | Excel (.xlsx/.xls) or CSV file |
| enrollmentNoColumn | integer | No | 0 | Column index for enrollment number |
| studentNameColumn | integer | No | 1 | Column index for student name |
| courseCodeColumn | integer | No | 2 | Column index for course code |
| sectionNameColumn | integer | No | 3 | Column index for section name |
| dateColumn | integer | No | 4 | Column index for session date |
| statusColumn | integer | No | 5 | Column index for attendance status |

**Response:** `200 OK`

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440040",
  "filename": "attendance_fall2025_batch1.csv",
  "source": "CSV",
  "uploadedBy": "admin",
  "status": "PREVIEW_READY",
  "totalRows": 50,
  "validRows": 43,
  "invalidRows": 2,
  "duplicateRows": 3,
  "conflictRows": 1,
  "unknownStudents": 1,
  "unknownCourses": 0,
  "errorMessage": null,
  "createdAt": "2025-10-01T08:00:00Z"
}
```

**Import Status Lifecycle:**

```
UPLOADED → PROCESSING → PREVIEW_READY → COMPLETED
                         ↓
                       FAILED
```

---

### GET /import

List all imports (paginated).

**Query Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| status | string | No | Filter by status (UPLOADED, PROCESSING, PREVIEW_READY, COMPLETED, FAILED) |
| page | integer | No | Page number (default: 0) |
| size | integer | No | Page size (default: 20) |

**Response:** `200 OK` — Paginated list of `AttendanceImportDTO`.

---

### GET /import/{id}

Get a single import by ID.

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| id | UUID | Import ID |

**Response:** `200 OK` — Single `AttendanceImportDTO`.

---

### GET /import/{id}/records

Get all records for an import, optionally filtered by validation status.

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| id | UUID | Import ID |

**Query Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| validationStatus | string | No | Filter by status (VALID, INVALID, DUPLICATE, CONFLICT, UNKNOWN_STUDENT, UNKNOWN_COURSE) |

**Response:** `200 OK`

```json
[
  {
    "id": "550e8400-e29b-41d4-a716-446655440050",
    "rowNumber": 1,
    "enrollmentNo": "STU-0001",
    "studentName": "Aarav Sharma",
    "courseCode": "CS101",
    "sectionName": "ATT-A",
    "sessionDate": "2025-08-18",
    "status": "PRESENT",
    "normalizedStatus": "PRESENT",
    "validationStatus": "VALID",
    "validationErrors": null,
    "matchedStudentId": "550e8400-e29b-41d4-a716-446655440030",
    "matchedSessionId": "550e8400-e29b-41d4-a716-446655440010"
  },
  {
    "id": "550e8400-e29b-41d4-a716-446655440051",
    "rowNumber": 13,
    "enrollmentNo": "STU-0001",
    "studentName": "Aarav Sharma",
    "courseCode": "CS101",
    "sectionName": "ATT-A",
    "sessionDate": "2025-08-18",
    "status": "PRESENT",
    "normalizedStatus": "PRESENT",
    "validationStatus": "DUPLICATE",
    "validationErrors": "Record already exists",
    "matchedStudentId": "550e8400-e29b-41d4-a716-446655440030",
    "matchedSessionId": "550e8400-e29b-41d4-a716-446655440010"
  },
  {
    "id": "550e8400-e29b-41d4-a716-446655440052",
    "rowNumber": 15,
    "enrollmentNo": "STU-0014",
    "studentName": "Isha Desai",
    "courseCode": "CS401",
    "sectionName": "ATT-E",
    "sessionDate": "2025-09-05",
    "status": "ABSENT",
    "normalizedStatus": "ABSENT",
    "validationStatus": "CONFLICT",
    "validationErrors": "Status conflict: existing=PRESENT, imported=ABSENT",
    "matchedStudentId": "550e8400-e29b-41d4-a716-446655440044",
    "matchedSessionId": "550e8400-e29b-41d4-a716-446655440015"
  }
]
```

---

### POST /import/{id}/confirm

Confirm an import. Only imports in `PREVIEW_READY` status can be confirmed. Only `VALID` records are committed to `attendance_records`.

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| id | UUID | Import ID |

**Response:** `200 OK` — Updated import DTO with status `COMPLETED`.

**Errors:**
- `404 Not Found` — Import not found
- `409 Conflict` — Import is not in PREVIEW_READY status

---

### GET /import/{id}/conflicts

Get all conflicts for an import.

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| id | UUID | Import ID |

**Response:** `200 OK`

```json
[
  {
    "id": "550e8400-e29b-41d4-a716-446655440060",
    "importRecordId": "550e8400-e29b-41d4-a716-446655440052",
    "existingRecordId": "550e8400-e29b-41d4-a716-446655440025",
    "sessionId": "550e8400-e29b-41d4-a716-446655440015",
    "studentId": "550e8400-e29b-41d4-a716-446655440044",
    "studentName": "Isha Desai",
    "enrollmentNo": "STU-0014",
    "existingStatus": "PRESENT",
    "importedStatus": "ABSENT",
    "resolution": "PENDING",
    "resolvedBy": null,
    "resolvedAt": null,
    "reason": null,
    "createdAt": "2025-10-01T08:00:00Z"
  }
]
```

---

## Conflicts

### POST /conflicts/{id}/resolve

Resolve an attendance conflict.

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| id | UUID | Conflict ID |

**Request Body:**

```json
{
  "resolution": "USE_IMPORTED",
  "reason": "Imported data overrides manual entry - verified with student"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| resolution | string | Yes | `KEEP_EXISTING` or `USE_IMPORTED` |
| reason | string | No | Explanation for the resolution decision |

**Resolution Behavior:**
- `KEEP_EXISTING`: The existing attendance record is unchanged
- `USE_IMPORTED`: The existing attendance record status is updated to the imported status

**Response:** `200 OK`

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440060",
  "importRecordId": "550e8400-e29b-41d4-a716-446655440052",
  "existingRecordId": "550e8400-e29b-41d4-a716-446655440025",
  "sessionId": "550e8400-e29b-41d4-a716-446655440015",
  "studentId": "550e8400-e29b-41d4-a716-446655440044",
  "studentName": "Isha Desai",
  "enrollmentNo": "STU-0014",
  "existingStatus": "PRESENT",
  "importedStatus": "ABSENT",
  "resolution": "USE_IMPORTED",
  "resolvedBy": "admin",
  "resolvedAt": "2025-10-01T09:30:00Z",
  "reason": "Imported data overrides manual entry - verified with student",
  "createdAt": "2025-10-01T08:00:00Z"
}
```

---

## Audit

### GET /audit

Query attendance audit logs with optional filters.

**Query Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| operation | string | No | Filter by operation (SESSION_CREATED, ATTENDANCE_MARKED, etc.) |
| resourceType | string | No | Filter by resource type (SESSION, RECORD, IMPORT, CONFLICT, POLICY) |
| resourceId | UUID | No | Filter by specific resource ID |
| fromDate | string (ISO 8601) | No | Logs created on or after this timestamp |
| toDate | string (ISO 8601) | No | Logs created on or before this timestamp |
| page | integer | No | Page number (default: 0) |
| size | integer | No | Page size (default: 20) |

**Response:** `200 OK` — Paginated list of audit log entries.

---

## Reference Data

These endpoints provide reference data used by the attendance UI for dropdowns and lookups.

### GET /sections

List sections, optionally filtered by course and/or academic term.

**Query Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| courseId | UUID | No | Filter by course |
| academicTermId | UUID | No | Filter by academic term |
| page | integer | No | Page number (default: 0) |
| size | integer | No | Page size (default: 100) |

**Response:** `200 OK`

```json
{
  "content": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440001",
      "courseName": "Introduction to Computer Science",
      "sectionName": "ATT-A",
      "facultyName": "Dr. Sharma",
      "maxCapacity": 60,
      "currentEnrollment": 30,
      "academicTermId": "550e8400-e29b-41d4-a716-446655440003"
    }
  ],
  "page": 0,
  "size": 100,
  "totalElements": 13,
  "totalPages": 1
}
```

---

### GET /academic-terms

List academic terms.

**Query Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| active | boolean | No | Filter active terms only (default: true) |

**Response:** `200 OK`

```json
[
  {
    "id": "550e8400-e29b-41d4-a716-446655440003",
    "termName": "Fall 2025",
    "academicYear": "2025-2026",
    "semesterNumber": 1,
    "startDate": "2025-08-15",
    "endDate": "2025-12-15",
    "active": true
  },
  {
    "id": "550e8400-e29b-41d4-a716-446655440004",
    "termName": "Spring 2026",
    "academicYear": "2025-2026",
    "semesterNumber": 2,
    "startDate": "2026-01-10",
    "endDate": "2026-05-10",
    "active": true
  }
]
```

---

### GET /courses

List courses, optionally filtered by department.

**Query Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| departmentId | UUID | No | Filter by department |
| page | integer | No | Page number (default: 0) |
| size | integer | No | Page size (default: 100) |

**Response:** `200 OK`

```json
{
  "content": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "code": "CS101",
      "name": "Introduction to Computer Science",
      "credits": 3,
      "departmentId": "550e8400-e29b-41d4-a716-446655440050",
      "departmentName": "Computer Science",
      "semester": 1
    }
  ],
  "page": 0,
  "size": 100,
  "totalElements": 10,
  "totalPages": 1
}
```
