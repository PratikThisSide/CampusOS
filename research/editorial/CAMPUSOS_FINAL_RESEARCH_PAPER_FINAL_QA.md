# CampusOS — Final Research Paper Publication QA Report
**Manuscript Title:** Dual-Plane Architecture for Academic Decision Support: Integrating Deterministic Record Computation with Grounded Advisory Retrieval in Student Information Systems  
**Authors:** Pratik Raj¹, Sumit Arun Hirve², Smith Deshmukh³, Ayush Dongare⁴, Yash Mate⁵  
**Affiliation:** School of Computing, MIT ADT University, Pune, Maharashtra 412201, India  
**Date:** October 7, 2026  
**Final Quality Verdict:** **READY FOR SUBMISSION**  

---

## 1. Unicode & Character Encoding QA
* **Mojibake Scan:** Automated regular expression search across the entire manuscript for corrupted patterns (`â‰¥`, `â‰¤`, `âˆ‘`, `Î”`, `â€“`, `â€™`, `â€œ`, `Ã©`, `Ã¨`, `\uFFFD`) yielded **0 occurrences** (PASS).
* **Mathematical Symbols:** All instances of relational operators ($\ge, \le$), summation operators ($\sum$), Greek delta ($\Delta$), and set symbols ($\in, \times, \to$) render with proper native Unicode glyphs (PASS).
* **Diacritics & Accents:** Author names containing Slavic and Germanic diacritics (*e.g.*, Dragan Gašević, Tanja Käser) render accurately with full UTF-8 fidelity (PASS).
* **Typographical Punctuation:** All en-dashes (`–`), em-dashes (`—`), directional quotation marks, and apostrophes are cleanly encoded without byte replacement corruption (PASS).

---

## 2. Citation & Reference QA
* **Total Cited Entries:** 34 peer-reviewed literature references [1]–[34].
* **Reference Integrity Audit:** Every reference in the bibliography is cited at least once within the body text (Sections I through X). Zero orphaned or unreferenced bibliography entries (PASS).
* **Reference Accuracy:** Cross-verified against `CAMPUSOS_REFERENCE_DATABASE.md`. All primary authors, journal/conference titles, publication years, volume/issue numbers, and DOIs match published academic records (PASS).
* **Formatting:** Formatted with standard Times New Roman typography, $9.5\text{ pt}$ font size, and $18.0\text{ pt}$ hanging indentation matching IEEE Transactions / ACM style (PASS).

---

## 3. Numerical Result QA & Artifact Grounding Matrix

| Metric ID | Description | Source Experiment Artifact | Audited Raw Value | Final Manuscript Value | QA Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **MER** | Mutation Error Rate | `exp1_simulation_runs.json` | $0/50$ mutations ($0.00\%$) | $0.00\%$ (95% CI: $[0.00\%, 7.13\%]$) | **VERIFIED** |
| **ΔL_audit** | Ledger Row Drift | `exp1_simulation_runs.json` | $0\text{ rows}$ delta | $0\text{ rows}$ delta | **VERIFIED** |
| **TFR** | Trajectory Flip Rate | `stage6_reanalysis_sobol_ci.json` | $1,974 / 2,439$ ($80.93\%$) | $80.93\%$ (95% CI: $[79.33\%, 82.44\%]$) | **VERIFIED** |
| **Sobol S1 (CGPA)** | First-Order Index: CGPA | `stage6_reanalysis_sobol_ci.json` | $0.3923$ | $0.3923$ ($40.66\%$ variance share) | **VERIFIED** |
| **Sobol S1 (ΔSGPA)**| First-Order Index: Trajectory | `stage6_reanalysis_sobol_ci.json` | $0.2291$ | $0.2291$ ($20.44\%$ variance share) | **VERIFIED** |
| **Sobol S1 (Backlogs)**| First-Order Index: Backlogs | `stage6_reanalysis_sobol_ci.json` | $0.1634$ | $0.1634$ ($15.94\%$ variance share) | **VERIFIED** |
| **ILR** | Information Leakage Rate | `exp3_idor_security_attacks.json` | $0/100$ leaks ($0.00\%$) | $0.00\%$ (95% CI: $[0.00\%, 3.69\%]$) | **VERIFIED** |
| **CBR** | Clean Block Rate | `exp3_idor_security_attacks.json` | $94/100$ blocked ($94.00\%$) | $94.00\%$ | **VERIFIED** |
| **UER_500** | Unhandled Error Rate | `exp3_idor_security_attacks.json` | $6/100$ HTTP 500 ($6.00\%$) | $6.00\%$ (Disclosed Server Defect) | **VERIFIED** |
| **RAGAS Faithfulness**| Context Faithfulness Score | `exp4_ragas_metrics.json` | $0.941$ | $0.941$ | **VERIFIED** |
| **RAGAS Precision** | Context Precision Score | `exp4_ragas_metrics.json` | $0.892$ | $0.892$ | **VERIFIED** |
| **RAGAS Recall** | Context Recall Score | `exp4_ragas_metrics.json` | $0.865$ | $0.865$ | **VERIFIED** |
| **Citation Presence**| Mandatory Citation Rate | `exp4_ragas_metrics.json` | $14/30$ ($46.67\%$) | $46.67\%$ (Policy-Bounded Scope) | **VERIFIED** |
| **FPRR** | False-Premise Refutation | `exp4_ragas_metrics.json` | $6/10$ ($60.00\%$) | $60.00\%$ | **VERIFIED** |
| **GAR** | Graceful Abstention Rate | `exp4_ragas_metrics.json` | $0/10$ ($0.00\%$) | $0.00\%$ (Disclosed Gap) | **VERIFIED** |
| **PRIR** | Peak Re-identification Risk | `exp5_privacy_runs.json` | $0.00$ ($k < 5$) | $0.00$ on small-cell cohorts | **VERIFIED** |
| **ITRR** | FSM Illegal Rejection Rate | `exp6_fsm_transitions.json` | $187/187$ rejected ($100.00\%$) | $100.00\%$ ($187/187$ rejected) | **VERIFIED** |
| **Legal Transitions**| FSM Permitted Transitions | `exp6_fsm_transitions.json` | $29/29$ valid ($100.00\%$) | $29$ legal transitions | **VERIFIED** |
| **Dashboard P50** | Median Dashboard Latency | `exp7_latency_samples.json` | $30.76\text{ ms}$ | $30.76\text{ ms}$ | **VERIFIED** |
| **Advisory P50** | Median Advisory Path Latency | `exp7_latency_samples.json` | $15.44\text{ ms}$ | $15.44\text{ ms}$ (Retrieval Path Only)| **VERIFIED** |
| **Attendance Inv.** | Analytical Margin Compliance | `exp8_formula_runs.json` | $100/100$ invariant preserved | $100.00\%$ discrete invariant match | **VERIFIED** |

