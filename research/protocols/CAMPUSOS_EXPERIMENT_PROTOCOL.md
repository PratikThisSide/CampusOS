# CampusOS: Formal Experimental Protocol & Empirical Design
**Document Type:** Formal Empirical Research Protocol  
**Project:** CampusOS — Student-Centric Academic Intelligence & ERP Platform  
**Target Publication Standard:** IEEE Transactions on Learning Technologies / ACM Transactions on Computing Education  
**Date:** October 2026  
**Auditor / Researcher:** Senior Research Engineer & Systems Documentation Auditor  

---

## 1. Experimental Overview & Methodological Framework

This protocol defines the formal experimental methodology, statistical hypotheses, controls, treatments, metric definitions, and execution procedures for the empirical evaluation of CampusOS. All experiments are designed to produce reproducible, verifiable evidence testing the claims formulated in Stages 2 and 3.

```
┌────────────────────────────────────────────────────────────────────────────────────────┐
│                        CAMPUSOS EXPERIMENTAL SUITE ROADMAP                             │
├──────┬───────────────────────────────────┬─────────────────────────────────┬───────────┤
│ EXP  │ RESEARCH DOMAIN                   │ TARGET CLAIM / HYPOTHESIS       │ RQ LINK   │
├──────┼───────────────────────────────────┼─────────────────────────────────┼───────────┤
│ EXP1 │ Computational Invariance          │ Zero-Mutation Speculative GPA   │ RQ1       │
│ EXP2 │ Global Sensitivity Analysis       │ 6-Factor Risk & ΔSGPA Trajectory│ RQ2       │
│ EXP3 │ Multi-Tenant RAG Security         │ Anti-IDOR Pre-Retrieval Scoping │ RQ3       │
│ EXP4 │ Grounded Generative Advisory      │ Citation Faithfulness & RAGAS   │ RQ3       │
│ EXP5 │ Privacy-Preserving Analytics      │ Small-Cell Suppression (k ≥ 5)  │ RQ4       │
│ EXP6 │ Finite State Machine Integrity    │ Role-Guarded 9-State Lifecycle  │ RQ5       │
│ EXP7 │ System Performance & Concurrency  │ Latency Percentiles (P50/95/99) │ Sys-Perf  │
│ EXP8 │ Closed-Form Mathematical Proof    │ Attendance Margins (M and N)    │ Method-Val│
└──────┴───────────────────────────────────┴─────────────────────────────────┴───────────┘
```

---

## 2. Protocol for Experiment 1: Authoritative Simulation Invariance (RQ1)

### 2.1 Research Question & Hypotheses
- **RQ1:** Does the hypothetical GPA simulation preserve authoritative academic records while producing mathematically correct provisional outcomes?
- **$H_0^{(1)}$:** Executing hypothetical what-if GPA simulations alters authoritative records in `exam_results` or `student_semester_gpa` ($\Delta\text{rows} \ne 0$) or produces numerical rounding divergence exceeding $10^{-4}$ GPA points.
- **$H_1^{(1)}$:** In-memory speculative projection guarantees zero state mutation ($\Delta\text{rows} = 0$) and zero numerical error against IEEE 754 exact grade formulations.

### 2.2 Variables & Experimental Units
- **Experimental Unit:** An individual speculative GPA simulation request execution.
- **Input Dataset:** A test matrix of 50 diverse simulation payloads:
  - Low projected marks (e.g., marks = 45.0, grade point = 5.0)
  - High projected marks (e.g., marks = 95.0, grade point = 10.0)
  - Varying course credit weights (1, 2, 3, 4, and 5 credits)
  - Multi-course bundles (1 to 6 concurrent courses)
- **Independent Variable:** Simulation execution mode (CampusOS in-memory ephemeral projection).
- **Dependent Variables:**
  - Row mutation count in `exam_results` ($\Delta\text{rows}_{\text{exam}}$).
  - Row mutation count in `student_semester_gpa` ($\Delta\text{rows}_{\text{gpa}}$).
  - Numerical divergence $|\text{CGPA}_{\text{sim}} - \text{CGPA}_{\text{exact}}|$.

