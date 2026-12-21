<p align="center">
  <img src="docs/media/readme/cover/campusos.svg" alt="CampusOS-ERP for Colleges" width="1160">
</p>

# CampusOS-ERP for Colleges

CampusOS-ERP for Colleges connects academic records, campus operations, and student support in one role-aware portal. Students follow their progress, faculty manage their classes, and campus teams coordinate services across departments.

[![CampusOS CI](https://github.com/PratikThisSide/CampusOS/actions/workflows/ci.yml/badge.svg)](https://github.com/PratikThisSide/CampusOS/actions/workflows/ci.yml)

[Explore by role](#explore-by-role) · [See a workflow](#follow-a-workflow) · [Browse the research](#research-gallery) · [Run locally](#run-locally)

## Explore by role

| Student | Faculty | Campus operations |
| :---: | :---: | :---: |
| [![Student portal: track your progress](docs/media/readme/roles/student.svg)](smart-campus-erp/docs/STUDENT_GUIDE.md) | [![Faculty portal: run your classes](docs/media/readme/roles/faculty.svg)](smart-campus-erp/docs/FACULTY_GUIDE.md) | [![Administration: manage campus services](docs/media/readme/roles/operations.svg)](smart-campus-erp/docs/ADMIN_GUIDE.md) |
| Attendance, grades, fees, and career opportunities | Rosters, attendance, marks, and interventions | Accounts, academic policy, and service workflows |

## What CampusOS brings together

![Six capability areas: academic records, teaching operations, finance, documents, placement, and student support](docs/media/readme/diagrams/capability-map.svg)

[Browse the module acceptance matrix](smart-campus-erp/docs/MODULE_ACCEPTANCE_MATRIX.md)

## Follow a workflow

Open a walkthrough to see where a real campus task starts, what the system does, and what you can inspect in the repository.

<details open>
<summary><strong>Placement · From finding a drive to tracking an application</strong></summary>

![Placement walkthrough: find a drive, check eligibility, track application](docs/media/readme/diagrams/trace-placement.svg)

A student reviews upcoming drives and available eligibility information. Placement staff manage drives, applications, and offers through the placement workflows.

[Student guide](smart-campus-erp/docs/STUDENT_GUIDE.md) · [Placement frontend](smart-campus-erp/src/pages/PlacementPage.tsx)

</details>

<details>
<summary><strong>Student portal · Check attendance before the next class</strong></summary>

![Student walkthrough: sign in, open attendance, review your record](docs/media/readme/diagrams/trace-student.svg)

A student signs in to see their attendance, grades, and timetable. The GPA simulator lets them explore scenarios without changing official results.

[Attendance workflow](smart-campus-erp/docs/attendance.md) · [GPA simulator](smart-campus-erp/docs/academic-recovery-simulator.md)

</details>

<details>
<summary><strong>AI Copilot · Follow the request from question to answer</strong></summary>

![AI walkthrough: ask a question, resolve caller scope, review the answer](docs/media/readme/diagrams/trace-ai.svg)

The Copilot can use scoped tools and retrieval. Its available actions and data depend on backend permissions and the configured provider.

[Copilot frontend](smart-campus-erp/src/pages/CopilotPage.tsx) · [Security notes](smart-campus-erp/docs/SECURITY.md)

</details>

<details>
<summary><strong>Engineering · Trace both paths through the system</strong></summary>

```mermaid
flowchart LR
    UI["React portal"] --> API["Spring Boot API"]
    API --> ERP["Academic and campus services"]
    API --> AI["Copilot and interventions"]
    ERP --> DB[("PostgreSQL")]
    AI --> DB
    AI -.-> Provider["Optional AI provider"]
```

[Architecture](smart-campus-erp/docs/ARCHITECTURE.md) · [API reference](smart-campus-erp/docs/api.md)

</details>

## Research gallery

| System design | Academic interventions |
| :---: | :---: |
| [![Illustration of the operational and advisory planes](research/figures/fig1_dual_plane_architecture.svg)](research/figures/fig1_dual_plane_architecture.svg) | [![State diagram for academic interventions](research/figures/fig5_intervention_fsm.svg)](research/figures/fig5_intervention_fsm.svg) |
| Explore the architecture | Follow the intervention lifecycle |

[Research index](research/README.md) · [Revised manuscript](research/manuscripts/revised/CampusOS_Bounded_Evaluation_Revised.pdf) · [Evidence and limitations](research/manuscripts/revised/CampusOS_REVISION_SUMMARY.md)

## Run locally

Use **Java 21**, **Maven 3.9+**, and **Node.js 20.19+**.

1. In `smart-campus-erp/backend`, follow the [development profile setup](smart-campus-erp/docs/DEPLOYMENT.md#local-development) to start the API on port **18080**.
2. In a second terminal, start the frontend.

   ```bash
   cd smart-campus-erp
   npm ci
   npm run dev -- --host 127.0.0.1
   ```

3. Open the [local portal](http://127.0.0.1:5173). Follow the [demo setup guide](smart-campus-erp/docs/DEMO_SETUP.md) to provision demo accounts.

## Prepare a pilot

CampusOS is under active development. Before connecting live institutional records, review [production readiness](smart-campus-erp/docs/PRODUCTION_READINESS.md), configure a staging environment with the [deployment guide](smart-campus-erp/docs/DEPLOYMENT.md), and record sign-off using the [institutional acceptance checklist](smart-campus-erp/docs/INSTITUTIONAL_ACCEPTANCE.md).

## Repository map

| Folder | Contents |
| --- | --- |
| [`smart-campus-erp/`](smart-campus-erp/README.md) | Application, deployment configuration, and operator guides |
| [`docs/media/readme/`](docs/media/readme/) | Project cover, role illustrations, and workflow diagrams |
| [`research/`](research/README.md) | Evaluation methods, artifacts, figures, and manuscripts |
| [`archive/`](archive/README.md) | Historical templates and standalone utilities |
| [`.github/workflows/`](.github/workflows/) | Frontend, backend, and database migration checks |
