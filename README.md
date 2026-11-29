# CampusOS 🎓
### Autonomous Smart Campus ERP & Academic Intelligence Platform

[![Java 21](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot 3](https://img.shields.io/badge/Spring_Boot-3.4.1-6DB33F?style=for-the-badge&logo=spring&logoColor=white)](https://spring.io/projects/spring-boot)
[![React 19](https://img.shields.io/badge/React-19-61DAFB?style=for-the-badge&logo=react&logoColor=black)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.8-3178C6?style=for-the-badge&logo=typescript&logoColor=white)](https://www.typescriptlang.org/)
[![Vite](https://img.shields.io/badge/Vite-6.3-646CFF?style=for-the-badge&logo=vite&logoColor=white)](https://vitejs.dev/)
[![Tailwind CSS 4](https://img.shields.io/badge/Tailwind_CSS-4.0-06B6D4?style=for-the-badge&logo=tailwindcss&logoColor=white)](https://tailwindcss.com/)
[![Google Gemini](https://img.shields.io/badge/Google_Gemini-3.5_Flash-4285F4?style=for-the-badge&logo=google&logoColor=white)](https://ai.google.dev/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg?style=for-the-badge)](LICENSE)

---

## 🌟 Executive Summary

**CampusOS** is an enterprise-grade Smart Campus Enterprise Resource Planning (ERP) platform coupled with an autonomous Academic Intelligence Plane. Built from the ground up to solve fragmentation, high latency, and administrative overhead in higher education institutions, CampusOS unifies daily academic operations with intelligent, automated student intervention pipelines.

Featuring a validated **Dual-Plane Architecture**, CampusOS separates high-throughput transactional ERP operations from sensitive AI-driven copilot queries, academic risk scoring, and policy-governed intervention finite-state machines.

```
       ┌─────────────────────────────────────────────────────────────┐
       │                       CampusOS Web UI                       │
       │          (React 19 + TypeScript + Tailwind CSS 4)           │
       └──────────────────────────────┬──────────────────────────────┘
                                      │ REST / WebSocket
       ┌──────────────────────────────▼──────────────────────────────┐
       │              CampusOS Operational Control Plane             │
       │    Spring Boot 3.4 · Security & RBAC · Browser CSRF Guard   │
       └──────────────┬──────────────────────────────┬───────────────┘
                      │                              │
         ┌────────────▼──────────┐      ┌────────────▼──────────┐
         │  ERP Service Domain   │      │ Academic Intelligence │
         │  · Students & Faculty │      │  · Gemini Flash Copilot│
         │  · Attendance Tracking│      │  · Sobol Risk Engine  │
         │  · Finance & Invoices │      │  · Vector RAG Storage │
         │  · Timetable & Exams  │      │  · Intervention FSM   │
         └────────────┬──────────┘      └────────────┬──────────┘
                      │                              │
       ┌──────────────▼──────────────────────────────▼──────────────┐
       │                       Persistence Layer                     │
       │          PostgreSQL 16 + pgvector / H2 In-Memory            │
       └─────────────────────────────────────────────────────────────┘
```

---

## ⚡ Key Highlights & Core Capabilities

### 🏛️ Operational Control Plane (Core ERP)
- **Student Information System (SIS):** Authoritative enrollment management, profile lifecycle, departmental allocations, and batch record ingestion.
- **Biometric & Classroom Attendance:** High-precision attendance sessions, per-course tracking, global & department trend aggregation, and automated risk threshold detection.
- **Examinations & Grade Engine:** Comprehensive assessment scheduling, GPA calculation, hall ticket allocation, and instant marksheet generation.
- **Campus Finance & Invoicing:** Dynamic fee structures, multi-installment payment tracking, scholarship waivers, receipt verification, and real-time fee collection analytics.
- **Timetable & Faculty Scheduling:** Conflict-free schedule allocation for lectures, labs, and faculty assignments across terms.
- **Official Document Storage:** Secure student credential repository, Bonafide generation, digital ID card issuance, and automated PDF verification with QR/verification codes.

### 🧠 Autonomous Academic Intelligence Plane
- **Embedded Campus Copilot:** Powered by Google Gemini 3.5 Flash & Gemini Embedding 2 for contextual institutional retrieval (RAG).
- **Proactive Early Warning System (EWS):** Real-time identification of at-risk students combining attendance patterns and course performance.
- **Role-Aware Tool Execution:** AI operations run with strict principal authorization—model responses never bypass database access controls or institutional privacy boundaries.
- **Dual-Layer Anti-IDOR Security:** Contextual security filters ensuring students and faculty only access permitted departmental and personal scopes.

---

## 🔬 Empirical Validation & Research

CampusOS is accompanied by empirical validation research and publication manuscripts located in [`/research`](research/) and [`/visuals`](visuals/):
- **Global Sensitivity Analysis:** Sobol sensitivity indexing quantifying variance across academic intervention weights.
- **Differential Privacy & k-Anonymity:** Empirical verification that institutional analytics preserve individual student privacy.
- **Fault-Tolerant Intervention FSM:** Formal verification of state transitions guiding student remediation.

---

## 🛠️ Technology Stack

| Layer | Technology | Details |
| :--- | :--- | :--- |
| **Frontend Framework** | **React 19** | Modern functional components, hooks, concurrent rendering |
| **Language** | **TypeScript 5.8** | Strict type-safety across all ERP domains |
| **Styling & Icons** | **Tailwind CSS 4 + Lucide** | Modern design system, dark mode, high contrast accessible UI |
| **Data Visualization** | **Recharts** | Interactive attendance trends, financial charts, grade distributions |
| **Build Tool** | **Vite 6** | Sub-second HMR and optimized production bundling |
| **Backend Framework**| **Spring Boot 3.4.1** | Enterprise Java REST API, Spring Security, Spring Data JPA |
| **Runtime** | **Java 21 LTS** | Virtual threads, record types, modern language capabilities |
| **AI / LLM Engine** | **Google Gemini API** | Gemini 3.5 Flash Lite + Gemini Embedding 2 (768 dimensions) |
| **Document Processing**| **Apache PDFBox** | Programmatic student marksheet and credential issuance |
| **Database** | **PostgreSQL / H2** | Production pgvector migration scripts + lightweight H2 dev mode |

---

## 🚀 Quick Start Guide

### Prerequisites
- **Java 21 LTS** (`openjdk 21` or Temurin)
- **Node.js 20+** and **npm**
- **Apache Maven 3.9+**
- *(Optional)* **Docker & Docker Compose** for containerized deployments

---

### Method 1: Local Development (Recommended)

#### 1. Clone the repository
```bash
git clone https://github.com/PratikThisSide/CampusOS.git
cd CampusOS/smart-campus-erp
```

#### 2. Configure Environment Secrets
Copy the template and set your API keys:
```bash
cp .env.example .env
```
*(Optional: Provide `GEMINI_API_KEY` in `.env` to enable AI Copilot features).*

#### 3. Run the Backend (Spring Boot)
On Windows (PowerShell):
```powershell
.\run-gemini-local.ps1
```
Or with Maven directly:
```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```
The API server starts at `http://localhost:18080`.

#### 4. Run the Frontend (Vite)
In a separate terminal:
```bash
cd smart-campus-erp
npm install
npm run dev
```
Open **[http://localhost:5173](http://localhost:5173)** in your browser.

---

### Method 2: Docker Compose Deployment

```bash
cd smart-campus-erp
docker-compose up --build -d
```
Services will launch:
- **Frontend / Web Proxy:** `http://localhost:15191`
- **Backend API:** `http://localhost:18091`
- **PostgreSQL Database:** Port `15491`

---

## 🔑 Pre-Configured Demo Credentials

In development mode (`dev` profile), synthetic institutional accounts are automatically seeded:

| Role | Username | Password | Access Scope |
| :--- | :--- | :--- | :--- |
| **Administrator** | `admin` | `admin123` | Institutional overview, user provisioning, policy configs |
| **Faculty** | `faculty1` | `faculty123` | Class roster, attendance marking, grading |
| **Student** | `student1` | `student123` | Personal attendance, fee ledger, documents, grades |

---

## 📂 Repository Layout

```
CampusOS/
├── smart-campus-erp/               # Full Application Source Code
│   ├── backend/                    # Spring Boot 3 API
│   │   ├── src/main/java/com/campus/erp/
│   │   │   ├── academic/           # Term, Section, Course management
│   │   │   ├── ai/                 # Gemini AI integration, Copilot tools & RAG
│   │   │   ├── attendance/         # Attendance sessions, stats & trend services
│   │   │   ├── auth/               # Security, JWT, MFA, RBAC & CSRF filters
│   │   │   ├── document/           # Official document storage & PDF verification
│   │   │   ├── exam/               # Examinations, hall tickets & grading
│   │   │   ├── faculty/            # Faculty records & allocations
│   │   │   ├── finance/            # Fee structures, waivers, invoices, payments
│   │   │   └── student/            # Student profiles & enrollment
│   │   ├── src/main/resources/     # Application configurations & Flyway migrations
│   │   └── pom.xml                 # Maven build dependencies
│   ├── src/                        # React 19 Frontend
│   │   ├── api/                    # Typed API client wrappers
│   │   ├── components/             # Reusable UI components & layouts
│   │   ├── context/                # Auth & Application state providers
│   │   ├── hooks/                  # Custom domain hooks
│   │   ├── pages/                  # Top-level view controllers
│   │   └── types/                  # TypeScript interface declarations
│   ├── docker-compose.yml          # Multi-container orchestration
│   ├── package.json                # Frontend dependencies
│   └── vite.config.ts              # Vite server & reverse-proxy configuration
├── research/                       # Empirical Research & Mathematical Validations
│   ├── figures/                    # Vector architecture diagrams & charts
│   ├── processed/                  # Processed Sobol, RAGAS, & privacy metrics
│   └── raw/                        # Raw experiment telemetry datasets
├── visuals/                        # High-resolution architectural blueprints
└── README.md                       # Repository documentation
```

---

## 🛡️ Security Architecture

1. **Strict Contextual Access Control (RBAC):** Every endpoint verifies role claims, user identifiers, and department-level ownership.
2. **Double-Submit / Origin Header CSRF Defense:** Enforced cross-origin request validation blocking unsolicited browser requests.
3. **Encrypted Credentials & MFA:** Argon2/BCrypt salted password hashing with optional multi-factor authentication (TOTP).
4. **Zero-Trust LLM Integration:** Prompts and context retrieved for Gemini AI undergo pre-sanitization; tools execute exclusively with caller permissions.

---

## 📄 License

This project is licensed under the [MIT License](LICENSE).
