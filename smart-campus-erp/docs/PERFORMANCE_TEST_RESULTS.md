# CampusOS performance test results

Assessment date: 2026-11-11  
Result: **Not measured**

No load test has been run. CampusOS has not been shown to support 200 concurrent users or 660 registered users.

## Environment used for functional smoke

- Windows 11
- Java 21.0.12 and Spring Boot 3.4.1
- H2 in-memory development profile
- Vite 6.4.3 frontend
- Docker Desktop engine unavailable
- Production PostgreSQL/Flyway path not exercised

These conditions are not representative of a production load test.

## Required test before a capacity claim

Run a repeatable test against the intended PostgreSQL deployment with production-like indexes, connection-pool settings, reverse proxy and resource limits. Use isolated synthetic data for the target 660 accounts and concurrent workloads. Record client concurrency, request mix, duration, p50/p95/p99 latency, throughput, HTTP error rate, database pool utilization, CPU/memory, slow queries and server-side errors.

Required workloads from the execution directive:

- Student dashboard, attendance, results and timetable reads
- Faculty dashboard reads and attendance updates
- Administrative analytics and student search
- Intervention create/update operations
- Mixed concurrent reads and writes

Do not use H2 measurements or a frontend-only benchmark as evidence for the 200-user target.
