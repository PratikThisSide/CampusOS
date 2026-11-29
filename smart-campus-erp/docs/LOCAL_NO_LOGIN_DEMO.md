# Local no-login demo

This profile is only for an isolated, empty local demonstration. It disables authorization for non-auth API routes and gives requests a local demo administrator identity. **Do not use it with real student data, on a shared network, or in a deployment.** The Compose ports bind to `127.0.0.1`.

The active local configuration is in the ignored `.env.demo` file. It contains random local-only secrets and is not committed. Start or restart the stack from the repository root with:

```powershell
docker compose --env-file .env.demo -p campusos-local-run-20261118 up -d
```

Open `http://127.0.0.1:15191`. In this profile the sign-in screen and `/api/v1/auth/**` endpoints are disabled. There are no login credentials to use. The database uses the clean V31 migrations with demo seeding disabled.

The standard Compose default remains the authenticated `prod` profile. Do not reuse `.env.demo` for deployment. Before connecting real records, switch to the institution's approved production authentication, restore protected authorization, verify HTTPS and origin settings, and complete the production acceptance gates.
