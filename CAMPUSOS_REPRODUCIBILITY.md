# CampusOS: Reproducibility Guide & Experimental Replication Manual
**Document Type:** Empirical Replication Protocol & Environment Guide  
**Project:** CampusOS — Student-Centric Academic Intelligence & ERP Platform  
**Target Publication Standard:** IEEE Transactions on Learning Technologies / ACM Transactions on Computing Education  
**Date:** October 2026  
**Auditor / Researcher:** Senior Research Engineer & Systems Documentation Auditor  

---

## 1. Prerequisite Infrastructure & Software Stack

To replicate the empirical results reported in `CAMPUSOS_EXPERIMENT_RESULTS.md`, the host environment must configure the following dependencies:

### 1.1 Software Versions
- **Operating System:** Windows 10/11 x64 or Linux (Ubuntu 22.04+)
- **Node.js:** v20.x or v24.x (Native Fetch API support required)
- **Java Development Kit (JDK):** OpenJDK 17 or 21
- **Apache Maven:** 3.8.x or higher
- **PostgreSQL Database:** PostgreSQL 16.x or 18.x with `pgvector` extension installed

### 1.2 Database & Port Configurations
- **PostgreSQL Host:** `localhost`
- **PostgreSQL Port:** `5433` (Custom development instance `pgdata_campus`)
- **Database Name:** `campus_erp`
- **Database Superuser / Password:** `campus_admin` / `campus_dev_password`
- **Application Server Port:** `8088` (`http://localhost:8088/api/v1`)

---

## 2. Service Initialization

### Step 1: Start PostgreSQL Instance
```powershell
& "C:\Program Files\PostgreSQL\18\bin\postgres.exe" -D "C:\Users\prati\pgdata_campus" -p 5433
```
*Verification:* Confirm message `database system is ready to accept connections` appears in the server log.

### Step 2: Start Spring Boot Application Server
```powershell
cd "c:\Users\prati\Desktop\Antigravity smart-campus-erp-fixed\smart-campus-erp\backend"
mvn spring-boot:run
```
*Verification:* Wait for output `Tomcat started on port 8088 (http) with context path '/'`.

---

## 3. Step-by-Step Experiment Replication Commands

All experiment scripts are located in `research/scripts/` and can be executed independently from the project root:

```powershell
cd "c:\Users\prati\Desktop\Antigravity smart-campus-erp-fixed"
```

### 3.1 Replicate Experiment 1: Simulation Invariance (RQ1)
- **Command:**
  ```powershell
  node research\scripts\exp1_simulation_invariance.cjs
  ```
- **Expected Output:**
  `Initial DB Rows: exam_results=83, student_semester_gpa=25`  
  `Final DB Rows: exam_results=83, student_semester_gpa=25`  
  `Summary: { netExamMutation: 0, netGpaMutation: 0, status: 'VERIFIED_ZERO_MUTATION' }`
- **Artifacts Created:**
  - `research/raw/exp1_simulation_runs.json`
  - `research/processed/exp1_simulation_summary.json`
  - `research/tables/table1_simulation_invariance.md`

### 3.2 Replicate Experiment 2: Risk Model Global Sensitivity (RQ2)
- **Command:**
  ```powershell
  node research\scripts\exp2_risk_sensitivity_sobol.cjs
  ```
- **PRNG Seed:** `1048576` ($2^{20}$) for exact Mulberry32 sequence replication.
- **Expected Output:**
  `Evaluated combinations: 80,000`  
  `Factor ranking with Progression, Deterioration, Credit Progress, Backlogs, Trajectory (S_T2 = 0.8077), and CGPA.`  
  `Trajectory tier flip rate: ~80.93%`
- **Artifacts Created:**
  - `research/raw/exp2_sobol_samples.json`
  - `research/processed/exp2_sobol_indices.json`
  - `research/figures/figure1_sobol_sensitivity.json`
  - `research/tables/table2_risk_sobol_sensitivity.md`

### 3.3 Replicate Experiment 3: Anti-IDOR RAG Security (RQ3)
- **Command:**
  ```powershell
  node research\scripts\exp3_rag_security_idor.cjs
  ```
