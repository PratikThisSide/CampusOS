# CampusOS production readiness report

Assessment updated: 2026-11-19 (Asia/Kolkata)  
Decision: **Not production ready. Suitable only for a supervised, isolated demonstration after target environment smoke checks.**

## Latest verification — 2026-11-19 00:24 Asia/Kolkata

The Gemini provider/configuration migration and demo-banner removal are in the working tree. The backend is configured for Gemini chat (`gemini-3.5-flash-lite`) and Gemini Embedding 2 (`gemini-embedding-2`, 768 dimensions), with API credentials injected only into the backend. Ollama source/configuration references are absent in the audited source and deployment paths. Existing embeddings from a different provider/model are excluded from retrieval and need re-embedding. `GEMINI_SETUP.md` documents environment setup and data handling.

Verification: full backend `mvn -B test` passed **501 tests, 0 failures/errors, 5 optional PostgreSQL skips**. Frontend typecheck, lint, and production build passed. Banner string and `VITE_DEMO_MODE` toggle are absent from source, generated `dist`, and frontend/Docker configuration. The live Gemini API was not called: the key shared in chat should be revoked and replaced first. Authenticated token streaming has not been implemented. Therefore AI provider acceptance remains partial, and the project remains **not production ready** pending live provider verification, streaming decision/implementation, PostgreSQL/Docker checks, TLS, recovery, performance and institutional acceptance.

## Initial AI availability diagnosis — 2026-11-19 (superseded by local verification below)

The initial backend process had no `GEMINI_API_KEY`, so Gemini requests could not authenticate. The Docker Compose default had AI disabled; it now defaults to enabled. The local runner and key configuration were added. `AiChatTests` passed (11/11) with improved missing-key/disabled-provider feedback. The subsequent real Gemini and authenticated chat checks are recorded below.

## Gemini local verification — 2026-11-19

The provided key is stored only in the ignored `.env.demo` file and is not tracked by Git. Google model access and a minimal generation request both returned HTTP 200. After restarting the local `dev` backend via `run-gemini-local.ps1`, authenticated system status reported Gemini available and an authenticated Copilot chat returned `metadata.success=true` using `gemini-3.5-flash-lite` (3,089 ms). Backend health is UP and the frontend returns HTTP 200. This confirms local AI operation; it does not verify Docker/PostgreSQL deployment or production readiness. Since the key has been pasted in chat, rotate it after this demo and replace the local ignored value.

The screenshot's remaining unavailable state was caused by `.env.development` pointing at an Apache listener on port 8080, while CampusOS Spring Boot ran on 18080. Changed the frontend API base to same-origin `/api/v1` so Vite's existing proxy reaches Spring Boot, then restarted Vite. Authenticated status and chat calls made through `http://127.0.0.1:15191` now both succeed; Gemini chat returned success in 1,336 ms.

## Latest change evidence — 2026-11-18 23:00 Asia/Kolkata

For the presentation-focused attendance update, `mvn -B test` passed **501 tests with 0 failures/errors and 5 optional PostgreSQL skips**. The demo seeder's 2 tests cover reproducible attendance history and idempotence. Focused role/security regression coverage passed. `npm run typecheck`, `npm run lint`, and `npm run build` all passed. The skipped PostgreSQL tests need a running PostgreSQL/Docker engine.

Docker Engine is unavailable in this workstation. A local fallback is now running: frontend `127.0.0.1:15191` and backend `127.0.0.1:18080` bound to loopback, with auth enabled and synthetic-only `dev` seed data in ephemeral H2. The frontend and health endpoints return HTTP 200/UP; admin sign-in and dashboard API were verified (47 sessions, 705 attendance records). MFA is disabled only for this loopback `dev` process; production configuration is unchanged. The authenticated Compose/PostgreSQL demo and full browser workflow remain unverified. `.env.demo` stays ignored by Git. The supplied historical student PDF is not imported; a real roster importer and row-level validation totals are not yet implemented. This update supersedes older references below to the then-running `demo-no-auth` stack; those were historical observations.

This report records evidence observed in the current checkout. A running container or a green build does not establish institutional readiness.

## Acceptance gate status

**0 of 12 gates are fully passed for production. Two gates have substantial local evidence but still have outstanding production or institutional acceptance requirements:** clean PostgreSQL installation/migrations (Gate 2) and one isolated backup/restore exercise (Gate 9). The remaining gates are incomplete or not demonstrated; local test results do not substitute for institutional end-to-end workflows, host/TLS validation, a route-wide authorization audit, measured load testing, or institutional approval. The no-login demonstration profile is not acceptable for production.

## Verified evidence

