# Security notes

## Current controls

- Account creation and lifecycle management are permission-protected and have no public signup endpoint.
- Passwords are BCrypt-hashed, recent password hashes are retained for reuse checks, and temporary passwords force a change before normal API use.
- Access and rotating refresh tokens are stored in HttpOnly, SameSite=Strict cookies. The production profile enables Secure cookies.
- Refresh tokens are stored as SHA-256 hashes server-side, reuse revokes the token family, and sessions can be listed or revoked.
- Idle sessions are revoked after the configurable timeout. Repeated sign-in failures produce per-account and per-IP progressive lockouts.
- Administrator accounts require TOTP MFA; secrets are encrypted at rest and recovery codes are stored as one-way hashes and consumed once.
- Browser origins are restricted by `CORS_ALLOWED_ORIGINS`; credentialed wildcard CORS is not allowed.
- Bulk account imports validate the full file before writes and commit atomically.

## Configuration

Use unique, secret-manager-backed values for `JWT_SECRET`, `MFA_ENCRYPTION_KEY` and `DB_PASSWORD`. Keep `MFA_ENCRYPTION_KEY` stable across deployments; changing it requires MFA re-enrollment. Configure `CORS_ALLOWED_ORIGINS` with exact HTTPS origins in production. Set `LOGIN_MAX_ATTEMPTS`, `LOGIN_LOCKOUT_BASE`, `LOGIN_LOCKOUT_MAX` and `SESSION_IDLE_TIMEOUT` according to the institution's policy. Do not enable demo seeding under the `prod` profile.

## Known limits

- Login throttling state is currently held in application memory. A process restart clears it, and multiple API replicas do not share counters. Production horizontal scaling requires a shared atomic limiter (for example Redis) before relying on this control across replicas.
- Forgot-password tokens, login history/new-device alerts, consent version tracking, custom-role administration, a complete route-by-role matrix, and an immutable cross-domain security audit UI remain unfinished.
- Review the current endpoint security annotations before production; this document is not a substitute for the pending route inventory and IDOR review.

## Incident response

1. Disable a suspected compromised account from the administrator user screen and revoke all sessions.
2. Rotate the account password using a one-time forced reset; deliver the temporary credential through an approved secure channel.
3. If the JWT signing key may be exposed, rotate it and restart all application instances so existing tokens stop validating.
4. Preserve application and database logs, investigate account and session activity, and record the incident through the institution's security process.
