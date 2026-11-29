# Smart Campus ERP (CampusOS Core) 🏛️

[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4.1-6DB33F?style=flat-square&logo=spring&logoColor=white)](https://spring.io)
[![React](https://img.shields.io/badge/React-19.1-61DAFB?style=flat-square&logo=react&logoColor=black)](https://react.dev)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.8-3178C6?style=flat-square&logo=typescript&logoColor=white)](https://www.typescriptlang.org/)
[![Vite](https://img.shields.io/badge/Vite-6.3-646CFF?style=flat-square&logo=vite&logoColor=white)](https://vitejs.dev)
[![Google Gemini](https://img.shields.io/badge/Gemini-3.5_Flash-4285F4?style=flat-square&logo=google&logoColor=white)](https://ai.google.dev)

The operational core of **CampusOS** — a unified full-stack academic resource planning system with autonomous intelligence capabilities.

---

## 🏗️ System Architecture

```
                  ┌───────────────────────────────┐
                  │    React 19 Single Page App   │
                  │   Tailwind CSS 4 · Recharts   │
                  └───────────────┬───────────────┘
                                  │ HTTP / JSON
                                  │ (Vite Proxy: /api -> :18080)
                  ┌───────────────▼───────────────┐
                  │   Spring Boot 3 API Server    │
                  │    Port: 18080 (Dev Profile)  │
                  └───────┬───────────────┬───────┘
                          │               │
     ┌────────────────────▼─────┐   ┌─────▼────────────────────┐
     │  Enterprise ERP Services │   │   Gemini AI Copilot      │
     │  · Attendance Tracking   │   │   · Contextual RAG       │
     │  · Financial Ledgers     │   │   · Tool Invocations     │
     │  · Examinations & Grades │   │   · Risk Predictions     │
     │  · Official Documents    │   │   · Vector Embeddings    │
     └────────────────────┬─────┘   └─────┬────────────────────┘
                          │               │
                  ┌───────▼───────────────▼───────┐
                  │        Persistence Layer      │
                  │  H2 (Dev) / PostgreSQL (Prod) │
                  └───────────────────────────────┘
```

---

## 🚀 Getting Started

### 1. Requirements
- **JDK 21 LTS** (Eclipse Temurin / OpenJDK 21)
- **Node.js 20+** & **npm**
- **Maven 3.9+**

### 2. Configure Environment
Copy `.env.example` to `.env`:
```bash
cp .env.example .env
```

| Variable | Description | Default (Dev) |
| :--- | :--- | :--- |
| `PORT` | Backend server port | `18080` |
| `JWT_SECRET` | 256-bit secret for signing access & refresh tokens | Auto-configured |
| `AI_ENABLED` | Enable Gemini AI Copilot | `true` |
| `GEMINI_API_KEY` | Google Gemini Developer API key | `(Your Key)` |
| `GEMINI_MODEL` | Gemini LLM model | `gemini-3.5-flash-lite` |
| `EMBEDDING_PROVIDER` | Vector embedding engine | `gemini` |
| `GEMINI_EMBEDDING_MODEL`| Embedding model | `gemini-embedding-2` |
| `EMBEDDING_DIMENSION` | Vector dimensions | `768` |

### 3. Start Backend
Run using the provided PowerShell helper (Windows):
```powershell
.\run-gemini-local.ps1
```
Or start via Maven directly:
```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```
Backend health check is accessible at `http://localhost:18080/actuator/health`.

### 4. Start Frontend
In a separate terminal:
```bash
npm install
npm run dev
```
Navigate to **[http://localhost:5173](http://localhost:5173)**.

---

## 🔐 Pre-Seeded Demo Accounts

In `dev` profile mode, synthetic accounts are seeded on boot:

| Role | Username | Password |
| :--- | :--- | :--- |
| **Administrator** | `admin` | `admin123` |
| **Faculty** | `faculty1` | `faculty123` |
| **Student** | `student1` | `student123` |

---

## 📡 API Endpoint Overview

| Domain | Base Path | Key Operations |
| :--- | :--- | :--- |
| **Auth** | `/api/v1/auth` | `/login`, `/logout`, `/refresh`, `/me`, `/mfa/setup` |
| **Attendance** | `/api/v1/attendance` | `/dashboard/stats`, `/dashboard/trend`, `/sessions`, `/records` |
| **Students** | `/api/v1/students` | `/`, `/{id}`, `/summary`, `/search` |
| **Finance** | `/api/v1/finance` | `/dashboard`, `/structures`, `/invoices`, `/payments`, `/waivers` |
| **Examinations**| `/api/v1/exams` | `/schedules`, `/results`, `/hall-tickets`, `/analytics` |
| **Timetable** | `/api/v1/timetable` | `/slots`, `/faculty/{id}`, `/section/{id}` |
| **Documents** | `/api/v1/documents` | `/upload`, `/verify/{code}`, `/download/{id}`, `/bonafide` |
| **AI Copilot** | `/api/v1/ai` | `/chat`, `/health`, `/tools/execute` |

---

## 🧪 Verification & Testing

- **Frontend Typecheck:**
  ```bash
  npm run typecheck
  ```
- **Frontend Linter:**
  ```bash
  npm run lint
  ```
- **Frontend Production Build:**
  ```bash
  npm run build
  ```
- **Backend Build & Unit Tests:**
  ```bash
  cd backend
  mvn clean test
  ```

---

## 🐳 Docker Container Orchestration

To run the complete production-like stack with PostgreSQL and pgvector:
```bash
docker-compose up --build -d
```
Stop containers:
```bash
docker-compose down
```