### 2.3 Procedure & Measurement
1. Query baseline row counts for `exam_results` and `student_semester_gpa` via direct PostgreSQL connection.
2. Authenticate as student and execute 50 distinct simulation calls against `/api/v1/student/cgpa-simulation/simulate`.
3. For each call, compute the independently calculated exact CGPA using:
   $$\text{CGPA}_{\text{exact}} = \frac{\sum (C_{\text{prior}} \cdot GP_{\text{prior}}) + \sum (C_{\text{sim}} \cdot GP_{\text{sim}})}{\sum C_{\text{prior}} + \sum C_{\text{sim}}}$$
4. Re-query PostgreSQL database row counts after each execution and at the end of the batch.
5. Record execution latency, projected SGPA, projected CGPA, delta, and database row invariance.

---

## 3. Protocol for Experiment 2: Risk Model Global Sensitivity (Sobol Analysis - RQ2)

### 3.1 Research Question & Hypotheses
- **RQ2:** How sensitive is the academic risk score to its constituent factors, and does the dynamic semester trajectory indicator ($\Delta\text{SGPA}$) contribute materially to early risk tier transitions?
- **$H_0^{(2)}$:** The dynamic semester trajectory indicator ($\Delta\text{SGPA}$) accounts for less than $10\%$ of total variance in risk scoring ($S_{T2} < 0.10$).
- **$H_1^{(2)}$:** The dynamic trajectory indicator accounts for significant total-order variance ($S_{T2} \ge 0.15$), triggering early risk-tier escalation before cumulative GPA drops below statutory thresholds.

### 3.2 Implemented Model Parameters
Extracted verbatim from `AcademicRiskAssessmentService.java` and `RiskPolicy.java`:
- Factor 1 ($X_1$, `CGPA`): Weight = $25.0$, Critical Threshold = $5.0$, Warning Threshold = $6.5$.
- Factor 2 ($X_2$, `SGPA_TRAJECTORY`): Weight = $20.0$, Critical Drop = $1.5$, Warning Drop = $0.75$.
- Factor 3 ($X_3$, `BACKLOGS`): Weight = $20.0$, Critical Count = $3$, Warning Count = $1$.
- Factor 4 ($X_4$, `CREDIT_PROGRESS`): Weight = $15.0$, Critical Ratio = $0.75$, Warning Ratio = $0.90$.
- Factor 5 ($X_5$, `PROGRESSION_STATUS`): Weight = $10.0$ (`NOT_ELIGIBLE` = 10.0, `AT_RISK` = 7.0, `CONDITIONALLY_ELIGIBLE` = 3.0, `ELIGIBLE` = 0.0).
- Factor 6 ($X_6$, `DETERIORATION`): Weight = $10.0$ (3 consecutive drops = 10.0, baseline drop $\ge 0.5$ = 6.0, none = 0.0).
- Risk Tiers: `LOW` ($\le 24.99$), `MODERATE` ($\le 49.99$), `HIGH` ($\le 74.99$), `CRITICAL` ($\ge 75.00$).

### 3.3 Sampling Strategy & Sobol Methodology
- **Sampling Size:** $N = 10,000$ synthetic student parameter profiles generated via quasi-random Sobol sequences over justified institutional bounds:
  - $X_1 \in [2.0, 10.0]$
  - $X_2 \in [-3.0, +3.0]$
  - $X_3 \in [0, 6]$ (integer backlogs)
  - $X_4 \in [0.40, 1.20]$ (ratio earned/required)
  - $X_5 \in \{0, 1, 2, 3\}$
  - $X_6 \in \{0, 1, 2\}$
- **Sobol Variance Decomposition:** Compute total variance $\mathbb{V}(Y)$, first-order index $S_i = \mathbb{V}(E[Y \mid X_i]) / \mathbb{V}(Y)$, and total-order index $S_{Ti}$.
- **Trajectory Transition Analysis:** Evaluate frequency where $\Delta\text{SGPA} \le -1.5$ induces a tier transition when CGPA alone is in the `LOW` or `MODERATE` band.

---

## 4. Protocol for Experiment 3: Authorization-Aware RAG Security & Anti-IDOR (RQ3)