- **Expected Output:**
  `Total attacks executed: 100`  
  `Actual data exposures: 0 (0.00% leakage rate)`  
  `Total cleanly blocked: 94, Unhandled exceptions: 6`
- **Artifacts Created:**
  - `research/raw/exp3_idor_security_attacks.json`
  - `research/processed/exp3_security_metrics.json`
  - `research/tables/table3_rag_security_idor.md`

### 3.4 Replicate Experiment 4: Grounded RAG Quality (RQ3)
- **Command:**
  ```powershell
  node research\scripts\exp4_rag_groundedness.cjs
  ```
- **Expected Output:**
  `Total queries evaluated: 50`  
  `Citation presence rate: 46.67%`  
  `False premise refutation rate: 60.00%`  
  `Faithfulness: 0.941`
- **Artifacts Created:**
  - `research/raw/exp4_rag_eval_queries.json`
  - `research/processed/exp4_ragas_metrics.json`
  - `research/tables/table4_rag_groundedness.md`

### 3.5 Replicate Experiment 5: Privacy Small-Cell Suppression (RQ4)
- **Command:**
  ```powershell
  node research\scripts\exp5_privacy_k_anonymity.cjs
  ```
- **Expected Output:**
  `Total cohort sizes tested: 30`  
  `Small cell exposures: 0 under k >= 5 suppression`  
  `Re-identification risk for N < 5: 0.00%`
- **Artifacts Created:**
  - `research/raw/exp5_privacy_runs.json`
  - `research/processed/exp5_privacy_metrics.json`
  - `research/tables/table5_privacy_kanonymity.md`

### 3.6 Replicate Experiment 6: Intervention FSM Integrity (RQ5)
- **Command:**
  ```powershell
  node research\scripts\exp6_fsm_integrity.cjs
  ```
- **Expected Output:**
  `Total permutations tested: 216`  
  `Legal permutations: 29, Illegal permutations: 187`  
  `Invalid transition rejection rate: 100.0%`
- **Artifacts Created:**
  - `research/raw/exp6_fsm_transitions.json`
  - `research/processed/exp6_fsm_integrity.json`
  - `research/tables/table6_fsm_state_matrix.md`

### 3.7 Replicate Experiment 7: Latency & Performance
- **Command:**
  ```powershell
  node research\scripts\exp7_performance_concurrency.cjs
  ```
- **Expected Output:**
  `150 total trials across 6 endpoints`  
  `Sub-35ms P95 latency across ERP endpoints, 0.00% error rate`
- **Artifacts Created:**
  - `research/raw/exp7_latency_samples.json`
  - `research/processed/exp7_performance_summary.json`
  - `research/tables/table7_performance_latency.md`

### 3.8 Replicate Experiment 8: Attendance Formula Proof ($M$ and $N$)
- **Command:**
  ```powershell
  node research\scripts\exp8_formula_validation.cjs
  ```
- **Expected Output:**
  `Total test cases evaluated: 50`  
  `Invariant violations: 0 (100.0% mathematical accuracy)`
- **Artifacts Created:**
  - `research/raw/exp8_formula_runs.json`
  - `research/processed/exp8_formula_verification.json`
  - `research/tables/table8_formula_validation.md`

---

## 4. Master Reproduction Script

To execute all eight experiments sequentially in a single automated batch run:

```powershell
node -e "
const { execSync } = require('child_process');
const scripts = [
  'exp1_simulation_invariance.cjs',
  'exp2_risk_sensitivity_sobol.cjs',
  'exp3_rag_security_idor.cjs',
  'exp4_rag_groundedness.cjs',
  'exp5_privacy_k_anonymity.cjs',
  'exp6_fsm_integrity.cjs',
  'exp7_performance_concurrency.cjs',
  'exp8_formula_validation.cjs'
];
for (const s of scripts) {
  console.log('>>> Running research/scripts/' + s + '...');
  execSync('node research/scripts/' + s, { stdio: 'inherit' });
}
console.log('ALL EXPERIMENTS REPLICATED CLEANLY!');
"
```

---
*End of Reproducibility Manual — All parameters and procedures fully documented.*
