# CampusOS delivery progress

Last updated: 2026-11-18 (historical work log; see current execution tracker and project report)

> This file contains chronological notes from earlier work sessions. Statements about Compose verification, test counts and phase state may be superseded by later entries or the current host assessment. For current readiness, use `CAMPUSOS_PROJECT_REPORT.md`, `CAMPUSOS_EXECUTION_TRACKER.md`, and `PRODUCTION_READINESS.md`.

## Current phase

**Phase 1 — Identity and access: in progress.** Admin account creation and lifecycle, generic login errors, opt-in development seeding, bootstrap, forced password changes/history, rotating server-side sessions, secure cookies, CSV/XLSX bulk import, login throttling, idle-session enforcement, configurable CORS origins, and mandatory administrator TOTP MFA with single-use recovery codes are implemented. Remaining: forgot-password, login history/new-device alerts, consent acceptance, expanded/custom roles and permission matrix, complete route-by-role coverage, and security audit UI.

## Done

- Read the complete supplied `CODEX_PROMPT.md` and mapped its phases and definition of done.
- Audited the repository layout, frontend/backend stacks, database migrations, existing domain modules, authentication flow, test inventory, Docker services, docs, and absent Git/CI metadata. See `docs/AUDIT.md`.
- Recorded implementation assumptions and safety boundaries in `docs/ASSUMPTIONS.md`.
- Confirmed existing architecture is substantial; no framework migration is planned.
- Added `.github/workflows/ci.yml` for frontend and backend quality gates.
- Expanded `.env.example` with documented local configuration keys and safe replace-me values. No local secret values were copied.
- Added `docs/DESIGN_SYSTEM.md` documenting the existing CSS-token and component conventions.
- Updated backend image to use a Maven/JDK base image instead of installing Maven during the image build; set Compose backend listener port explicitly and added backend health dependency for the frontend.
- Added root/backend `.dockerignore` files; frontend build context fell from 295 MB to 7.5 KB.
- Fixed V25 migration seed to resolve generated student IDs by `STU-0001`, making fresh migrations succeed.
- Compose clean install verified with isolated `campusos-dev` project/volume. PostgreSQL and backend are healthy, web responds HTTP 200, actuator health is UP, and seeded admin login succeeds.
- Added required `JWT_SECRET` and `DB_PASSWORD` configuration and a 32-byte JWT startup check.
- Fixed three lint errors and four backend test failures; details below.
- Phase 0 verification after all changes: frontend build/typecheck passed, lint 0 errors (25 warnings), backend 429 tests/0 failures/0 errors/4 skipped, Compose config valid, clean Compose PostgreSQL/backend health passed, web returned 200 and seeded admin login returned ADMIN.
- Started Phase 1 auth audit: verified existing `/auth/login`, `/refresh`, `/logout`, `/me`; role enum has five roles and a static permission catalog.
- Added `users:create` / `users:read` / `users:manage` permissions to admin role and implemented `POST /api/v1/admin/users`, protected server-side by `users:create`. It creates a cryptographically random temporary password and returns it once to the authorized administrator; username/email validation and duplicate checks are enforced.
- Added endpoint tests proving anonymous and student callers are denied and admins can create accounts. Added a test that unknown usernames receive the generic login failure.
- Added migration V26 to disable only legacy migration-seeded demo accounts by exact username/email/hash match. Demo account seeding is now opt-in (`DEMO_SEED_ENABLED`) and rejects the `prod` profile; no passwords are printed in logs.
- Applied V26 on the isolated local Compose database. Verified migration version 26 succeeded, API health is UP, and opt-in local admin login succeeds.
- Added one-shot `AdminBootstrapCommand`, invoked with `--bootstrap-admin` plus username/email options. It refuses if an enabled admin exists, generates a random password, prints it once, and closes the process. Added setup instructions in `docs/ADMIN_GUIDE.md`.
- Separated demo seed enablement from the Spring database profile after verifying `dev` selects H2/port 18080. Local Compose remains on PostgreSQL/8080; demo seed runs only when explicitly enabled and throws if `prod` is active. `.env.example` keeps demo seeding disabled.
- Focused identity verification after these changes: 18 tests pass across `SecurityTests` and `JwtSecretValidatorTests`.
- Added V27 `must_change_password`, a one-time forced-change screen, and a password-change API with a 12-character complexity policy. Authentication filtering now restricts temporary-password accounts to password change, identity lookup, and logout until the password is changed. The test confirms the temporary password is replaced, the flag is cleared, and normal access resumes.
- Fixed the allowlist check to normalize the request URI (including context path), which resolved the security-test 403 on the password-change endpoint.
- Added V28 server-side auth sessions with SHA-256 hashes of refresh tokens, refresh-token rotation, reuse detection that revokes the token family, per-session listing/revocation, logout-all, and immediate access-token invalidation when a session is revoked. Authenticated tokens carry a session ID; tokens without one remain accepted only as short-lived legacy access tokens during migration.
- Updated the frontend API client to refresh access tokens once on 401 with concurrent refresh calls coalesced and revoke the current session on logout.
- Moved access and refresh tokens out of browser JavaScript and local storage into HttpOnly, SameSite=Strict cookies; the production profile also sets Secure. The API filter accepts the access cookie, refresh rotates both cookies, logout expires both, and refresh tokens are rejected on ordinary API routes.
- Added permission-protected admin account listing, enable/disable, role updates, and one-time forced password reset APIs. Self-lockout and demotion of the last enabled administrator are prevented; disabled accounts lose their sessions and cannot use existing access tokens.
- Added an administrator User Management screen for creating accounts, viewing status, enabling/disabling accounts, changing roles and issuing one-time password resets.
- Added V29 password history with a rolling last-five policy, initialized from existing password hashes. New and changed/reset passwords are recorded; password changes reject recent values.
- Added V30 to align the session hash column type with Hibernate schema validation after PostgreSQL startup caught a CHAR/VARCHAR mismatch. V28 remains unchanged to preserve its applied Flyway checksum.
- Focused auth verification: 22 `SecurityTests` pass, including cookie flags, rotation, replay revocation, session listing/logout-all, account lifecycle, access-token type checks, and recent-password reuse rejection. Full backend regression: 439 tests, 0 failures, 0 errors, 4 skipped. Frontend typecheck/build pass; lint has 0 errors and 25 warnings.
- Rebuilt the isolated `campusos-dev` Compose stack. Flyway applied V30 (database now at version 30), PostgreSQL/backend are healthy, actuator reports UP, and frontend responds HTTP 200 at `http://localhost:5173/`.
- Extended bulk user import to accept CSV and XLSX first worksheets, preserving preview validation and transactional all-or-nothing creation. Added an XLSX preview test.
- Made generated temporary/reset passwords always satisfy the configured complexity policy, removing a random failure in account resets.
- Added configurable per-account and per-IP progressive login throttling with generic 429 errors, configurable idle-session expiration for API use and refresh, and exact-origin CORS allowlisting for credentialed cookies.
- Added bulk import and auth operations instructions in `docs/ADMIN_GUIDE.md` and current controls/known limits/incident steps in `docs/SECURITY.md`.
- Focused Phase 1 security suite after these changes: 26 tests, 0 failures, 0 errors, 0 skipped. Full backend regression at that point: 443 tests across 64 suites, 0 failures, 0 errors, 4 skipped. Frontend typecheck/build pass; lint has 0 errors and 25 warnings.
- Compose could not be started in the current Windows session because Docker Desktop's service is stopped and cannot be opened by this account. Started the supported H2 `dev` profile and Vite on all interfaces instead; backend actuator is UP and frontend returns HTTP 200 on localhost. LAN Vite address is `http://192.168.1.19:5173/`.
- Full backend verification after forced-password enforcement: 435 tests, 0 failures, 0 errors, 4 skipped. Frontend production build and typecheck pass; lint reports 0 errors and 25 warnings.
- Existing project increment: score-based student GPA scenario simulator; details in `docs/academic-recovery-simulator.md`.

