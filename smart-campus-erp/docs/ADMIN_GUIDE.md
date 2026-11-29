# Administrator guide

## First administrator bootstrap

The legacy V4 migration accounts are disabled by V26. Create the initial admin only after PostgreSQL is available and migrations have completed. Run the backend one-shot bootstrap command with a unique username/email:

```powershell
cd backend
mvn spring-boot:run "-Dspring-boot.run.arguments=--spring.main.web-application-type=none --bootstrap-admin --bootstrap-admin-username=campus-admin --bootstrap-admin-email=admin@your-college.edu"
```

The command refuses to run if an enabled admin already exists and prints a cryptographically generated temporary password once. Store it securely and rotate it after the first login. The application process exits after bootstrap. The command does not print password hashes or read passwords from command-line arguments.

## Local demo accounts

Demo seeding is development-only and opt-in. In a local `.env`, set `DEMO_SEED_ENABLED=true`; do not enable it with the `prod` Spring profile. Seeded demo credentials are documented only for local development: `admin` / `admin123`, `faculty1` / `faculty123`, `student1` / `student123`.

Demo seeding may reset those named accounts when explicitly enabled. Do not use demo accounts or synthetic data in a production database.

## Bulk account import

From **Admin → User management**, download the CSV template. The importer accepts CSV or XLSX files (the first worksheet is read), with headers `username`, `email`, `role`, `studentId`, and `facultyId`. Student accounts must reference a student profile; faculty and HOD accounts must reference a faculty profile. Other current roles leave both profile columns blank.

Choose a file and run **Validate preview** first. The preview reports row-level errors and does not create accounts. Commit is enabled only after every row is valid; a commit is transactional, so any persistence failure rolls back the full batch. Each created account gets a one-time temporary password shown once in the completion result, and must change it at first sign-in. Keep that result secure and deliver credentials only through the college's approved channel. Imports are limited to 500 rows and 5 MB.

## Authentication controls

The defaults allow five failed attempts per account before a one-minute lockout; repeated lockouts grow up to 15 minutes. IP throttling uses four times the account threshold to reduce disruption on shared campus networks. Configure `LOGIN_MAX_ATTEMPTS`, `LOGIN_LOCKOUT_BASE` and `LOGIN_LOCKOUT_MAX` in the backend environment. An inactive session is revoked after `SESSION_IDLE_TIMEOUT` (default `PT30M`).

Set `CORS_ALLOWED_ORIGINS` to the exact browser origins that host the frontend, separated by commas. Credentialed cookies are enabled, so wildcard origins are not accepted.

Administrator sign-in requires a TOTP authenticator by default. On first sign-in, after replacing a temporary password, follow the MFA setup screen, verify a current authenticator code, and save the ten one-time recovery codes securely. The MFA secret is encrypted at rest with `MFA_ENCRYPTION_KEY`; keep that key stable and backed up. Rotating it requires administrators to re-enroll MFA. `ADMIN_MFA_REQUIRED=false` is intended only for isolated development/test environments.
