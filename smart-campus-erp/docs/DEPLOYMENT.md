# CampusOS deployment notes

Status: an isolated production-profile Compose deployment using the generated, seed-free migration set has been verified locally; deployment to a target host is not verified. Fresh installs are empty by default. For an existing database whose schema history came from `db/migration`, retain that exact migration location with `FLYWAY_LOCATIONS=classpath:db/migration`. Never point its existing history at `db/migration-clean`; do not suppress checksum validation. A clone of an institutional database has not been upgraded. See PRODUCTION_READINESS.md.

## Local development

Requirements: Java 21, Maven 3.9+, Node.js 20+ and npm. Use a new random JWT secret for each local run and keep it in the process environment, not source control.

Backend development profile (PowerShell):

    $bytes = [byte[]]::new(48)
    [System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
    $env:JWT_SECRET = [Convert]::ToBase64String($bytes)
    $env:AI_ENABLED = 'false'
    mvn '-Dspring-boot.run.profiles=dev' spring-boot:run

This profile uses in-memory H2, disables Flyway and uses create-drop schema handling. Data is disposable and this profile is not a production option.

Frontend:

    npm ci
    npm run dev -- --host 127.0.0.1

Quality checks:

    npm run typecheck
    npm run lint
    npm run build

From backend/:

    mvn -B test

## Compose deployment shape

docker-compose.yml defines PostgreSQL with pgvector, the Spring Boot API and Nginx frontend. The backend waits for PostgreSQL health; the frontend waits for backend health. The frontend proxies /api to the backend.

Before using Compose on a host:

1. Create a host-specific environment file from .env.example and provision unique DB_PASSWORD, JWT_SECRET and MFA_ENCRYPTION_KEY values.
2. Set SPRING_PROFILES_ACTIVE=prod, DEMO_SEED_ENABLED=false, AI_ENABLED=false unless the AI provider and data-access policy have been configured, and CORS_ALLOWED_ORIGINS to exact HTTPS origins.
3. Restrict database ingress; do not expose PostgreSQL publicly.
4. Terminate HTTPS at a configured reverse proxy or load balancer. The included Nginx config listens on HTTP port 80 and is not a TLS endpoint.
5. The default production Flyway location is `db/migration-clean`, generated from immutable legacy migrations by removing data mutations while preserving DDL. Verify the clean-migration check before release. For an existing legacy database, set `FLYWAY_LOCATIONS=classpath:db/migration` so its original migration checksums continue to validate; do not disable checksum validation or clean the data. Review pending legacy migrations before startup and test upgrades against a copy of the actual database before release, since old pending migrations may insert demo records.
6. Bootstrap the first administrator using the documented one-shot bootstrap command; do not enable demo accounts.
7. Verify health, login/MFA, student scope, backup and restore, and rollback on that host before a pilot.

Verified locally in isolated infrastructure: PostgreSQL 16.15 applied all 31 clean migrations in a fresh `prod` profile database; schema inventory found only `flyway_schema_history` and zero business rows. Backend, frontend and PostgreSQL health checks passed; anonymous student API returned 401; configured-origin CORS passed and unlisted-origin CORS was rejected. The clean-migration generator check and opt-in clean-install test passed. A separate isolated legacy database dump/restore also succeeded. No clone of an actual institutional database has been upgraded. These checks do not verify a target-host TLS proxy, offsite backup, restore retention, production secrets or institution policies.