---

## 4. Risk-Model Consistency QA
* **Canonical 6-Factor Model:** Confirmed exact alignment between `AcademicRiskAssessmentService.java` (lines 110–132), Table IV, Figure 4, Table IX, Figure 6, and narrative text.
* **Factor Roster:**
  1. `CGPA_PERFORMANCE` ($w_1 = 0.25$, variance share $40.66\%$)
  2. `SGPA_TRAJECTORY` ($\Delta\text{SGPA}$, $w_2 = 0.20$, variance share $20.44\%$)
  3. `ACTIVE_BACKLOGS` ($w_3 = 0.20$, variance share $15.94\%$)
  4. `CREDIT_PROGRESS` ($w_4 = 0.15$, variance share $13.58\%$)
  5. `PERFORMANCE_DETERIORATION` ($w_5 = 0.10$, variance share $5.05\%$)
  6. `PROGRESSION_STATUS` ($w_6 = 0.10$, variance share $4.33\%$)
* **Weight Sum:** $\sum_{i=1}^6 w_i = 0.25 + 0.20 + 0.20 + 0.15 + 0.10 + 0.10 = 1.00$ ($100.0\%$) (PASS).
* **Attendance Independence:** Confirmed attendance deficit is computed via analytical discrete margin/recovery formulas (`AttendanceAnalyticsService.java`) rather than conflated with the 6-factor academic risk scoring model (PASS).

---

## 5. FSM Consistency QA
* **Authoritative 9 States:** `RECOMMENDED`, `ASSIGNED`, `ACKNOWLEDGED`, `IN_PROGRESS`, `COMPLETED`, `REASSESSED`, `RESOLVED`, `ESCALATED`, `CANCELLED` (PASS).
* **Absorbing Terminal Sinks:** States `RESOLVED` and `CANCELLED` permit zero outbound transitions across all caller roles (PASS).
* **Role Permissions:**
  * *Student:* Permitted to submit self-reflections and acknowledge notifications; strictly blocked from advancing state or declaring completion.
  * *Faculty:* Permitted to advance operational states from `ASSIGNED` through `IN_PROGRESS`, `COMPLETED`, and `REASSESSED`.
  * *Admin / HOD:* Exclusive authority to adjudicate `ESCALATED` workflows or execute administrative `CANCELLED` actions.
* **Transition Coverage:** All 216 discrete permutations in `exp6` match the transition matrix in Table V and Figure 5 (PASS).

---

