# Local presentation demo setup

The demo stack uses the existing Docker Compose services: PostgreSQL, Spring Boot, and the React/Nginx frontend. The `demo` Spring profile enables synthetic users and attendance data; authentication remains enabled. Do not use the demo profile or its credentials for institutional deployment.

## Current workstation fallback

Docker Desktop is unavailable here, so the currently launched presentation fallback uses the `dev` profile, in-memory H2, and the same deterministic synthetic attendance seeder. It is reachable only on loopback: frontend `http://127.0.0.1:15191/`, backend health `http://127.0.0.1:18080/actuator/health`. Admin MFA is disabled only for this disposable local process. The database is lost when the backend stops and is reseeded at startup. This is not equivalent to PostgreSQL deployment validation.

Local synthetic account credentials for this `dev` profile are the development-only credentials defined in `DevUserSeeder`: admin `admin` / `admin123`, faculty `faculty1` / `faculty123`, student `student1` / `student123`. Never reuse these outside the loopback-only demo.

## Prerequisites

- Docker Desktop with Compose
- A local `.env.demo` file (ignored by Git) with database/JWT/MFA secrets and three unique demo passwords of at least 12 characters
- Ports configured in that file available on loopback

Never paste secret values into screenshots, slides, source control, or terminal transcripts.

## Start

From the repository root in PowerShell:

```powershell
docker compose --env-file .env.demo up --build -d
docker compose --env-file .env.demo ps
```

Open the `WEB_PORT` value configured in `.env.demo`. Confirm the backend health endpoint at `http://127.0.0.1:<API_PORT>/actuator/health` reports `UP`.

The demo seeder creates synthetic users and attendance records. It is idempotent for its known sample identifiers and must not be pointed at an institutional database. Admin login may require MFA enrollment on first sign-in because production security settings are retained.

## Stop

```powershell
docker compose --env-file .env.demo down
```

This stops containers but preserves the local Compose database volume. Do not use `down -v` unless you have independently confirmed the volume contains only disposable demo data and have a backup.

## Demo roles

For the Docker Compose `prod,demo` profile, account passwords are supplied via local environment secrets (`DEMO_ADMIN_PASSWORD`, `DEMO_FACULTY_PASSWORD`, `DEMO_STUDENT_PASSWORD`). Do not include those password values in this document or screenshots.

## Data boundary

The presentation demo uses synthetic records (`example.test` accounts). The provided historical roster is not loaded. AI integrations default to disabled and no student data is sent to external providers.
