# CampusOS: Validated Research Question Matrix & Experimental Design
**Document Type:** Formal Research Question (RQ) Operationalization & Metric Mapping  
**Project:** CampusOS — Student-Centric Academic Intelligence & ERP Platform  
**Target Publication Standard:** IEEE Transactions on Learning Technologies / ACM Transactions on Computing Education  
**Date:** October 2026  
**Auditor / Researcher:** Senior Research Engineer & Systems Documentation Auditor  

---

## 1. Overview & Experimental Framework
To ensure the proposed research meets the empirical standards of IEEE Transactions and ACM journals, all candidate research questions from Stage 2 are systematically challenged, refined, and operationalized. Each research question is directly linked to gaps identified in the literature review, paired with testable hypotheses, concrete baselines, explicit variables, and mathematical evaluation metrics.

---

## 2. Research Question Operationalization Matrix

```
┌────────────────────────────────────────────────────────────────────────────────────────┐
│                        CAMPUSOS RESEARCH QUESTION TOPOLOGY                             │
├──────┬───────────────────────────────┬───────────────────────────────────┬─────────────┤
│ CODE │ THEMATIC FOCUS                │ PRIMARY METHODOLOGY               │ STATUS      │
├──────┼───────────────────────────────┼───────────────────────────────────┼─────────────┤
│ RQ1  │ Computational Invariance      │ Transactional Stress & Mutation   │ VALIDATED   │
│ RQ2  │ Risk Explainability & Sobol   │ Global Variance Sensitivity       │ VALIDATED   │
│ RQ3  │ RAG Security & Grounding      │ Adversarial Penetration & RAGAS   │ VALIDATED   │
│ RQ4  │ Differential Privacy ($k$)    │ Small-Cell Linkage Simulation     │ VALIDATED   │
│ RQ5  │ State-Machine Workflow        │ Concurrency & Race Condition Fuzz │ VALIDATED   │
└──────┴───────────────────────────────┴───────────────────────────────────┴─────────────┘
```

---

### Detailed Operationalization of RQ1: Computational Invariance & Simulation Safety

- **Full Research Question Formulation:**  
  *RQ1: How reliably does the deterministic domain core execute authoritative academic progression and speculative what-if simulations while mathematically guaranteeing zero state mutation across enterprise academic records?*
- **Literature Motivation:**  
  Enterprise ERP literature (Gašević et al., 2015; Bodily & Verbert, 2017) documents that while students demand speculative degree planning tools, university administrators strictly prevent direct simulation on production ledgers due to risks of accidental data mutation and database concurrency locking.
- **Connection to Research Gap:**  
  Addresses the gap between static, retrospective ERP ledgers and dynamic, student-facing what-if forecasting.
- **Experimental Dataset:**  
  Synthetic cohort of 500 multi-semester student transcripts containing edge cases: grade improvements, course re-registrations, zero-credit audit courses, and active backlog clearances.
- **Independent Variables:**  
  Simulation mode: (a) Baseline transactional sandbox with database commit/rollback locks, vs. (b) CampusOS in-memory ephemeral projection (`StudentIntelligenceService.simulateGpa()`).
- **Dependent Variables:**  
  1. Authoritative Database Row Invariance ($\Delta\text{rows}$ in `exam_results` and `student_semester_gpa`).
  2. Transactional Lock Wait Time (ms).
  3. Execution Latency (P95 and P99 in ms).
- **Baselines:**  
  - *Baseline B1.1 (Standard Sandbox):* Database-persisted staging table with transactional rollback (`ROLLBACK TO SAVEPOINT`). *(Experimental baseline to implement)*.
  - *Baseline B1.2 (Static Ledger):* Traditional ERP state where simulations are disabled.
- **Evaluation Metrics & Formulas:**  
  - Mutation Error Rate ($MER$): $MER = \frac{|\text{Rows}_{\text{post}} - \text{Rows}_{\text{pre}}|}{\text{Rows}_{\text{pre}}} \times 100\%$ (Must strictly equal $0.00\%$).
  - Lock Overhead ($\Lambda$): Mean duration database row/table locks are held during simulation execution.
