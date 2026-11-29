# CampusOS repository audit

Audit started: 2026-10-30  
Repository root: `smart-campus-erp/`

## Executive summary

This is an established ERP application, not an empty repository. It uses a React 19 + TypeScript + Vite frontend and a Java 21 / Spring Boot 3.4.1 backend. PostgreSQL, Flyway, Spring Data JPA, Spring Security and JWT are in use. The project has 25 database migrations, 18 frontend route/page files, 564 Java source files and 65 backend test source files. Keep this stack; a migration to the prompt's alternative NestJS/Next.js stack would add risk without solving a demonstrated limitation.

The codebase has substantive modules for students, faculty, departments, enrollment, academics, attendance, exams/results, finance, placements, documents, timetable, knowledge retrieval, AI tools, notifications, and student risk/intervention. Existing APIs use `/api/v1`. A prior focused increment added a score-based GPA scenario simulator; see `docs/academic-recovery-simulator.md`.

The project is not production-ready against the supplied definition of done. Identity is currently based on seeded default accounts and JWTs, account lifecycle/MFA/session management and centralized fine-grained permissions are incomplete, and major domains listed in the master prompt are absent or partial. CI, a documented full development setup, environment validation, multi-service deployment, comprehensive RBAC route coverage, and several privacy/security controls are also missing or incomplete.

## Repository and tooling

- Frontend root is the repository root: `src/`, `package.json`, `vite.config.ts`, `tsconfig.json`, `eslint.config.js`.
- Backend is `backend/`, built with Maven from `backend/pom.xml`; source layout follows standard Spring Boot conventions.
- Database schema changes and seed records are in `backend/src/main/resources/db/migration/V1` through `V25`.
- Existing docs: API, database, attendance, Gemini, and academic recovery simulator guides.
- `docker-compose.yml` defines PostgreSQL, backend and frontend only. Redis, MinIO, ClamAV, reverse proxy/TLS, and AI service are not part of the compose stack.
- `.env.example` now documents the local database, JWT, AI, embedding, and frontend settings used by Compose/Spring.
- No `.github` CI workflow, Husky hooks, or Git repository metadata was present at the audited root. This prevents conventional commits in the current checkout until a Git repository is made available.
- Nested `smart-campus-erp/` directory exists; its purpose needs to be clarified in inventory before cleanup. Do not remove it without evidence.

## Authentication and authorization

- Frontend authentication state is in `src/context/AuthContext.tsx`; routing/auth gating is in `src/main.tsx`; login API calls live in `src/api/client.ts`.
- Backend uses Spring Security, JWT, a `users` table, and seeded `admin`, `faculty1`, and `student1` accounts in migration V4. Seeded default credentials conflict with the requested production bootstrap model and must be removed from production paths in the identity phase.
- The current frontend has a development-only local demo bypass, added during this task after the user asked to bypass login. It sets a local admin view identity but does not bypass backend authorization; protected API calls still need a real backend identity. It must remain development-only and be reviewed/replaced as part of secure login work.
- Existing role and domain-specific access checks exist, including student scoping and security isolation tests. A single permission catalog, route-by-role matrix, default-deny coverage across every endpoint, and the requested route walking suite were not established by this inventory.
- Public certificate/document verification endpoints exist and need explicit narrow-scope, rate-limit and data-minimization review; public read-only verification should not be conflated with public registration.

## Domain coverage snapshot

| Area | Observed baseline | Initial gap against prompt |
|---|---|---|
| Students, faculty, departments, enrollment | Backend and frontend modules exist | Lifecycle, org hierarchy, bulk account import/invitation, and full scope model need audit and completion |
| Attendance | Backend, frontend, docs, and tests exist | QR/geofence, leave/condonation, all alert and analytics workflows require verification |
| Exams/results/transcripts | Backend, frontend, migrations, tests exist | Exam logistics, moderation chain, complete revaluation workflow and polished verified PDFs need verification |
| Finance/fees | Backend, frontend, migrations, tests exist | Gateway integration, reconciliation, broader ledger/reporting and production controls need verification |
| Timetable | Backend, frontend, migrations, tests exist | Constraint solver and complete edit/booking/export workflows need verification |
| Placements/career | Backend, frontend, migrations, tests exist | Resume, round lifecycle, mentorship and reporting need verification |
| Documents/knowledge/AI | Backend, frontend and tests exist | AI service is not separated; provider, streaming, ingestion, scoped retrieval and governance need completion |
| Library, hostel, transport, HR/payroll, helpdesk, events/alumni, workflow, facilities | No corresponding complete domain module found in this inventory | Major roadmap work |
| Analytics, communication, PWA/i18n, wow layer | Some dashboards/notifications/command palette exist | Full saved report builder, messaging channels, offline support, themes/locales and other prompt features remain |

This table is an initial inventory, not a claim that every existing module has been exhaustively function-tested.

## Known engineering risks and gaps

1. Default credentials are seeded in a Flyway migration; production account bootstrap must move to an explicit admin CLI and demo seeding must be opt-in/non-production only.
2. The current local login bypass is client-side demo behavior. It is not acceptable for production and does not make protected backend APIs available without a running API and valid token.
3. Environment configuration has been tightened: Compose requires DB/JWT secrets, Spring no longer supplies a default DB password or JWT signing key, and a startup validator requires a JWT secret of at least 32 bytes. The local Compose listener explicitly uses port 8080.
4. Existing persisted volume `smart-campus-erp_pgdata` had Flyway checksum drift for V3, V9 and V10. It was preserved untouched. A separate `campusos-dev_pgdata` fresh volume is used for validation.
5. Fresh clean-database startup exposed a V25 seed migration hard-coded student UUID, inconsistent with generated IDs. V25 now finds `STU-0001` by enrollment number. Clean stack is healthy after this fix.
6. Frontend Docker build initially sent a 295 MB context; root/backend `.dockerignore` files now exclude generated and local knowledge data. Subsequent context was 7.5 KB.
7. Existing setup still lacks production TLS/reverse proxy, backups/restore drill, observability stack, release/rollback path, load tests, and CI security scans.

## Recommended sequence

1. Complete Phase 0 without replacing the established stack: publish this audit, assumptions, phase tracker, reproducible development stack, env contract, CI skeleton, and a modest reusable design foundation only after confirming current styling conventions.
2. Phase 1 should establish a production-safe identity foundation before adding domains: remove seeded production credentials, explicit demo-only seeding, admin bootstrap, secure sessions/refresh, policy catalog, route audit, and tests.
3. Then improve organization and administration, and complete existing modules before adding new domains. Use existing API, persistence, authorization, migration, and UI patterns.
4. Deliver prompt-scale work as smaller verified increments. Do not mark a whole phase complete while any required gate is failing; record baseline failures and isolate/fix them.

## Audit boundary

This audit combines repository file inventory, package/build configuration, authentication flow, database migrations, module names, documentation, and existing test inventory. It does not certify production security, inspect every route/service/entity line by line, validate real deployments, or prove every listed feature end to end. Those are tracked follow-up audit tasks in Phase 0 and the relevant implementation phases.
