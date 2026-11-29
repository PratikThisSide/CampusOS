# Project assumptions and decisions

Updated: 2026-10-30

1. **Keep the current stack.** React/Vite + TypeScript and Spring Boot/Java + PostgreSQL are already substantial and tested. The alternative stack in the master prompt is a fallback for an empty/unusable repository, not a migration target.
2. **Work phase-by-phase, but report partial phases honestly.** A phase is complete only when its scope and required checks pass. Existing failures are recorded as known issues and must not be silently waived.
3. **Development login bypass is temporary and local.** The current user-requested bypass applies only to Vite development mode, displays a local demo identity, and must never disable Spring Security or become part of a production build.
4. **Demo identities/data are not production bootstrap.** The V4 seeded accounts are legacy development data; Phase 1 will distinguish explicit non-production demo seeding from first-admin creation.
5. **No external providers are assumed configured.** Email, SMS, payment gateways, SSO, model providers, object storage, and telemetry need interfaces/configuration and may be marked unavailable until credentials/infrastructure are supplied.
6. **Regional defaults follow the prompt.** Use `Asia/Kolkata`, INR, `DD/MM/YYYY`, and India academic calendar conventions unless institutional settings override them.
7. **Data protection is a design constraint.** Collect only necessary personal data, do not store full Aadhaar numbers, and require purpose/authorization checks for exports, deletion and external AI use.
8. **No cleanup based only on appearance.** The nested `smart-campus-erp/` directory and accumulated knowledge files are retained until their origin and runtime use are understood.