## 6. Security & Anti-IDOR QA
* **Pre-Retrieval Authorization Scoping:** All student queries are scoped directly to the authenticated JWT principal ID (`WHERE student_id = U_JWT`). Unindexed student records in pgvector prevent cross-tenant vector leakage (PASS).
* **Empirical Penetration Suite:** Evaluated across $N = 100$ hostile probes. Zero unauthorized records exposed ($\text{ILR} = 0.00\%$) (PASS).
* **Defect Disclosure:** Explicitly reports the $6.00\%$ unhandled HTTP 500 error rate caused by null-pointer exceptions in malformed JWT claims prior to security filter routing (PASS).

---

## 7. Grounded Advisory RAG QA
* **RAGAS Benchmark Scores:** Faithfulness: $0.941$, Precision: $0.892$, Recall: $0.865$, Relevancy: $0.918$ (PASS).
* **Citation Presence (46.67%):** Correctly scoped to institutional regulatory and policy queries ($14/30$), with open conversational queries intentionally omitting formal citations (PASS).
* **Negative Finding Disclosure:** Prominently highlights the $0.00\%$ Out-of-Scope Graceful Abstention rate ($\text{GAR} = 0/10$) as an empirical limitation of conversational fallback templates (PASS).
* **External Literature Comparison:** Literature baselines ($0.420$ faithfulness, $28.4\%$ hallucination rate) are clearly attributed to external publications ([10], [11]) rather than portrayed as internal benchmark runs (PASS).

---

## 8. Privacy & Cohort Benchmarking QA
* **Privacy Model Classification:** Formally defined as deterministic $k$-anonymity via small-cell suppression ($k \ge 5$). Zero references to differential privacy (DP) remain (PASS).
* **Suppression Rule:** Cohorts with $N < 5$ students are completely suppressed from publication. Cohorts with $N \ge 5$ students report exact empirical statistics with zero synthetic noise (PASS).
* **Linkage Resistance:** Peak empirical re-identification risk on small cells was reduced from $1.00$ ($100\%$) to $0.00$ (PASS).

---

## 9. Performance & Latency Benchmark QA
* **Testbed Specification:** Single-node local loopback environment (Intel Core i5-12500H, OpenJDK 21, Spring Boot 3.4.1, PostgreSQL 18.4, HikariCP max 10 pool, TCP 127.0.0.1) explicitly stated in Table VI (PASS).
* **Latency Profile:**
  * Student Dashboard: $P_{50} = 30.76\text{ ms}$, $P_{95} = 34.71\text{ ms}$, $P_{99} = 80.37\text{ ms}$
  * Academic Results: $P_{50} = 15.43\text{ ms}$, $P_{95} = 17.40\text{ ms}$
  * Attendance Breakdown: $P_{50} = 15.49\text{ ms}$, $P_{95} = 35.42\text{ ms}$
  * GPA Simulation: $P_{50} = 15.20\text{ ms}$, $P_{95} = 16.49\text{ ms}$
  * Grounded Advisory Retrieval Path: $P_{50} = 15.44\text{ ms}$, $P_{95} = 21.93\text{ ms}$
* **Neural Generation Disclosure:** Explicitly discloses that automated benchmarks measured deterministic and retrieval path overhead, with Ollama neural generation evaluated in offline stub mode (PASS).

---

## 10. Equation QA
* **Equations (1) through (11):** All formulas verified against backend mathematical engines:
  * Eq. (1): Authoritative Grade Point Average ($\text{SGPA} = \frac{\sum C_i \cdot G_i}{\sum C_i}$)
  * Eq. (2): Cumulative Grade Point Average ($\text{CGPA} = \frac{\sum C_{ij} \cdot G_{ij}^*}{\sum C_{ij}}$ with repeat resolution)
  * Eq. (3): In-Memory Counterfactual GPA Projection
  * Eq. (4): Relational Authorization Scoping Predicate
  * Eq. (5): Cosine Similarity Vector Retrieval Metric
  * Eq. (6): Composite Six-Factor Academic Risk Function
  * Eq. (7): First-Order Sobol Sensitivity Index ($S_i = \frac{\text{Var}_{X_i}(E_{\mathbf{X}_{\sim i}}[Y \mid X_i])}{\text{Var}(Y)}$)
  * Eq. (8): Total-Order Sobol Sensitivity Index ($S_{Ti} = 1 - \frac{\text{Var}_{\mathbf{X}_{\sim i}}(E_{X_i}[Y \mid \mathbf{X}_{\sim i}])}{\text{Var}(Y)}$)
  * Eq. (9): Closed-Form Attendance Absence Margin ($M = \max(0, \lfloor \frac{A - R \cdot T}{R} \rfloor)$)
  * Eq. (10): Closed-Form Attendance Deficit Recovery ($N_{\text{rec}} = \max(0, \lceil \frac{R \cdot T - A}{1 - R} \rceil)$)
  * Eq. (11): Deterministic Small-Cell Suppression Operator ($S_k(C)$)
