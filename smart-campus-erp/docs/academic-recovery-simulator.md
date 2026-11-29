# Academic Recovery Simulator

The student GPA simulator is available from the student dashboard, results, and profile views. It models expected final marks for the student's currently active course registrations and compares up to three temporary scenarios.

## Data and calculation

- The course list is derived from the authenticated student's `ENROLLED` courses in active academic terms.
- Course names and official credit values come from the course registry. The client cannot change credits or add unregistered courses.
- The student enters a hypothetical final percentage from 0 to 100 for every active course. The configured active grading policy maps each mark to a grade, pass status, and grade point.
- Projected SGPA uses the official course credits. Projected CGPA combines the projection with the authoritative published-result totals returned by the existing academic results engine.
- A scenario must include every active course exactly once. Duplicate, missing, out-of-range, or unregistered inputs are rejected.
- Scenario names, entered marks, and comparison results stay in the open simulator session. The service does not create or update exam results, semester GPA records, risk assessments, or transcripts.

## API

### `GET /api/v1/student/cgpa-simulation/options`

Returns the authenticated student's active course registrations with their official credits. Students do not send a `studentId`; the controller derives the student scope from the security context.

### `POST /api/v1/student/cgpa-simulation/simulate`

Request body:

```json
{
  "courses": [
    { "courseCode": "CS301", "expectedMarks": 78.5 },
    { "courseCode": "CS302", "expectedMarks": 84 }
  ]
}
```

The response includes official baseline CGPA and credits, projected SGPA and CGPA, change from baseline, and per-course projected grade, pass status, grade point, and weighted points. A student-supplied `studentId` is checked against the authenticated student's identity and cannot be used to simulate another student's record.

## Current scope

This increment supports score-based semester SGPA/CGPA scenarios. It does not yet simulate component-level assessment targets, attendance projections, backlog clearance, or hypothetical progression/risk categories. Those require separate domain calculations and should reuse their configured institutional rules when added.