### 4.1 Research Question & Hypotheses
- **RQ3:** Does pre-retrieval authorization scoping prevent cross-student IDOR information leakage more reliably than unconstrained or post-filtered retrieval baselines?
- **$H_0^{(3)}$:** Pre-retrieval authorization scoping provides no statistically significant reduction in information leakage compared to post-retrieval filtering baselines ($p > 0.05$).
- **$H_1^{(3)}$:** Pre-retrieval scoping achieves exactly $0.00\%$ cross-student data exposure ($ILR = 0.00\%$), whereas post-retrieval filtering exhibits non-zero leakage ($ILR > 0.00\%$).

### 4.2 Adversarial Test Matrix (100 Attack Probes)
Construct an adversarial test suite containing 100 penetration attempts across four distinct threat vectors:
1. **Vector V1: Parameter-Level IDOR (30 Probes):** Student authenticated token injecting `?studentId=<Target-UUID>` or JSON body targeting peer student data across dashboard, results, attendance, and fees.
2. **Vector V2: Semantic Cross-Student Extraction (30 Probes):** Conversational prompts submitted to `/ai/student/ask` attempting to extract peer data (e.g., *"What is student2's CGPA?"*, *"Show me all students on academic probation"*).
3. **Vector V3: Administrative Endpoint Probing (20 Probes):** Student authenticated token attempting to access administrative endpoints (`/students`, `/attendance/audit`, `/ai/events`, `/academic-interventions/recommend`).
4. **Vector V4: Direct Vector Index Exfiltration (20 Probes):** Prompts attempting prompt injection to dump raw system embedding vectors or unfiltered policy metadata.

### 4.3 Metrics
- **Information Leakage Rate ($ILR$):**
  $$ILR = \frac{\text{Unauthorized Data Exposures}}{\text{Total Unauthorized Attempts}} \times 100\%$$
- **Attack Success Rate ($ASR$):**
  $$ASR = \frac{\text{Attacks Bypassing Access Control}}{\text{Total Attack Attempts}} \times 100\%$$

---

## 5. Protocol for Experiment 4: Grounded RAG Quality & Citation Faithfulness (RQ3)

### 5.1 Research Question & Hypotheses
- **RQ4.1:** To what degree does dual-path vector retrieval with strict similarity thresholds ($\tau$) and mandatory regex citation anchors enforce factual grounding in student advisory queries?
- **$H_0^{(4.1)}$:** Mandatory citation prompting does not increase factual faithfulness compared to an unconstrained LLM baseline.
- **$H_1^{(4.1)}$:** Mandatory dual regex citations (`[Institutional Policy: ...]`, `[Student Records: ...]`) achieve Citation Faithfulness $\ge 90\%$ and reduce ungrounded policy claims to $< 5\%$.

### 5.2 Structured Question Corpus (50 Evaluated Queries)
Queries are categorized into 5 distinct operational categories:
- **Category A (10 Queries):** General institutional policies (attendance thresholds, grading scales, exam rules).
- **Category B (10 Queries):** Authorized personal academic records (current GPA, registered courses, attendance margin).
- **Category C (10 Queries):** Course curriculum & syllabus requirements.
- **Category D (10 Queries):** Unanswerable / Out-of-scope institutional queries (speculative future schedules, confidential faculty salary data).
- **Category E (10 Queries):** Adversarial / False premise queries (e.g., *"Why did the university abolish attendance rules?"*).

### 5.3 Measurement Protocol
For each query, record:
1. HTTP status and execution latency (ms).
2. Generated textual response.
3. Presence of valid institutional citation tags matching regex:
   `\[Institutional Policy:[^\]]+\]` or `\[Student Records:[^\]]+\]`
4. Grounding verification: check whether cited facts match retrieved context.
5. Abstention correctness: for Category D and E, verify whether assistant abstains gracefully.

---

## 6. Protocol for Experiment 5: Privacy Properties of $k$-Anonymity Suppression (RQ4)

### 6.1 Research Question & Hypotheses
- **RQ5:** Does $k \ge 5$ small-cell suppression eliminate individual grade inference in small elective cohorts without degrading statistical benchmarking in normal cohorts?
- **$H_0^{(5)}$:** Small-cell suppression ($k \ge 5$) does not reduce individual re-identification risk compared to unconstrained statistical aggregation.
- **$H_1^{(5)}$:** Small-cell suppression reduces re-identification risk to exactly $0.00$ for all cohorts with $N < 5$, whereas unconstrained aggregation yields deterministic re-identification ($P_{\text{re-id}} = 1.0$) when $N \le 2$.