- **Latest verification (2026-11-18):** `mvn -B test` passed **497 tests, 0 failures/errors, 5 skipped** (optional live-PostgreSQL guards). Frontend typecheck, lint and production build pass. The current local Compose demo is healthy on loopback: UI HTTP 200, backend health `UP`, placement dashboard HTTP 200, `/api/v1/auth/me` HTTP 403. Its `demo-no-auth` profile disables access control for non-auth routes and is suitable only for an empty local demonstration. Do not deploy it or connect real student data. Production authentication remains enabled in the separate `prod` profile.
- Placement analytics no longer invents denominator counts, CTCs, tier results, readiness scores, department placement figures or AI claims. Missing metrics are represented as unavailable; dashboard student identities are not populated. Individual staff placement summary lookups now enforce faculty-course/HOD-department student scope. Focused placement tests passed (2) and frontend compilation/checks passed.

- Local Docker Desktop Linux engine is running (Engine 29.7.2). A fresh `prod` profile Compose stack using `db/migration-clean` applied all 31 migrations to PostgreSQL 16.15; PostgreSQL, backend and frontend are healthy. Latest smoke returned frontend HTTP 200, backend health HTTP 200, anonymous student API HTTP 401 and unlisted login Origin HTTP 403. Earlier checks returned allowed-origin CORS HTTP 200, unlisted-origin CORS HTTP 403, and cookie mutation HTTP 403 for unlisted/missing Origin. Docker service startup after reboot is unverified.
- Fresh isolated PostgreSQL 16.15 clean-install path applied all 31 migrations through V31 (~3.6 seconds in the latest opt-in integration test). The clean production stack inventory contained 31 Flyway history rows and zero rows across business tables.
- **Legacy migration finding:** a separate database created with the original `db/migration` location contains synthetic records despite `DEMO_SEED_ENABLED=false`. Its inventory found 510 students, 52 faculty, 7 departments, 52 courses, 3 terms, 59 sections, 2,115 enrollments, 4 user accounts, 113 attendance sessions, 5,584 attendance records, 1 attendance import/50 rows, 12 classrooms, 35 time slots, 20 timetable entries, 6 exams, 100 registrations, 50 results, 25 semester GPA rows, 11 grading policies, 4 fee structures, 4 student fee assignments, 4 invoices, 2 payments/receipts, 1 scholarship, 6 companies, 5 drives, 3 applications/skill profiles, 1 offer, 61 faculty-course assignments, 1 student document, 1 knowledge document/chunk, 15 assessment components, 5 schemes, and AI/risk/escalation policies. No student names or records were exported or changed. The `FLYWAY_LOCATIONS` override lets legacy deployments retain original migration checksums. No clone of an actual institutional database has been upgraded; pending old migrations may still insert demo data.
- **Seed controls:** runtime demo-user seeding requires both `DEMO_SEED_ENABLED=true` and the explicit `dev` profile; enabling it elsewhere fails closed. Demo document, attendance and knowledge seeders require the same flag and dev profile. Default Compose selects `prod` and disables demo seeding. Two profile-guard tests pass. The generated clean migration set preserves DDL while removing data mutations; generator consistency check passes for all 31 versions.
- `pg_dump` followed by restore to a separate isolated database succeeded; restored DB had 31 migrations and matching synthetic-data counts. This verifies one local mechanics exercise, not a scheduled or offsite recovery plan.
- Backend latest full clean run: **497 tests, 0 failures, 0 errors, 5 skipped** by optional live-PostgreSQL guards. Five opt-in live PostgreSQL tests passed together in a prior run (clean-install migration plus four pgvector/RAG cases). The clean-install test applied all 31 migrations in 4.8 seconds in its latest run and verified no business rows. Authorization regression tests verify finance role denials, student denial for institution-wide payment/import listings, faculty ownership of attendance sessions, course/department-scoped academic operations, faculty transcript restrictions, exam registration validation for grade entry, HOD aggregate isolation, and student denial of institution-wide attendance statistics.
- `npm ci` completed from the updated lockfile. Frontend TypeScript check and production Vite build passed (2,719 modules); ESLint completed with 0 errors and 0 warnings. The latest UI updates also passed typecheck and lint. `npm audit --omit=dev` found zero production dependency vulnerabilities. The full development/build audit reports 10 high advisories, all routed through `picomatch` 4.0.7; the registry has no patched release (4.0.7 is currently the latest). npm suggests downgrading ESLint/Vite toolchain packages to resolve this advisory, which was rejected because it produces an incompatible/outdated toolchain. Current versions (ESLint 10.15.0, typescript-eslint 8.73.0, Vite 6.4.6) pass frontend typecheck, lint, and production build.
- Student summary aggregates now apply faculty/HOD student scopes, and the fabricated placement-readiness figure was removed from the summary contract. The Predictions/Anomalies pages no longer show hard-coded analytics; unused sample data was removed. Campus Hub no longer renders disconnected fake external-portal links or dead buttons.
- The updated Compose configuration defaults to `SPRING_PROFILES_ACTIVE=prod`, disables demo seeders, forwards CORS/MFA settings and includes a frontend health check. Rebuilding backend from repository defaults yielded a healthy isolated stack. A reused audit volume failed on restart because PostgreSQL's stored init-time password differed from the then-current local `.env`; it was left intact. A new isolated volume was used instead.
- First-admin bootstrap was exercised against a separate isolated PostgreSQL database: it created one enabled admin with forced password change, and a second invocation against a DB with an enabled admin was refused. The generated temporary credential was not retained or displayed in the report.

