# Backup and recovery runbook

## Scope and current evidence

A local `pg_dump`/`pg_restore` round trip succeeded on an isolated synthetic PostgreSQL database. This has not established offsite storage, retention, RPO/RTO or production recovery. Never run these commands against a production database without an institution-approved change window and backup plan.

## Create a logical backup

Run from the directory containing `docker-compose.yml`, with the correct protected Compose environment file selected:

```powershell
docker compose exec -T postgres sh -lc 'pg_dump -U "$POSTGRES_USER" -d "$POSTGRES_DB" -Fc' > campusos-$(Get-Date -Format yyyyMMdd-HHmmss).dump
```

Confirm the file exists, has nonzero size, and store it in institution-approved encrypted backup storage. Restrict access because it contains personal and academic records. Record database version, application release, migration version, timestamp, operator and checksum in the institution's backup log. Do not put backups in the repository.

## Restore exercise (isolated target only)

Provision a separate PostgreSQL database or isolated host; never overwrite the source as a test. Copy the backup to the isolated host and restore with `pg_restore --clean --if-exists --no-owner` only after confirming the target database name and isolation. For a new empty target, omit `--clean --if-exists`. Validate schema/migration version, table counts, selected non-sensitive integrity checks, and application health. Delete the temporary restored copy only under the institution's approved retention process.

## Recovery decisions to define before a pilot

- Set institution-approved recovery point and recovery time objectives.
- Define encrypted offsite destination, access controls, retention schedule and deletion policy.
- Decide how database, uploaded documents, environment secrets, MFA encryption key and reverse-proxy configuration are backed up together.
- Assign recovery operator and approver; document notification and incident steps.
- Schedule a restore exercise and retain its evidence. A successful backup command alone is not proof of recoverability.