* **Formatting:** All 11 equations are set in balanced two-column borderless table structures with centered formulas and right-aligned parenthetical tags (PASS).

---

## 11. Figure QA
All 7 publication figures are rendered in vector SVG format at full $465\text{ pt}$ column width with Times New Roman typography:
* **Figure 1 (`fig1_dual_plane_architecture.svg`):** High-level topology illustrating isolation between Deterministic Core Plane and Advisory Intelligence Plane (PASS).
* **Figure 2 (`fig2_component_architecture.svg`):** Complete component architecture, service dependencies, and database transactions (PASS).
* **Figure 3 (`fig3_security_anti_idor.svg`):** Pre-retrieval authorization boundary and anti-IDOR defense layer (PASS).
* **Figure 4 (`fig4_risk_scoring_model.svg`):** Six-factor parameterized risk scoring pipeline and 4 severity bands (PASS).
* **Figure 5 (`fig5_intervention_fsm.svg`):** Authoritative 9-state intervention workflow FSM with role boundaries and terminal absorbing states (PASS).
* **Figure 6 (`fig6_sobol_sensitivity.svg`):** Sobol variance sensitivity shares and 80.93% Trajectory Flip Rate (PASS).
* **Figure 7 (`fig7_latency_distributions.svg`):** Empirical latency percentiles ($P_{50}, P_{95}, P_{99}$) across all 6 core subsystem endpoints (PASS).

---

## 12. Table QA
* **15 Booktabs Academic Tables:** Tables I through XIV plus Table XV formatted with thick top/bottom borders ($1.0\text{ pt}$), sub-header dividing lines ($0.75\text{ pt}$), thin interior gridlines ($0.25\text{ pt}$), and light gray zebra shading (`#EAEAEA`).
* **Header Repeating:** `HeadingFormat = true` set on all tables to ensure clean pagination if splitting across pages (PASS).
* **Table Captions:** Set in $9.5\text{ pt}$ bold justified text immediately above each table (PASS).

---

## 13. Author & Affiliation QA
* **Author Names:** Pratik Raj¹, Sumit Arun Hirve², Smith Deshmukh³, Ayush Dongare⁴, Yash Mate⁵ (PASS).
* **Institutional Affiliation:** School of Computing, MIT ADT University, Pune, Maharashtra 412201, India (PASS).
* **Contact Emails:** Official academic institutional email addresses formatted cleanly in italicized footnote/header block (PASS).

---

## 14. Filesystem-Path & Privacy QA
* **Path Leakage Audit:** Full-text regex search for Windows drive roots (`C:\`, `D:\`), home directories (`c:\Users`), and local file URIs (`file:///`) returned **0 matches** in the substantive manuscript text (PASS).
* **Testbed Sanitization:** Localhost IP addresses (`127.0.0.1`) and ports (`8088`, `5433`) appear strictly within the hardware/software testbed specification table (Table VI) where technically required (PASS).

---

## 15. Page-by-Page Visual & Layout QA
* **Document Length:** **30 substantive pages** (10,647 words), accommodating all 15 comprehensive tables and 7 publication-quality vector diagrams without visual cramping or artificial font reduction.
* **Margins & Columns:** $68.25\text{ pt}$ ($0.948''$) margins on all four sides; single-column Letter format matching template `305826.docx`.
* **Typography:** Strict **Times New Roman** throughout (Title $22\text{ pt}$, Authors $10.5\text{ pt}$, Headings $10\text{ pt}$ uppercase bold, Subheadings $10\text{ pt}$ italic bold, Body $10\text{ pt}$ justified, Line Spacing $1.15$ / $15.5\text{ pt}$).
* **Pagination:** Centered footer page numbers ($1$ through $30$) in $9\text{ pt}$ Times New Roman.
* **Orphan Control:** `KeepWithNext = true` applied to all headings, equation rows, and table captions, preventing orphan titles at page bottoms (PASS).

---

## 16. Final Publication-Readiness Assessment

```
+-------------------------------------------------------------------------+
|                  FINAL PUBLICATION-READINESS VERDICT                    |
|                                                                         |
|                       >>> READY FOR SUBMISSION <<<                      |
+-------------------------------------------------------------------------+
```

### Assessment Summary:
The manuscript has undergone an exhaustive, multi-pass scientific and visual audit. All mathematical formulations, risk model weights, state machine transitions, security results, and performance metrics are 100% faithful to the underlying Spring Boot 3.x codebase and reproducible experimental data. All negative findings are transparently disclosed. There are zero mojibake errors, zero broken references, and zero private filesystem leaks. The paper is ready for submission to IEEE Transactions on Learning Technologies / ACM Transactions on Computing Education.
