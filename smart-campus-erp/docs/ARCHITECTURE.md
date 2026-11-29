# CampusOS architecture overview

## Runtime layout

```text
Browser
  │ HTTPS supplied by deployment proxy/load balancer (not included here)
  ▼
Nginx frontend container ── serves built React assets; proxies /api to backend
  │
  ▼
Spring Boot API (Java 21 / Spring Boot 3.4)
  ├── authentication, sessions, MFA, authorization scopes
  ├── academic services: students, faculty, departments, courses, enrollment,
  │   timetable, attendance, examinations/results, interventions
  ├── operational services: finance, placements, documents, notifications
  ├── AI and knowledge retrieval services (provider integration is optional)
  └── Flyway migrations / Spring Data JPA
        │
        ▼
PostgreSQL 16 + pgvector (authoritative persistent store)
```

## Code boundaries

- `backend/src/main/java/com/campus/erp` contains domain-oriented packages. Controllers expose HTTP contracts; services own business rules and transactions; repositories persist entities. `auth` centralizes principal resolution, roles, and academic scope. `common` contains shared errors and response handling; `config` contains framework/security configuration.
- `src/api` contains frontend API adapters. `src/hooks` contains data-fetching hooks. `src/pages` and `src/components` render administrative and student experiences. `src/context` holds authentication and application state.
- `backend/src/main/resources/db/migration` is the schema evolution history. Applied Flyway migrations must remain immutable; corrections belong in a new versioned migration.
- `docker-compose.yml` defines PostgreSQL, backend and frontend containers. Nginx forwards API traffic to Spring. The current Compose file does not terminate TLS; a trusted proxy is required.

## Trust and data flow

1. The browser authenticates through the API; protected requests use the configured session/JWT cookie mechanism.
2. Controllers/services resolve the authenticated account to a persisted `User`. Unlinked accounts are denied. Student-facing operations must derive student scope from the account or validate a requested target on the backend.
3. Services validate and transact domain changes before repositories persist them. PostgreSQL constraints and Flyway schema are authoritative.
4. AI providers are optional integrations. AI output is not an authoritative academic, financial, or disciplinary decision; high-impact changes require institution-owned workflow and review.

## Operational limits

- Production migration smoke reaches V31, but legacy migrations insert synthetic institutional rows into a fresh production database. This blocks importing real institutional data until the migration/seed strategy is corrected.
- The included Nginx listener is HTTP only. TLS, proxy headers, network policy, backups, observability and secret management must be supplied and verified at deployment.
- Local tests use H2 for most of 466 backend tests. Four pgvector/PostgreSQL tests are opt-in with `POSTGRES_LIVE=true`; CI has been configured to provide a PostgreSQL service, but that workflow has not run remotely in this assessment.
- This description is source-based. Independent architecture review, full API inventory, capacity evidence and institutional acceptance remain open.