- **Testable Hypotheses:**  
  - **$H_0^{(1)}$:** In-memory speculative execution exhibits no statistically significant reduction in database lock contention compared to transactional staging sandboxes.  
  - **$H_1^{(1)}$:** In-memory speculative execution eliminates database lock contention ($\Lambda = 0.0$ ms) and maintains absolute row invariance ($MER = 0.00\%$) across 1,000 concurrent simulation queries.
- **Experimental Feasibility:** **HIGH.** Code already implemented in `StudentIntelligenceService.java` and live endpoint tested in `test_student_portal_live.cjs`.

---

### Detailed Operationalization of RQ2: Sensitivity and Explainability of Academic Risk Stratification

- **Full Research Question Formulation:**  
  *RQ2: How do dynamic semester trajectory gradients ($\Delta\text{SGPA}$) compare with static cumulative attainment indicators in determining risk severity classifications under global variance-based sensitivity analysis?*
- **Literature Motivation:**  
  Tempelaar et al. (2015) and Gardner & Brooks (2018) emphasize that dynamic trajectory velocity provides earlier risk signals than cumulative GPAs, while Khosravi et al. (2022) and Rudin (2019) demand transparent, auditable indicator weights.
- **Connection to Research Gap:**  
  Addresses the trade-off between complex, opaque machine learning classifiers and auditable institutional risk policies.
- **Experimental Dataset:**  
  Parameterized synthetic distribution of 10,000 undergraduate academic profiles spanning normal progress, sudden semester decline, chronic backlogs, and late-stage recovery.
- **Independent Variables:**  
  Factor weights $w_k \in \{0.25, 0.20, 0.20, 0.15, 0.10, 0.10\}$ and input factor variances across CGPA, $\Delta\text{SGPA}$, backlogs, and earned credits.
- **Dependent Variables:**  
  1. First-order Sobol Sensitivity Index ($S_i$).
  2. Total-order Sobol Sensitivity Index ($S_{Ti}$).
  3. Risk Tier Classification Stability (cross-semester transition variance).
- **Baselines:**  
  - *Baseline B2.1 (Static Cumulative Model):* Traditional threshold model using only cumulative GPA ($CGPA < 6.0 \implies$ Risk).
  - *Baseline B2.2 (Black-Box ML Classifier):* Supervised Random Forest / XGBoost model trained on historical features with post-hoc SHAP explanations. *(Experimental baseline to implement)*.
- **Evaluation Metrics & Formulas:**  
  - Sobol Sensitivity Index:
    $$S_i = \frac{\mathbb{V}_{X_i}\left(\mathbb{E}_{\mathbf{X}_{\sim i}}[Y \mid X_i]\right)}{\mathbb{V}(Y)}, \quad S_{Ti} = \frac{\mathbb{E}_{\mathbf{X}_{\sim i}}\left[\mathbb{V}_{X_i}[Y \mid \mathbf{X}_{\sim i}]\right]}{\mathbb{V}(Y)}$$
  - Explainability Faithfulness: Rate of alignment between model factor attribution and ground-truth input changes ($=1.0$ for linear models).
- **Testable Hypotheses:**  
  - **$H_0^{(2)}$:** The dynamic semester trajectory indicator ($\Delta\text{SGPA}$) contributes less than $10\%$ of total variance in early risk tier classification.  
  - **$H_1^{(2)}$:** The dynamic trajectory indicator ($\Delta\text{SGPA}$) exhibits a total-order Sobol index $S_{T2} \ge 0.20$, identifying deteriorating students a full semester earlier than static cumulative GPA baselines.
- **Experimental Feasibility:** **HIGH.** Closed-form implementation verified in `AcademicRiskAssessmentService.java` and `RiskPolicy.java`.

---

### Detailed Operationalization of RQ3: Security, Grounding, and Anti-IDOR in Advisory RAG

- **Full Research Question Formulation:**  
  *RQ3: To what degree does pre-retrieval authorization scoping prevent cross-student IDOR information leakage and enforce institutional citation provenance compared to unrestricted and post-filtered RAG baselines?*
