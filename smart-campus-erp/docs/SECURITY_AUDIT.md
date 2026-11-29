# CampusOS security audit

Assessment date: 2026-11-18  
Status: **Interim source review; production security is not certified**

## Checks completed

- Latest full backend run: **497 tests, 0 failures, 0 errors, 5 skipped** by optional PostgreSQL-live guards. Frontend typecheck, lint and production build pass.
- Current local stack deliberately uses the `demo-no-auth` profile at loopback-only ports. Frontend returns HTTP 200, placement dashboard returns HTTP 200, and `/api/v1/auth/me` returns HTTP 403. This profile disables authorization on non-auth endpoints; it is **unsafe with real student data or network exposure** and is not production evidence. Standard `prod` profile retains the authenticated filter chain. No-auth startup requires explicit `NO_AUTH_DEMO_ENABLED=true` and fails if `prod` is active. The database is the isolated clean-install PostgreSQL volume, not institutional data.
- Placement dashboard previously contained fixed/fallback values and returned student identifiers. Those values were removed; aggregates now come from repository records and unavailable inputs remain null. Student summary lookup now enforces `AcademicScopeService` access boundaries. Focused service tests verify the empty-data and median/department/tier behavior.

- Full backend clean suite passed: **487 tests, 0 failures, 0 errors, 5 skipped** by default live-PostgreSQL guards. Clean-install migration and four PostgreSQL/pgvector cases passed together with `POSTGRES_LIVE=true` in a prior run; the clean-install test was rerun after configuration changes. Focused origin-filter/login/security tests passed (33 tests). Authorization tests deny faculty access to sensitive finance endpoints, deny students unfiltered institution-wide finance/import and attendance statistics, enforce attendance ownership, scope academic access by faculty course/HOD department and summary aggregates, and reject grade entry for unregistered students.
- Focused tests cover administrator MFA enforcement, student record isolation, results, finance, documents and AI policy boundaries.
- Local smoke check confirmed anonymous access to a student endpoint returns HTTP 401.
- The application has JWT-backed sessions, rotating refresh tokens, HttpOnly cookies, administrator TOTP MFA, password-change controls and origin allowlisting.
- Duplicate hard-coded CORS configuration was removed. A configured pilot origin passed preflight; an unlisted origin was denied.
- Transcript verification codes and content hashes are no longer written to logs.
- Student AI endpoints for ADMIN/PRINCIPAL now require an explicit studentId; omission returns HTTP 400 instead of selecting the first student record. A regression test verifies no assistant call occurs on that path.
- Knowledge document read/search endpoints now require ADMIN; student AI retrieval is disabled while document audience metadata is absent. Focused knowledge/AI/controller tests passed (23 tests); full suite also passed after the change.
- Student attendance calculations no longer infer percentages or session totals from sample defaults; an authenticated dashboard regression test verifies unavailable values remain unavailable. This does not complete the broader student route review.
- Student course and timetable endpoints now use the requesting student's active enrollments and active academic term. Staff preview calls require an explicit studentId instead of defaulting to the first record; the student-course/timetable integration test verifies the omitted-target admin request returns HTTP 400.
- Authorization now denies authenticated `UserDetails` principals that are not linked to a persisted user record instead of treating them as administrator. Existing test fixtures were updated to persist their synthetic admin identity; targeted finance/exam tests passed.
- Fresh isolated PostgreSQL production-profile smoke verified all 31 Flyway migrations and service health. Anonymous student API returned 401. CORS preflight for the configured origin returned 200 and an unlisted origin returned 403.
- The four opt-in PostgreSQL/pgvector tests now pass on an isolated PostgreSQL 16.15 database after fixing their setup to insert the document/chunk they query. One small-fixture vector query took 11 ms; this is not a performance or capacity claim.
- Five origin-filter unit tests cover allowed, rejected, missing-origin, bearer-client and safe-method behavior. Existing login/session tests were updated to send a browser Origin header; the full suite now passes with these changes.
- `npm audit --omit=dev --audit-level=high` returned zero production dependency vulnerabilities. Full npm audit reports 10 high advisories via vulnerable `picomatch@4.0.7` in Vite and typescript-eslint build tooling. The configured registry has no `picomatch@4.0.8`; `npm audit fix --force` proposes downgrading Vite to 6.2.7, so that incompatible downgrade was not applied.
- The old `db/migration` path seeds synthetic rows across academic, finance, placement and policy domains despite demo seeding being disabled. The new default production path, `db/migration-clean`, applies all 31 versions and was verified empty on fresh PostgreSQL 16.15. Existing legacy deployments must set `FLYWAY_LOCATIONS=classpath:db/migration` to retain their original migration history. This configuration has not been validated against a clone of an institutional database; pending old migrations may insert demo rows. No student-level data was exported or modified.
- Runtime demo-user seeding now requires `DEMO_SEED_ENABLED=true` and the explicit `dev` profile; otherwise it fails closed. Synthetic document, attendance, and knowledge-policy seeders require `dev` and the same flag. Two profile guard tests pass. New production installs use the generated clean migration path; existing legacy migration-seeded records remain untouched and their upgrade path is unverified.

