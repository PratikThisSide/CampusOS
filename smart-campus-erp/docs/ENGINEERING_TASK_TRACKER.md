# CampusOS engineering task tracker

Updated: 2026-11-19 00:24 Asia/Kolkata

## AI runtime configuration follow-up

- Diagnosed the local AI failure: the active backend is a direct Spring Boot `dev` process, while the checked local environment has no `GEMINI_API_KEY`; no live Gemini credentials are configured. Docker Compose also previously defaulted `AI_ENABLED` to false. Compose now defaults it to true, and `.env.demo` explicitly selects Gemini but leaves the key blank.
- Copilot now explains when AI is disabled, when the Gemini key is missing, or when the provider is unavailable. `GEMINI_SETUP.md` includes PowerShell instructions to set a rotated key in the backend's own environment and restart it. Focused `AiChatTests`: 11 passed.
- At initial diagnosis, AI was unavailable because the backend had no Gemini key. A key was subsequently configured locally and the backend restarted; see the successful end-to-end verification below. Rotate the key after the demo because it was pasted in chat.

## Gemini end-to-end verification (2026-11-19)

- User-provided key was configured only in ignored `.env.demo`; `git check-ignore` confirms the file is not tracked. Google model access and a minimal text-generation request both returned HTTP 200.
- Restarted the loopback `dev` backend using `run-gemini-local.ps1`. Authenticated `/api/v1/ai/system-status` reports enabled=true, provider=gemini, available=true. An authenticated `/api/v1/ai/chat` request completed successfully with `gemini-3.5-flash-lite` in 3,089 ms. Backend health is UP and frontend returns HTTP 200.
- Focused `AiChatTests`: 11 passed. The full backend suite previously passed 501 tests with 0 failures/errors and 5 optional PostgreSQL skips. This verifies the local Gemini path; Docker/PostgreSQL deployment and production TLS remain separate checks.

## Frontend-to-backend routing fix (2026-11-19)

- Found the UI still used an absolute `VITE_API_BASE` on port 8080, served by Apache and returning 404 for CampusOS AI routes. Changed `.env.development` to `/api/v1`, so the Vite dev proxy forwards same-origin requests to Spring Boot on port 18080, then restarted Vite.
- Verified through the actual frontend origin: login succeeded, `/api/v1/ai/system-status` reported Gemini available, and `/api/v1/ai/chat` returned success with Gemini (1,336 ms). Frontend HTTP 200.

## Gemini provider and UI banner update (2026-11-19 00:24 Asia/Kolkata)

- Replaced the AI and embedding provider configuration with backend-only Gemini settings; default chat model is `gemini-3.5-flash-lite`, embedding model is `gemini-embedding-2` at 768 dimensions. Ollama implementation/configuration references were removed from source and deployment settings. Added `GEMINI_SETUP.md`; old provider vectors are filtered out and require re-embedding before retrieval.
- Removed the yellow demo-mode banner and its `VITE_DEMO_MODE` frontend/build toggle. Confirmed no matching banner or toggle remains in source, generated `dist`, or Docker/frontend configuration.
- Updated RAG tests for query/document embedding task types. Verification: `mvn -B test` passed 501 tests, 0 failures/errors, 5 optional PostgreSQL skips; frontend `npm run typecheck`, `npm run lint`, and `npm run build` passed.
- Gemini live API access remains unverified because the API key pasted into chat should be rotated before use. True token streaming has not been connected to the authenticated copilot workflow. Docker/PostgreSQL tests were among the 5 optional skips.

## Latest attendance-presentation update (2026-11-18 23:00 Asia/Kolkata)

- Attendance demo seeding now creates deterministic synthetic attendance records across Aug–Nov 2026, recalculates persisted student/enrollment attendance percentages, and fails startup instead of swallowing seeding exceptions. `DemoAttendanceSeederTests`: 2 passed, including idempotence/history coverage.
- Added backend role guards for student-directory mutations alongside existing course/department/faculty catalog guards. Focused test run: 73 tests passed, 0 failed/errors/skipped (CampusErpApplicationTests, SecurityTests, DepartmentControllerTests, DemoAttendanceSeederTests).
- Frontend production build, TypeScript check, and ESLint passed. Docker Desktop server is currently unavailable, and the previously available loopback stack is also down, so the current authenticated Compose configuration could not be launched or smoke-tested.
- Source PDF was inspected structurally (437/437 selectable-text pages); it was not parsed into student records or imported. No actual roster values were included in demo data.
- Full backend suite `mvn -B test`: **501 tests, 0 failures/errors, 5 optional PostgreSQL skips**. The optional PostgreSQL integration tests need an available PostgreSQL/Docker engine.
- Current local launch: frontend `http://127.0.0.1:15191/` HTTP 200; backend `http://127.0.0.1:18080/actuator/health` UP and bound to `127.0.0.1`; admin login HTTP 200; dashboard API returns 47 sessions and 705 synthetic attendance records (80.4% average). This is authenticated `dev` profile on an in-memory H2 database, loopback only, with MFA requirement disabled only for this disposable demo runtime. Data is recreated by the demo seeders on restart; no production/PostgreSQL data was touched.
- Docker Compose / `prod,demo` remains unlaunched because Docker Desktop service cannot be opened by the workspace. The prior paragraph below describes an earlier no-login local state and is historical; it does not describe the current demo runtime.