## In progress

- Phase 1 identity and access remains in progress: forgot-password, login history/device alerts, consent, expanded/custom roles and permission matrix, route-by-role coverage, and cross-domain immutable security audit remain. Administrator TOTP MFA and single-use recovery codes are implemented.
- A project-local Git repository is now initialized on branch main with no remote. The parent C:\Users\prati repository has an unrelated Library Management remote and must not be used for CampusOS.

## Next

1. Complete the remaining Phase 1 recovery, consent, RBAC, and route coverage.
2. Finish Phase 1 verification, then proceed through Phase 2 onward.
3. Run full checks and update this file after every phase and handoff with done, in-progress, next, verification and known issues.

## Known issues and verification baseline

- The old `smart-campus-erp_pgdata` volume has Flyway checksum drift for V3/V9/V10 and remains preserved. Local development uses the separate `campusos-dev_pgdata` volume.
- The isolated PostgreSQL Compose stack has not been revalidated in this session because Docker Desktop's service is inaccessible. The current running app uses the in-memory H2 development profile.
- Administrator TOTP MFA and single-use recovery codes are implemented. Forgot-password, login-history/device alerts, consent tracking, full custom-role administration, and endpoint-by-role coverage remain incomplete. Login throttle state is in-memory and will not be shared across replicas.
- Existing role assignments remain hard-coded and coarse. Fine-grained permission coverage is partial and requires a complete route-by-role review before production.
- Most recent Phase 0 full suite: backend 429 tests, 0 failures, 0 errors, 4 skipped; frontend build/typecheck passed and lint had 0 errors (25 warnings).
- Revalidated 2026-11-11 after assistant data-integrity and CORS fixes: backend 448 tests, 0 failures, 0 errors, 4 skipped; frontend typecheck and production build passed; lint 0 errors (25 warnings). CORS exact-origin test and local configured/unlisted preflights passed.
- Local smoke check 2026-11-11: dev-profile H2 backend health returned HTTP 200, anonymous student API request returned HTTP 401, and Vite frontend returned HTTP 200. This does not validate PostgreSQL/Flyway or production configuration. Docker Compose remains unverified because Docker Desktop is unavailable.

## Phase ledger

| Phase | Status | Exit evidence |
|---|---|---|
| 0. Audit and foundation | Complete | Fresh Compose database migration, health, frontend HTTP, frontend build/typecheck/lint, and backend suite verified |
| 1. Identity and access | In progress | Admin create/manage UI/APIs, forced password change/history, generic login failure, opt-in dev seed, V26 legacy disable, bootstrap CLI, rotating/revocable sessions, HttpOnly cookies, TOTP MFA/recovery codes, CSV/XLSX import, progressive throttling, idle timeout, CORS allowlist; password recovery, consent, custom RBAC and route matrix remain |
| 2. Org structure and admin console | Not started | — |
| 3. Academics core | Not started | — |
| 4. LMS and examinations | Not started | — |
| 5. Finance and HR | Not started | — |
| 6. Campus operations | Not started | — |
| 7. Careers and campus life | Not started | — |
| 8. Analytics and wow layer | Not started | — |
| 9. AI scaffold | Not started | — |
| 10. Hardening and release | Not started | — |
