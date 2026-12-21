# CampusOS

**One workspace for campus operations and student support.**

CampusOS brings attendance, exams, results, timetables, fees, documents and placements together. Students, faculty and administrators sign in to role-specific workflows. The Copilot and academic intervention tools support campus staff alongside those workflows.

[![CampusOS CI](https://github.com/PratikThisSide/CampusOS/actions/workflows/ci.yml/badge.svg)](https://github.com/PratikThisSide/CampusOS/actions/workflows/ci.yml)

[Explore campus workflows](#explore-campus-workflows) · [Run locally](#run-locally) · [Prepare a pilot](#prepare-a-pilot) · [Browse the research](research/README.md)

> **Pilot status:** CampusOS is under active development. Review the [production readiness report](smart-campus-erp/docs/PRODUCTION_READINESS.md) before connecting live institutional records.

## Explore campus workflows

Choose a role to see where to start.

<details>
<summary><strong>Student · Check your academic progress</strong></summary>

Review attendance, results, timetables, fee information and documents. Use the GPA simulator to explore possible outcomes, and follow placement opportunities from the student portal.

[Student guide](smart-campus-erp/docs/STUDENT_GUIDE.md) · [GPA simulator design](smart-campus-erp/docs/academic-recovery-simulator.md)

</details>

<details>
<summary><strong>Faculty · Manage your classes</strong></summary>

Review rosters, record attendance, enter marks and follow up on academic interventions. Use the faculty guide to see how assignments and department scope shape access.

[Faculty guide](smart-campus-erp/docs/FACULTY_GUIDE.md) · [Attendance workflow](smart-campus-erp/docs/attendance.md)

</details>

<details>
<summary><strong>Administration · Run campus operations</strong></summary>

Provision accounts, manage academic workflows, review finance and placement operations, and configure campus policy. Use the acceptance matrix to see what each module still needs before rollout.

[Administrator guide](smart-campus-erp/docs/ADMIN_GUIDE.md) · [Module acceptance matrix](smart-campus-erp/docs/MODULE_ACCEPTANCE_MATRIX.md)

</details>

<details>
<summary><strong>Engineering · Trace a request through CampusOS</strong></summary>

```mermaid
flowchart LR
    UI["React portal"] --> API["Spring Boot API"]
    API --> ERP["Academic and campus workflows"]
    API --> AI["Copilot and interventions"]
    ERP --> DB[("PostgreSQL")]
    AI --> DB
    AI -.-> Provider["Optional AI provider"]
```

The backend applies permissions to campus workflows. Academic records and GPA calculations remain under their domain services. Copilot tools use the available service and retrieval interfaces.

[Architecture](smart-campus-erp/docs/ARCHITECTURE.md) · [API reference](smart-campus-erp/docs/api.md) · [Security notes](smart-campus-erp/docs/SECURITY.md)

</details>

## Run locally

Use **Java 21**, **Maven 3.9+**, and **Node.js 20.19+**.

1. In `smart-campus-erp/backend`, follow the [development profile setup](smart-campus-erp/docs/DEPLOYMENT.md#local-development) to start the API on port **18080**.
2. In a second terminal, start the frontend:

   ```bash
   cd smart-campus-erp
   npm ci
   npm run dev -- --host 127.0.0.1
   ```

3. Open [the local portal](http://127.0.0.1:5173). Use the [demo setup guide](smart-campus-erp/docs/DEMO_SETUP.md) to provision local demo accounts.

## Prepare a pilot

Start with the [deployment guide](smart-campus-erp/docs/DEPLOYMENT.md) for PostgreSQL, Compose and administrator bootstrap. Use the [institutional acceptance checklist](smart-campus-erp/docs/INSTITUTIONAL_ACCEPTANCE.md) to record sign-off on data migration, role access, recovery and workflows before launch.

## Repository map

| Folder | Contents |
| --- | --- |
| [`smart-campus-erp/`](smart-campus-erp/README.md) | React portal, Spring Boot API, deployment configuration and operator guides |
| [`research/`](research/README.md) | Evaluation protocols, results, figures and manuscript versions |
| [`archive/`](archive/README.md) | Reference templates and archived tools |
| [`.github/workflows/`](.github/workflows/) | Frontend, backend and migration checks |