## Current milestone

The current local demonstration stack is healthy at `http://127.0.0.1:15191` (frontend), API `18091`, PostgreSQL `15491`. It runs with explicit `demo-no-auth` profile, loopback-only port bindings, empty clean PostgreSQL schema at V31, and demo seeding off. Smoke: frontend 200, placement dashboard 200, `/api/v1/auth/me` 403, all three containers healthy. **This profile disables authorization for non-auth routes and is for empty local demos only; do not use with real records or expose beyond loopback.** The normal `prod` security configuration remains in source and unchanged.

Latest backend suite: **497 tests, 0 failures/errors, 5 optional PostgreSQL skips**. The 5 PostgreSQL-live tests passed in a previous opt-in run; the fresh-install path and all 31 migrations are verified. Frontend typecheck and lint pass; production build passes with Vite 6.4.6 (2,718 modules transformed). Production-only npm audit: 0 vulnerabilities; the full development/build audit reports 10 high advisories, all tracing through `picomatch` 4.0.7, for which the registry currently has no patched release. Placement dashboard fabricated defaults and student identifiers were removed; figures now use persisted records and missing values remain null. HOD/faculty student summary lookup is scoped. Legacy migration path still requires review against a clone of an institutional database.

The old `db/migration` location includes unconditional seed DML. New production installs use generated `db/migration-clean` files that preserve schema DDL while removing data mutations; clean install is empty. Existing deployments can retain their original migration path by selecting `FLYWAY_LOCATIONS=classpath:db/migration`; the value is selectable in Compose, but a cloned institutional database startup/upgrade check remains outstanding. Review pending legacy migrations because they may insert demo rows. Do not clean rows in place. Runtime demo seeders require both `DEMO_SEED_ENABLED=true` and explicit `dev` profile.

## Workstreams

| Priority | Workstream | Status | Evidence / next action |
|---|---|---|---|
| P0 | Fresh PostgreSQL + Flyway | **Partial** | PostgreSQL 16.15 reaches V31 through seed-free clean migrations with zero business rows. Generator check and live clean-install test pass. Compose exposes an override to retain original Flyway migrations; target legacy database clone upgrade remains unverified. |
| P0 | Docker/Compose | Partial | Current demo stack is healthy on loopback with clean PostgreSQL V31; demo-no-auth profile intentionally disables security for non-auth routes. Prior explicit `prod` clean-stack smoke verified frontend/API health and unauthenticated 401 behavior. No TLS host/proxy or reboot verification. |
| P0 | Authorization/student isolation | In progress | Production profile retains previous scope fixes; new placement direct-student lookup uses `AcademicScopeService`; dashboard aggregates contain no student identities. No-auth demo profile bypasses authorization and is not evidence for production security. Latest suite: 497 tests, 0 failures/errors, 5 optional PostgreSQL skips. Route-wide scope audit remains. |
| P0 | Authentication/bootstrap | Partial | Production one-shot bootstrap previously created one enabled admin with forced password change and refused a repeat. Current local demo has login disabled and a generated non-login demo identity; this is not a deployable authentication model. Target host handoff remains. |
| P0 | Frontend integrity | Partial | Removed fabricated placement metrics and insights; unknown metrics display unavailable. Typecheck, lint and production build pass. Current local UI bypasses login only under explicit Vite demo flag; responsive/accessibility and full route smoke remain. |
| P0 | Production security | In progress | Production CORS/origin controls and selected finance, attendance, document and academic authorization tests pass. No-auth local demo is an explicit P0 blocker if used outside loopback/empty data. Route/IDOR audit, target TLS proxy, malware scanning and download controls remain. `npm audit --omit=dev` previously reports 0 production findings; full dev/build tree has 10 high findings. |
| P1 | Test suite | Partial | Latest `mvn -B test`: 497 tests, 0 failures/errors, 5 skipped by optional live-PostgreSQL guards. Five opt-in PostgreSQL tests passed in a prior run. Frontend typecheck/lint/build pass. CI has not yet run remotely; full dependency audit reports 10 high advisories routed through vulnerable `picomatch` (latest published 4.0.7); the suggested ESLint/Vite downgrades conflict with the current compatible toolchain and were not applied. Production-only audit: 0 vulnerabilities. |
| P1 | Backup/recovery | Partial | Isolated `pg_dump`/restore succeeded with 31 migrations and matching counts. Add repeatable documented procedure; no retention, offsite, or RPO/RTO verification. |
| P1 | Performance/load | Not started | No 200- or 660-user load test or measured latency report. |
| P1 | Modules/acceptance | Not started | No complete module-by-module acceptance inventory. Library, hostel, transport, HR/payroll, helpdesk, events/alumni, and facilities are not evidenced as implemented. |
| P2 | Documentation/manuals | In progress | Current readiness report, architecture overview, admin/faculty/student guides, recovery runbook, module acceptance matrix and risk register now exist alongside API/security/deployment docs. College/operator review and local runbook exercises remain. |

## Safety boundary

All PostgreSQL migration and backup work above used a newly named isolated project/volume, never the existing PostgreSQL service or old Compose volumes. Do not run cleanup migrations, Compose volume deletion, factory resets, or data changes against production.
