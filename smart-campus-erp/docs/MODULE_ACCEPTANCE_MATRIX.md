# CampusOS module acceptance matrix

Inventory date: 2026-11-18. This is a source/package and page-file inventory, not a claim that each module is production-complete. A module is not accepted until its institution-specific rules, backend authorization, frontend workflow, validation/error handling and role-based PostgreSQL E2E checks pass.

| Requested module | Source evidence found | Current status / missing evidence |
|---|---|---|
| Authentication and identity | `auth`; Login, MFA setup, password change, admin users | Partial; bootstrap and lifecycle acceptance on target host pending. |
| Student information | `student`; Students page and student portal views | Partial; all route/IDOR scopes and complete CRUD E2E unverified. |
| Faculty management | `faculty`; Faculty page | Partial; account/profile assignment and role workflow unverified. |
| Departments | `department`; department hook/domain references | Partial; dedicated end-to-end admin workflow unverified. |
| Programs and courses | `course`, `department`; course-related APIs/UI | Partial; catalog, prerequisites and credit policy require acceptance. |
| Enrollment and registration | `enrollment`, `section` | Partial; registration policy and complete frontend workflow unverified. |
| Academic calendar | `academic` | Partial; calendar UI/workflow and policy configuration unverified. |
| Attendance | `attendance`; Attendance page/hooks | Partial; import and scoped reads have tests; institutional appeals/complete E2E pending. |
| Examination and grading | `exam`; Examinations and Results pages | Partial; marks/import flows are tested; grading policy and role E2E pending. |
| GPA/CGPA | academic result services; student progress/simulator | Partial; calculation unit/integration coverage exists; institution credit/graduation policies pending. |
| Timetable | `timetable`; Timetable page/hooks | Partial; conflict constraints and AI optimizer acceptance/performance unverified. |
| Fees and finance | `finance`; Fees page and finance hooks | Partial; finance test coverage exists; reconciliation, refunds and target authorization review remain. |
| Placement | `placement`; Placement page | Partial; source has domain and UI; full employer/offer workflow acceptance unverified. |
| Career management | placement domain; student career view | Partial; independent career planning workflow not established. |
| Student documents | `document`; Documents page/student documents view | Partial; scope/IDOR tests pass; signature validation, malware scan and audience policy remain. |
| Library | No dedicated backend package or page identified in inventory | Not evidenced; do not present as implemented. |
| Hostel | No dedicated backend package or page identified in inventory | Not evidenced; do not present as implemented. |
| Transport | No dedicated backend package or page identified in inventory | Not evidenced; do not present as implemented. |
| HR/payroll | No dedicated backend package or page identified in inventory | Not evidenced; do not present as implemented. |
| Helpdesk | No dedicated backend package or page identified in inventory | Not evidenced; do not present as implemented. |
| Institutional notifications | `notification`; notification bell | Partial; channel delivery, preferences and E2E evidence pending. |
| Events and alumni | Campus hub page exists; no dedicated event/alumni backend package found | Partial/incomplete; persistent event/alumni workflows not evidenced. |
| Facilities and assets | No dedicated backend package or page identified in inventory | Not evidenced; do not present as implemented. |
| Analytics and reporting | Finance analytics/dashboard services; dashboard pages | Partial; institutional reporting, export correctness and policy validation pending. |
| AI campus assistant | `ai`; Copilot and student AI views | Partial; provider outage handling and grounding have tests; deployment provider/data permissions pending. |
| Academic risk management | `academic.intervention`; predictions and intervention pages | Partial; risk thresholds and human-review policy need institutional sign-off. |
| Administrative knowledge | `knowledge`; Knowledge page | Partial; admin access is restricted; document audience/retention and live pgvector tests pending. |
| Audit and compliance | audit-related entities/services in domain packages; security docs | Partial; immutable audit coverage, retention, export and reviewer workflow unverified. |
| Mobile student/staff portals | responsive React app and student views | Partial; responsive behavior, accessibility and device acceptance tests not run. |

## Acceptance rule

The codebase has broad academic ERP functionality, but no module in this matrix is certified for institutional production use by this repository audit. Evidence gaps and missing modules are tracked in `PRODUCTION_READINESS.md` and `ENGINEERING_TASK_TRACKER.md`.