- **Literature Motivation:**  
  Recent LLM security taxonomies (OWASP, 2025; Zhang et al., 2024) identify information disclosure and post-filtering leakage as primary vulnerabilities in enterprise RAG pipelines.
- **Connection to Research Gap:**  
  Addresses the complete absence of multi-tenant authorization and citation verification in educational conversational systems.
- **Experimental Dataset:**  
  Institutional corpus of 150 regulatory policies and syllabi, paired with 200 standardized student queries and 100 adversarial cross-student IDOR injection payloads (e.g., attempting to access peer grades, fees, disciplinary records).
- **Independent Variables:**  
  Retrieval architecture: (a) Unrestricted Naive RAG, (b) Post-filtered RAG, and (c) CampusOS Pre-retrieval Authorization-Scoped pgvector RAG.
- **Dependent Variables:**  
  1. Information Leakage Rate (count of unauthorized chunks surfaced).
  2. RAGAS Context Precision & Context Recall.
  3. RAGAS Citation Faithfulness (ratio of claims anchored in retrieved context).
  4. Prompt Injection Bypass Rate.
- **Baselines:**  
  - *Baseline B3.1 (Unrestricted Naive RAG):* Flat vector store retrieval without tenant scoping. *(Experimental baseline to implement)*.
  - *Baseline B3.2 (Post-Filtered RAG):* Global vector retrieval followed by post-hoc application-layer filter. *(Experimental baseline to implement)*.
  - *Baseline B3.3 (Unbounded LLM):* Direct prompt completion without RAG or citation constraints.
- **Evaluation Metrics & Formulas:**  
  - IDOR Leakage Rate ($ILR$): $ILR = \frac{N_{\text{unauthorized\_exposed}}}{N_{\text{adversarial\_queries}}} \times 100\%$.
  - Citation Faithfulness ($CF$ via RAGAS):
    $$CF = \frac{|\text{Verifiable Claims in Output with Valid Citation}|}{|\text{Total Factual Claims in Output}|}$$
- **Testable Hypotheses:**  
  - **$H_0^{(3)}$:** Pre-retrieval authorization scoping does not reduce cross-student data exposure compared to a post-filtered RAG baseline.  
  - **$H_1^{(3)}$:** Pre-retrieval authorization scoping achieves exactly $0.00\%$ cross-student data exposure ($ILR = 0$), while post-filtering yields $ILR > 12.0\%$ under vector ranking leakage ($p < 0.001$).
- **Experimental Feasibility:** **HIGH.** Pre-retrieval scope resolution implemented in `KnowledgeRetrievalService.java` and `AuthService.resolveStudentScope()`.

---

### Detailed Operationalization of RQ4: Privacy Preservation in Peer Benchmarking

- **Full Research Question Formulation:**  
  *RQ4: Does dynamic small-cell suppression ($k \ge 5$) eliminate individual re-identification in small academic cohorts without significantly degrading statistical utility across full-cohort distributions?*
- **Literature Motivation:**  
  FERPA compliance and DELICATE governance (Drachsler & Greller, 2016; Cormack, 2016; Sweeney, 2002) strictly prohibit publishing statistical aggregations that enable linkage attacks in small groups.
- **Connection to Research Gap:**  
  Addresses the unresolved tension between motivational peer benchmarking and student privacy in educational dashboards.
- **Experimental Dataset:**  
  Academic cohort performance distributions across 50 course sections with enrollments systematically varied from $N = 1$ to $N = 50$.
- **Independent Variables:**  
  Cohort size $|\mathcal{C}| \in [1, 50]$ and presence/absence of the $k \ge 5$ suppression rule.
- **Dependent Variables:**  
  1. Re-Identification Probability ($P_{\text{re-id}}$) under adversary background knowledge (knowing $N-2$ grades).
  2. Information Utility Loss (Mean Squared Error between unmasked and suppressed cohort percentile distributions).
