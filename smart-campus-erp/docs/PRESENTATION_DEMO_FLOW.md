# Presentation demo flow

## Preparation

1. Start the local Compose stack using `docs/DEMO_SETUP.md`.
2. Confirm all three containers are healthy and open the local web URL.
3. Sign in with the synthetic role accounts. Admin may need one-time MFA setup.
4. Keep `.env.demo`, raw roster data, and private records off-screen.

## Suggested 6–8 minute walkthrough

1. **Dashboard:** show database-backed attendance KPIs, department breakdown, trend, and risk count. Explain that these are reproducible synthetic records.
2. **Student directory:** search by a synthetic enrollment number or name; show pagination and department filters.
3. **Attendance session:** open an existing session or create one as faculty; mark a sample present/absent and submit.
4. **Integrity:** show duplicate prevention and the saved attendance history.
5. **Analytics:** return to dashboard and explain recalculated percentages and at-risk identification.
6. **Privacy boundary:** state that the provided historical roster was not imported and facial recognition is a future integration, not a live feature.

## Evidence checklist

- Health endpoint returns `UP`.
- Login succeeds for the role being demonstrated.
- Session attendance records persist after page refresh.
- Dashboard values derive from the demo database.
- No authentication secret or real roster row is visible in the recording.

Do not claim production readiness, real biometric recognition, or institutional approval based on this local demonstration.
