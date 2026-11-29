# CampusOS: Stage 6 Experiment-to-Manuscript Results Map

**Document Version:** 1.0  
**Phase:** STAGE 6 Companion Artifact  
**Purpose:** Maps every empirical experiment, test harness, raw data file, and audited metric to its exact location in the Stage 7 manuscript.

---

## Complete Experiment Mapping

| Exp ID | Research Focus | Primary RQ | Test Script | Raw Data File | Processed Summary File | Manuscript Section | Designated Tables | Designated Figures | Target Claims Grounded |
| :---: | :--- | :---: | :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| **Exp 1** | In-Memory GPA Simulation & Ledger Invariance | **RQ1** | `exp1_simulation_invariance.cjs` | `exp1_simulation_runs.json` | `exp1_simulation_summary.json` | **Section VII-A** | **Table VIII** | — | **C1, C2** (Invariance & Ephemeral Simulation) |
| **Exp 2** | Academic Risk Sensitivity & Trajectory Flip Rate | **RQ2** | `exp2_risk_sensitivity_sobol.cjs` | `exp2_sobol_samples.json` | `stage6_reanalysis_sobol_ci.json` | **Section VII-B** | **Table IX** | **Fig. 6** | **C3** (Dynamic Velocity Trigger) |
| **Exp 3** | Multi-Tenant Authorization & Anti-IDOR Penetration | **RQ3** | `exp3_rag_security_idor.cjs` | `exp3_idor_security_attacks.json` | `exp3_security_metrics.json` | **Section VII-C** | **Table X** | **Fig. 3** | **C4** (Pre-Retrieval Authorization & Scoping) |
| **Exp 4** | Grounded Advisory RAG & RAGAS Benchmarking | **RQ4** | `exp4_rag_groundedness.cjs` | `exp4_rag_eval_queries.json` | `exp4_ragas_metrics.json` | **Section VII-D** | **Table XI** | — | **C1, C4** (Citation Faithfulness & Abstention Gap) |
| **Exp 5** | Privacy-Preserving Cohort Benchmarking ($k$-Anonymity) | **RQ5** | `exp5_privacy_k_anonymity.cjs` | `exp5_privacy_runs.json` | `exp5_privacy_metrics.json` | **Section VII-E** | **Table XII** | — | **C5** (Deterministic Small-Cell Suppression) |
| **Exp 6** | Finite State Machine Intervention Lifecycle | **RQ6** | `exp6_fsm_integrity.cjs` | `exp6_fsm_transitions.json` | `exp6_fsm_integrity.json` | **Section VII-F** | **Table V** | **Fig. 5** | **C6** (Role Separation & Terminal Invariance) |
| **Exp 7** | System Response Latency & Endpoint Concurrency | **RQ7** | `exp7_performance_concurrency.cjs` | `exp7_latency_samples.json` | `exp7_performance_summary.json` | **Section VII-G** | **Table XIII** | **Fig. 7** | **C1, C5** (Single-Node Latency Profile) |
| **Exp 8** | Analytical Attendance Margin & Recovery Invariants | **RQ8** | `exp8_formula_validation.cjs` | `exp8_formula_runs.json` | `exp8_formula_verification.json` | **Section VII-H** | — | — | **C7** (Closed-Form Analytical Proofs) |

---
*End of Results Map.*