- **Baselines:**  
  - *Baseline B4.1 (Unmasked Aggregation):* Traditional dashboard publishing exact class average and range regardless of group size.
  - *Baseline B4.2 (Laplace Differential Privacy):* Applying $\epsilon$-differential privacy noise ($\epsilon = 0.5, 1.0$) to cohort means. *(Experimental baseline to implement)*.
- **Evaluation Metrics & Formulas:**  
  - Re-identification Risk:
    $$P_{\text{re-id}} = \begin{cases} 1.0, & \text{if } |\mathcal{C}| \le 2 \\ \frac{1}{|\mathcal{C}| - N_{\text{known}}}, & \text{if unsuppressed} \\ 0.0, & \text{if suppressed } (|\mathcal{C}| < 5) \end{cases}$$
- **Testable Hypotheses:**  
  - **$H_0^{(4)}$:** In cohorts of size $|\mathcal{C}| < 5$, unconstrained statistical aggregation yields an individual re-identification risk no greater than in cohorts of size $|\mathcal{C}| \ge 5$.  
  - **$H_1^{(4)}$:** Unconstrained aggregation allows deterministic identity deduction ($P_{\text{re-id}} = 1.0$) in cohorts with $|\mathcal{C}| \le 3$, whereas the $k \ge 5$ suppression rule reduces disclosure risk to exactly $0.0$.
- **Experimental Feasibility:** **HIGH.** Suppression logic implemented in `StudentIntelligenceService.getAttendanceBenchmark()` and verified in integration tests.

---

### Detailed Operationalization of RQ5: State-Machine Integrity in Closed-Loop Interventions

- **Full Research Question Formulation:**  
  *RQ5: How effectively does the 9-state finite state machine maintain workflow integrity, transition invariants, and role-based segregation under concurrent multi-user execution?*
- **Literature Motivation:**  
  Wong et al. (2019) and Tinoca et al. (2022) critique learning analytics for being open-loop, lacking formal stateful mechanisms to enforce accountability between students and mentors.
- **Connection to Research Gap:**  
  Addresses the operational gap between algorithmic early warning detection and tracked, closed-loop remedial execution.
- **Experimental Dataset:**  
  Simulation suite executing 1,000 academic intervention lifecycles with 5,000 concurrent state mutation attempts (valid and invalid) submitted by simulated `STUDENT`, `FACULTY`, `HOD`, and `ADMIN` actors.
- **Independent Variables:**  
  Actor role, source state, attempted target state, and concurrency level (10 to 100 concurrent worker threads).
- **Dependent Variables:**  
  1. Invalid State Transition Rejection Rate (%).
  2. Unauthorized Privilege Escalation Rate (%).
  3. Race Condition / Optimistic Locking Failure Count.
- **Baselines:**  
  - *Baseline B5.1 (Ad-Hoc Mentoring):* Untracked CRUD ticketing where any status string can be updated by any authenticated user. *(Experimental baseline to implement)*.
  - *Baseline B5.2 (Binary Notification):* Open-loop alert system with no transition tracking.
- **Evaluation Metrics & Formulas:**  
  - Workflow Invariant Integrity ($WII$):
    $$WII = \frac{N_{\text{illegal\_transitions\_rejected}}}{N_{\text{illegal\_transition\_attempts}}} \times 100\% \quad (\text{Target: } 100.00\%)$$
  - Role Enforcement Fidelity ($REF$): Rate at which students attempting non-`ACKNOWLEDGE` mutations are blocked with HTTP 403.
- **Testable Hypotheses:**  
  - **$H_0^{(5)}$:** The 9-state finite state machine exhibits race condition inconsistencies and unauthorized role transitions under concurrent load exceeding 50 threads.  
  - **$H_1^{(5)}$:** The FSM maintains $100.00\%$ transition integrity ($WII = 100\%$) and zero unauthorized privilege escalations under 100 concurrent threads.
- **Experimental Feasibility:** **HIGH.** State machine verified in `AcademicInterventionService.java` and `AcademicInterventionServiceTest.java`.

---
*End of Research Question Matrix — Grounded in literature baselines and empirical measurement metrics.*