## Open findings

### P0 — Knowledge-document audience is not modeled (exposure path contained; feature limited)

The data model does not record an audience or role visibility. As an interim fail-closed control, document list/detail/chunk/search endpoints now require ADMIN, and student AI no longer retrieves from the shared knowledge base. Student policy/syllabus RAG is therefore unavailable until a tested audience policy is implemented. Admin-only content is not audience-scoped; do not place restricted material in this knowledge store without institutional authorization.

### P0 — Legacy Flyway history has no verified clean upgrade path

Versions V2/V3/V4/V6 and later versions contain unconditional inserts in the legacy migration location. New production installs now use generated `db/migration-clean` files; clean install was verified empty through V31. Existing deployments must retain the original migration location and checksums, and review any pending migrations before startup. A sanitized clone of an actual institution database still needs startup/upgrade verification before deployment.

### P0 — Route-by-route object authorization review is incomplete

The project has positive student-isolation and IDOR tests, but those tests do not cover every controller and identifier-based operation. Complete the endpoint inventory for students, faculty, administrators, documents, finance, results, attendance and interventions before production.

The finance audit found authenticated-role leaks in payment listing, receipt retrieval, invoice/assignment detail, scholarships and student finance summaries. These routes now have explicit role restrictions; identifier-based student routes also call student ownership checks. The attendance audit added faculty ownership validation to session status changes and restricted import endpoints to staff roles. The grade-entry audit now checks faculty course and HOD department scope, and refuses marks for students not registered for that exam. Regression coverage passes. Continue verifying linked students' own-record workflows and the route-wide review.

### P1 — CSRF origin defense needs runtime verification through the target proxy

The Spring CSRF token mechanism remains disabled. A dedicated filter now rejects unsafe requests to login/refresh or cookie-authenticated endpoints unless Origin (or Referer fallback) matches the configured exact allowlist; bearer API clients do not depend on browser origin headers. Five filter regression tests and existing login/session tests pass. Verify this behavior through the actual HTTPS proxy and browser before pilot sign-off, and confirm every deployed browser origin is configured exactly.

### P1 — Login throttling is process-local

Counters clear on restart and are not shared by multiple backend replicas. Use a shared atomic limiter before horizontal scaling.

### P1 — Upload and operational controls are not fully audited

Student document uploads now require a `.pdf` name, allowed MIME type and PDF header/EOF signature; three focused tests cover valid, spoofed and truncated payloads. This is basic format validation, not malware scanning or a complete PDF parser. Storage isolation, backup/restore, alerting, incident response and production secret-manager verification remain open.

## Scope and limits

This review checked selected authentication, student-scope, finance, document, AI and configuration code plus the automated test suite. It is not a penetration test, third-party security assessment or proof that every route is safe. No production database or deployment was accessed.