## Gate status

| Gate | Status | Evidence or remaining requirement |
|---|---|---|
| 1 Architecture | Partial | Existing layered Spring Boot/React architecture and 67 JPA repositories; module boundaries and complete architecture docs not independently verified. |
| 2 Database | **Partial** | Clean `prod` install applies all 31 migrations on PostgreSQL 16.15 with zero business rows. `FLYWAY_LOCATIONS` selects the historical path for existing installations, but a clone of an actual institutional database has not been upgraded and institutional data migration is unverified. |
| 3 Backend workflows | Partial | 497-test H2 suite passes with 0 failures/errors; five opt-in live PostgreSQL tests passed separately. End-to-end workflows remain incomplete. |
| 4 Frontend | Partial | Latest typecheck, production build and lint pass; complete navigation/accessibility checks not evidenced. |
| 5 Security | **Open** | No complete OWASP assessment. Unsafe cookie/auth endpoints now have exact-origin checks with focused tests; target-proxy verification remains. Production npm dependency audit found 0 vulnerabilities; full build-tool dependency audit still reports high advisories. Basic PDF header/EOF validation is implemented; malware scanning, full parser validation and safe download controls remain. |
| 6 Authorization | Partial | Several scope/IDOR issues fixed with regression tests; route-wide role matrix and cross-student tests for all sensitive domains remain. |
| 7 End-to-end | Not run | Admin, faculty, and student workflows not yet covered end to end against PostgreSQL. |
| 8 Infrastructure | Partial | Fresh production-profile Compose migration and all three service health checks pass; CORS and cross-site cookie-origin rejection passed on rebuilt containers. TLS/proxy, secrets rotation, and reboot persistence remain. |
| 9 Recovery | Partial | One local PostgreSQL dump/restore succeeded; retention, offsite storage, RPO/RTO, and recovery procedure are unverified. |
| 10 Performance | Not run | No measured concurrency or load results; make no capacity claim for 200 or 660 users. |
| 11 Documentation | Partial | Architecture overview, student/faculty/admin guides, recovery runbook, module matrix, risk register, API, deployment, security and institutional acceptance checklist now exist. Content still needs review by the college and target-host operators. |
| 12 Institutional acceptance | Not run | Graduation policy, grading, terms, fees, retention, and operating procedures require college verification. |

## Highest priority remaining blockers

1. Verify upgrade using a sanitized clone of the target legacy database: preserve its original Flyway location/checksums, review pending migrations for seeded data, exercise application startup and any new migrations, and check data integrity. Do not point clean migrations at its existing history or alter checksums in place.
2. Run the newly configured live-PostgreSQL CI workflow remotely; five opt-in tests passed locally. The latest backend run has 497 tests, 0 failures/errors, and five opt-in integration skips in the default suite.
3. Verify TLS/proxy header preservation, secrets rotation, service reboot recovery and monitoring on the selected deployment host.
4. Complete authorization review across all student, finance, document, attendance, grades, and AI endpoints; finance route role leaks identified in the audit have been gated and regression tested. Verify origin defense through the target proxy and finish malware scanning/download-header controls for uploaded PDFs.
5. Verify secret configuration, HTTPS/TLS reverse proxy, logging/monitoring, administrator handoff and Docker reboot recovery on the actual demo host.
6. Run role-based end-to-end workflows and institution-approved policy checks with synthetic data.
7. Produce tested operational restore procedure and measured load tests on declared hardware.
8. Have the institution review the module acceptance matrix and guides; accept modules only with approved policy decisions and test evidence.

## Deployment guidance

Do not connect this build to production student records yet. Never run cleanup against rows in a legacy migration database. A supervised demonstration can start from a fresh database using the clean migration location after the target host passes smoke checks and the legacy database upgrade limitation is understood. No 200-user or 660-user capacity claim is supported by measurements.