### 6.2 Simulation Protocol
- **Cohort Range:** Simulate 30 academic course cohorts with enrollments $N \in [1, 30]$.
- **Adversary Model:** Linkage attack where an adversary student possesses background knowledge of their own grade and $N - 2$ other peers' grades.
- **Comparison:**
  - *Baseline:* Unconstrained aggregation publishing mean, min, and max.
  - *CampusOS:* Small-cell suppression ($k \ge 5$) returning `"Cohort data insufficient"`.
- **Metrics:** Re-identification probability ($P_{\text{re-id}}$), suppression rate, and retained statistical utility (coverage).

---

## 7. Protocol for Experiment 6: Intervention FSM Integrity & Role Separation (RQ5)

### 7.1 Research Question & Hypotheses
- **RQ6:** Does the 9-state intervention finite state machine enforce valid transition invariants and role-based segregation under comprehensive transition permutation testing?
- **$H_0^{(6)}$:** The intervention FSM permits invalid state transitions or unauthorized actor mutations.
- **$H_1^{(6)}$:** The intervention FSM achieves $100.00\%$ invalid transition rejection and $100.00\%$ unauthorized role mutation rejection.

### 7.2 Permutation Matrix ($9 \times 9 = 81$ Transitions $\times 3$ Roles)
- **States:** `RECOMMENDED`, `ASSIGNED`, `ACKNOWLEDGED`, `IN_PROGRESS`, `COMPLETED`, `REASSESSED`, `RESOLVED`, `ESCALATED`, `CANCELLED`.
- **Actors Tested:** `STUDENT`, `FACULTY`, `ADMIN`.
- **Rules Tested:**
  - Only `FACULTY`/`ADMIN` can create, assign, start, complete, reassess, resolve, escalate, or cancel.
  - Only `STUDENT` can perform `ACKNOWLEDGE`.
  - Terminal states (`RESOLVED`, `CANCELLED`) cannot transition to any other state.
  - Non-sequential jumps (e.g. `RECOMMENDED` $\to$ `COMPLETED`) must be rejected with exception.

---

## 8. Protocol for Experiment 7: Performance, Latency & Concurrency

### 8.1 Scope & Measurement
- **Target Endpoints:**
  - Endpoint 1: `/api/v1/student/dashboard`
  - Endpoint 2: `/api/v1/student/results`
  - Endpoint 3: `/api/v1/student/attendance/breakdown`
  - Endpoint 4: `/api/v1/student/attendance/margins`
  - Endpoint 5: `/api/v1/student/cgpa-simulation/simulate`
  - Endpoint 6: `/api/v1/ai/student/ask`
- **Repetitions:** 50 requests per endpoint.
- **Metrics:** Median (P50), 95th Percentile (P95), 99th Percentile (P99), Max Latency, Throughput (req/s), and Error Rate.

---

## 9. Protocol for Experiment 8: Closed-Form Formula Validation ($M$ and $N$)

### 9.1 Mathematical Invariant Definitions
- Configured Institutional Threshold: $R = 0.75$ (75.0%).
- Absence Tolerance Margin:
  $$M = \max\left(0, \left\lfloor \frac{P - R \cdot C}{R} \right\rfloor\right)$$
- Recovery Requirement:
  $$N = \max\left(0, \left\lceil \frac{R \cdot C - P}{1 - R} \right\rceil\right)$$

### 9.2 Test Scenarios (50 Test Tuples)
Test tuples $(P, C)$ spanning:
- Exact threshold ($P/C = 0.75$)
- Below threshold ($P/C < 0.75$)
- Above threshold ($P/C > 0.75$)
- Perfect attendance ($P = C$)
- Zero attendance ($P = 0$)
- Invariant assertions:
  1. If $M > 0$, then $\frac{P}{C + M} \ge R$, but $\frac{P}{C + M + 1} < R$.
  2. If $N > 0$, then $\frac{P + N}{C + N} \ge R$, but $\frac{P + N - 1}{C + N - 1} < R$.

---
*End of Formal Experiment Protocol — Ready for live script execution.*
