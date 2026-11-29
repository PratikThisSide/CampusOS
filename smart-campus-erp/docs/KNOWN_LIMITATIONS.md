# CampusOS known limitations

Assessment date: 2026-11-18

- CampusOS has substantial code for student, faculty, academic, attendance, examination/results, fees, placement, documents, timetable, risk and intervention workflows, but the complete enterprise ERP roadmap is not finished. See `CAMPUSOS_PROJECT_REPORT.md` for the code-level feature inventory and planned areas.
- Student courses and timetable now use scoped backend data for the uniquely active academic term. A full role-by-role and end-to-end acceptance audit of all student workflows is still needed.
- Study-slot suggestions are unavailable until they are computed from real timetable data. Graduation requirement and completion estimates stay unavailable until the institution configures a credit policy.
- The student assistant is deterministic routing plus retrieval, not a general-purpose generative assistant; AI provider availability is not established in the current environment.
- Knowledge-document visibility is not role-scoped by audience. Document endpoints are currently administrator-only and student knowledge retrieval is disabled until audience rules are designed.
- A fresh isolated PostgreSQL 16.15 production-profile Compose install and all 31 clean Flyway migrations have been verified. Existing institutional database upgrade and target-host deployment remain unverified; the default test suite uses H2.
- Local Docker Compose smoke has passed on an isolated volume. Service restart after host reboot, target HTTPS proxy behavior, and host-specific secrets/bootstrap remain unverified.
- Login throttling is held in application memory and is unsuitable for multiple backend replicas without shared state.
- Latest frontend typecheck and lint passed; production build passed before deletion of the now-unused sample-data module. Backend full suite passed 487 tests with 0 failures/errors and 5 optional PostgreSQL skips on 2026-11-18.
- No load test has been run. 200 concurrent users and the 660-user target remain unverified.
- Project-local Git has no remote or initial commit. Do not use the unrelated parent remote.
