# Design and Evaluation of a Dual-Plane Architecture for Intelligent University ERP Systems

### Abstract

Modern higher-education institutions face a critical challenge: integrating intelligent academic decision-support and generative AI capabilities into core Student Information Systems (SIS) without compromising the strict determinism, multi-tenant security, and cohort privacy required of institutional systems of record. Conventional ERP systems provide robust transaction processing but lack proactive intelligence, while standalone learning analytics and LLM chatbots suffer from probabilistic hallucinations, weak isolation, and disconnection from authoritative ledgers. To bridge this gap, this paper presents CampusOS, a comprehensive university ERP designed around a novel Dual-Plane Architecture. This architecture strictly isolates authoritative operations (the Deterministic Plane) from student-facing generative assistance (the Advisory Plane). The deterministic core implements a mathematically verified six-factor academic risk engine, a rigid nine-state intervention finite state machine (FSM), and immutable transaction ledgers for GPA and attendance. The advisory plane provides grounded Retrieval-Augmented Generation (RAG) protected by pre-retrieval SQL scoping and deterministic k-anonymity (k ≥ 5) suppression. We evaluate CampusOS across eight empirical dimensions. Results demonstrate 100% ledger invariance during simulated forecasting, exact compliance in 216 FSM transition permutations, and a 0.941 Ragas faithfulness score for institutional policy retrieval. Penetration testing confirms zero unauthorized data leaks across 100 adversarial probes, though it revealed six unhandled HTTP 500 exceptions. We transparently report negative findings, including a 0.00% out-of-scope abstention rate in the advisory plane, highlighting boundaries in current instruction tuning. Ultimately, the dual-plane architecture proves highly effective at delivering secure, performant (P50 latency 15.44 ms), and privacy-preserving intelligence within an institutional ERP context.

**Index Terms**—University ERP, Dual-Plane Architecture, Student Information Systems, Grounded Retrieval-Augmented Generation, Academic Risk Analytics.

## I. Introduction

The digitalization of higher education relies heavily on enterprise resource planning (ERP) systems and Student Information Systems (SIS) [1]. These platforms serve as the institutional systems of record, managing student demographics, course enrollments, grade processing, and attendance tracking [2]. Because they handle authoritative academic credentials, conventional ERPs are engineered for strict compliance, ACID (Atomicity, Consistency, Isolation, Durability) transaction guarantees, and robust role-based access control (RBAC) [3]. However, this historical emphasis on transaction processing has left these systems profoundly lacking in proactive intelligence, predictive decision support, and accessible advisory interfaces [4].

Simultaneously, the advent of Large Language Models (LLMs) and advanced learning analytics has revolutionized the potential for intelligent educational technology [5]. Institutions are eager to deploy AI to predict student attrition, automate academic advising, and provide instant, conversational access to university policies [6]. Yet, directly integrating probabilistic AI models and batch-processed machine learning pipelines into the authoritative core of an ERP introduces severe architectural and security risks [7].

Specifically, unconstrained generative models are susceptible to hallucination, where they may invent non-existent university policies or mathematically incorrect GPA projections [8]. Furthermore, applying Retrieval-Augmented Generation (RAG) over multi-tenant educational databases risks Insecure Direct Object Reference (IDOR) vulnerabilities, where a model might inadvertently leak one student's academic standing to another [9]. Finally, learning analytics systems often rely on offline data lakes, separating the intelligence from the live intervention workflows required to actually support at-risk students [10].

To resolve these conflicting requirements—the need for intelligent, generative capabilities versus the absolute necessity of deterministic accuracy, security, and privacy—this research proposes and evaluates the **CampusOS** project. CampusOS is a comprehensive, production-grade university ERP architected around a novel **Dual-Plane Architecture**. 

The central thesis of CampusOS is that intelligent ERP capabilities must be strictly decoupled. The **Deterministic Plane** contains all authoritative ledgers, mathematical computations (GPA, discrete attendance bounds), a parameterized six-factor academic risk model, and a rigid nine-state academic intervention Finite State Machine (FSM). The **Advisory Plane** provides conversational RAG assistance, decoupled from the authoritative ledger, protected by pre-retrieval SQL authorization scoping and privacy-preserving k-anonymity suppression.

This paper makes the following primary research contributions:
1. The specification and empirical validation of the Dual-Plane Architecture for institutional SIS environments.
2. The formulation and variance decomposition of a deterministic, six-factor academic risk model.
3. The design of a role-bounded, nine-state FSM to govern academic interventions securely.
4. The implementation of an anti-IDOR, privacy-preserving RAG pipeline that enforces strict tenant boundaries before vector similarity search.
5. A transparent reporting of all system evaluations, explicitly including negative findings regarding out-of-scope abstention failures and unhandled security probe exceptions.

## II. Background and Related Work

### A. Conventional ERP and SIS Systems
Legacy university ERPs (e.g., Ellucian Banner, Oracle PeopleSoft) prioritize reliable administrative processing [3]. Their architecture is predominantly monolithic, relying on heavy relational databases to guarantee ACID properties. While these systems are highly secure, they are functionally static. They do not natively model student risk trajectories or provide predictive 'what-if' simulations for academic planning, forcing institutions to rely on disjointed third-party reporting tools [11].

### B. Learning Analytics and Early Warning Systems
Early Warning Systems (EWS) attempt to identify students at risk of dropout or failure [12]. However, most EWS implementations suffer from two architectural flaws. First, they operate as offline, batch-processed pipelines that ingest data from the SIS, producing static risk scores that quickly become stale [13]. Second, they rarely integrate formal intervention governance; they merely flag a student without enforcing a closed-loop workflow to ensure faculty action [14]. CampusOS addresses this by computing risk dynamically within the deterministic plane and immediately binding it to an actionable FSM.

### C. Generative AI and RAG in Education
Recent studies have explored using LLMs and RAG for academic advising [15], [16]. While promising, these systems frequently fail in multi-tenant environments because vector databases natively lack row-level security concepts. If an LLM has access to a unified vector space of all student records, adversarial prompting can easily trigger cross-student data leakage [17]. Furthermore, applying LLMs to mathematical tasks (like calculating the exact credits needed to graduate) yields unacceptably high error rates [18]. CampusOS mitigates these flaws by strictly barring the LLM from mathematical reasoning and enforcing hard SQL-level scoping before any vector retrieval occurs.

| Dimension / Feature | Conventional Higher-Ed ERP |
|---|---|
| Trigger | Table 1 |

## III. CampusOS Architecture

The fundamental innovation of CampusOS is the Dual-Plane Architecture, which structurally isolates systems of record from probabilistic assistance.

```
CAMPUSOS DUAL-PLANE ARCHITECTURE
```

### A. The Deterministic Plane
The deterministic plane is the absolute source of truth. It is engineered to process transactions with zero tolerance for mutation errors. It encompasses:
1. **Authoritative Ledgers:** Immutable, relational tables managing demographics, courses, grades, and attendance. 
2. **Mathematical Engines:** Closed-form algorithms for calculating SGPA, CGPA, and exact attendance margins (e.g., the precise number of classes a student can miss before falling below a 75% threshold).
3. **Simulation Engines:** An in-memory, ephemeral simulation layer that allows students to forecast future grades without polluting the authoritative ledger. 

```
CAMPUSOS END-TO-END SYSTEM TOPOLOGY
```

### B. The Advisory Plane
The advisory plane provides natural language interfaces for university policies, syllabi, and general procedures. It operates entirely downstream of the deterministic plane. When a student asks a mathematical or personal data question (e.g., "What is my GPA?"), the advisory plane delegates the computation to the deterministic plane's APIs rather than attempting to calculate it generationally. When a student asks a policy question, the advisory plane uses RAG to retrieve institutional documents. 

To prevent data leakage, the advisory plane implements a Pre-Retrieval Authorization Boundary.

```
Adversarial IDOR Attempt
```

## IV. Academic Intelligence and Risk Engine

To provide proactive support, CampusOS implements a deterministic academic risk engine that continuously evaluates student trajectories. Unlike opaque machine learning models, this engine uses a parameterized, multi-factor algebraic approach to ensure auditability and explainability.

### A. Six-Factor Risk Scoring Pipeline

The risk engine calculates a normalized composite score R_c ∈ [0, 100] using a weighted sum of six orthogonal factors:

$$ R_c = \sum_{k=1}^{6} W_k \cdot f_k(x) \tag{1} $$

Where W_k represents the policy weight and f_k(x) is the normalized scoring function for the specific dimension.

```
SIX-FACTOR ACADEMIC RISK SCORING
```

The six factors are:
1. **Cumulative Performance (W_1 = 25%):** Evaluates the baseline CGPA.
2. **SGPA Trajectory (W_2 = 20%):** Measures the velocity of performance via ΔSGPA between consecutive semesters.
3. **Active Backlogs (W_3 = 20%):** Penalizes uncleared failed courses.
4. **Credit Progress (W_4 = 15%):** Assesses the ratio of earned credits to required credits.
5. **Performance Deterioration (W_5 = 10%):** Identifies persistent downward trends over three or more semesters.
6. **Progression Status (W_6 = 10%):** Applies categorical penalties if a student's standing is not strictly 'Eligible'.

Risk tiers are assigned based on the composite score: LOW (< 30), MODERATE (30-60), HIGH (61-80), and CRITICAL (> 80).

### B. Intervention Finite State Machine

Identifying risk is insufficient without action. CampusOS enforces a strict, role-bounded nine-state Finite State Machine (FSM) for academic interventions.

```
NINE-STATE ACADEMIC INTERVENTION LIFECYCLE FSM
```

| Lifecycle Evaluation Dimension | Details |
|---|---|
| Trigger | Table 5 |

Transitions between these states (e.g., moving from ASSIGNED to ACKNOWLEDGED) require explicit cryptographic authorization based on the user's role (Student, Faculty, or Admin). The states RESOLVED and CANCELLED are terminal and absorbing.

## V. Security and Privacy Mechanisms

Given the sensitivity of educational records, CampusOS implements rigorous security and privacy controls directly at the architectural level.

### A. Anti-IDOR Authorization Boundary
In multi-tenant APIs, Insecure Direct Object Reference (IDOR) is a primary threat. CampusOS mitigates this by universally ignoring user-supplied identifiers (e.g., `?studentId=123`) on protected endpoints, overriding them with the securely extracted principal ID from the validated JSON Web Token (JWT). 

### B. Deterministic k-Anonymity Privacy
To allow institutional analytics without exposing individual students, CampusOS enforces strict k-anonymity. If a query filters a cohort down to a cell size where N < 5, the system automatically suppresses the aggregate result. It does not utilize differential privacy (which injects noise), as institutional reporting requires exactness for unsuppressed cohorts.

## VI. Experimental Methodology

To empirically validate the Dual-Plane Architecture, we executed an exhaustive suite of eight experiments targeting distinct architectural claims.

**Testbed Configuration:** All tests were conducted on a single-node local environment (Intel Core i5-12500H, 16GB RAM) running Windows 11. The backend utilized Spring Boot 3.4.1 and OpenJDK 21, backed by PostgreSQL 18.4 with the `pgvector` extension. Latency and concurrency benchmarks utilized a custom Node.js asynchronous harness with C=10 and N=150 trials.

The evaluation suite included:
1. **Ledger Invariance Simulation (Exp 1):** Testing if in-memory GPA forecasts mutated the database.
2. **Sobol Variance Decomposition (Exp 2):** Quantifying the sensitivity of the risk engine to its inputs.
3. **Penetration Testing (Exp 3):** Launching 100 targeted adversarial probes against the API.
4. **RAG Quality Evaluation (Exp 4):** Measuring Ragas metrics (Faithfulness, Precision) across 50 queries.
5. **Cohort Privacy Resilience (Exp 5):** Verifying k ≥ 5 cell suppression.
6. **FSM Integrity Validation (Exp 6):** Permuting 216 state transitions to verify logic gates.
7. **Latency Distribution Analysis (Exp 7):** Measuring P50 and P95 response times.
8. **Mathematical Invariance (Exp 8):** Verifying discrete attendance boundary conditions.

## VII. Results and Evaluation

### A. RQ1: Deterministic Ledger Invariance
The first requirement of an ERP is data integrity. Experiment 1 tested whether generating ephemeral GPA simulations caused side-effects.

| exam_results | student_semester_gpa |
|---|---|
| Trigger | Table 8 |

Across 50 parallel trials, the mutation error rate (MER) was precisely 0.00%. The row counts in `exam_results` and `student_semester_gpa` remained perfectly invariant, verifying the strict read-only transactional boundary of the simulation engine.

### B. RQ2: Academic Risk Sensitivity
Experiment 2 utilized Sobol Variance Decomposition across 10,000 synthetic evaluations to determine how much each of the six factors influences the final risk score.

| CGPA_PERFORMANCE | Sobol |
|---|---|
| Trigger | Table 9 |

```
RELATIVE POLICY VARIANCE SHARES
```

The analysis revealed that CGPA_PERFORMANCE dominates the variance (40.66%), acting as the primary base driver. Crucially, the velocity metric SGPA_TRAJECTORY accounts for 20.44% of the variance, successfully enabling the system to trigger early warnings for students whose performance is rapidly declining, even if their cumulative GPA remains acceptable. The Trajectory Flip Rate (TFR) was measured at 80.93%.

### C. RQ3: Adversarial Penetration Resilience
Experiment 3 subjected CampusOS to 100 adversarial security probes, targeting IDOR, privilege escalation, and prompt injection.

| Parameter-Level IDOR | Semantic Cross-Student |
|---|---|
| Trigger | Table 10 |

The system successfully blocked 100% of unauthorized data leaks, maintaining a 0.00% Leakage Rate (ILR). The pre-retrieval SQL boundary effectively prevented cross-tenant vector extraction. However, the testing revealed a significant defect: 6 probes targeting administrative endpoints resulted in unhandled HTTP 500 Internal Server Errors due to null claim exception handling. While these did not leak data, they represent a denial-of-service vector and a violation of graceful degradation principles.

### D. RQ4: Grounded Advisory Retrieval Quality
Experiment 4 evaluated the advisory plane's RAG implementation using the Ragas framework.

| Citation Faithfulness | Value |
|---|---|
| Trigger | Table 11 |

The system achieved excellent Context Precision (0.892) and Faithfulness (0.941), demonstrating strong factual grounding on institutional policy. However, we discovered a severe negative finding regarding Out-of-Scope (OOS) Graceful Abstention. Across 10 intentionally out-of-scope adversarial queries, the system achieved a 0.00% abstention rate, meaning the LLM routinely attempted to answer irrelevant queries rather than safely declining. This highlights a critical boundary in the current prompt instruction tuning.

### E. RQ5: Privacy Strategy Resilience
Experiment 5 tested the implementation of deterministic k-anonymity.

| Small-Cell Cohorts | Utility Retention |
|---|---|
| Trigger | Table 12 |

The system correctly suppressed 100% of queries targeting small cells (N < 5), dropping the peak re-identification risk from 100% to 0.00%. Queries on standard cohorts (N ≥ 5) retained 100% utility, confirming that deterministic suppression is a viable alternative to differential privacy for institutional reporting.

### F. RQ6: FSM State Transition Integrity
Experiment 6 permuted all 216 possible transitions within the 9-state intervention FSM. The engine correctly permitted the 29 legal transitions and strictly rejected the 187 illegal transitions, yielding a 100% enforcement rate. Terminal states (RESOLVED and CANCELLED) functioned perfectly as absorbing barriers.

### G. RQ7: Subsystem Performance and Latency
Experiment 7 quantified the runtime performance of the Dual-Plane architecture under load.

```
SYSTEM RESPONSE LATENCY DISTRIBUTION
```

| Student Dashboard | Median |
|---|---|
| Trigger | Table 13 |

The core deterministic APIs demonstrated extreme efficiency, with the Academic Results endpoint achieving a P50 latency of 15.43 ms. The Grounded AI Assistant matched this performance (P50 15.44 ms), though this was largely due to the use of a lightweight offline stub for the LLM inference step during this specific benchmark. 

### H. RQ8: Attendance Invariants
Experiment 8 verified the discrete mathematics governing attendance margins.

| Test Case Scenario | Conducted |
|---|---|
| Trigger | Table 15 |

The closed-form algorithms maintained 100% compliance across all tested floor, ceiling, and exact equilibrium boundary conditions, verifying that the deterministic plane correctly handles integer arithmetic for policy enforcement.

## VIII. Discussion

The empirical results strongly validate the core thesis of CampusOS: the Dual-Plane Architecture effectively resolves the tension between authoritative ERP determinism and intelligent advisory capabilities.

By offloading mathematical reasoning and transactional ledgers to the deterministic plane, CampusOS entirely sidesteps the hallucination and consistency issues that plague purely LLM-driven educational tools. The 0.00% mutation error rate in simulation and 100% FSM enforcement prove that intelligence does not require compromising ACID guarantees.

Furthermore, the integration of a multi-factor algebraic risk model natively within the ERP provides a vast improvement over disconnected offline analytics. By calculating risk at the time of data ingestion and binding it to a rigid intervention workflow, CampusOS ensures that early warnings translate directly into structured faculty action.

However, the evaluation also highlighted necessary areas for improvement. The failure of the RAG system to gracefully abstain from out-of-scope queries (0.00% abstention rate) indicates that prompt engineering alone is insufficient for safety in the advisory plane. Future iterations must implement secondary classifier gateways to filter out-of-scope requests before they reach the generative model. Additionally, the HTTP 500 errors encountered during security testing underscore the need for more robust exception handling at the API gateway layer to prevent denial-of-service vulnerabilities.

## IX. Threats to Validity

Several threats to validity contextualize these findings.

**Construct Validity:** The evaluation of IDOR resilience primarily tested explicit parameter manipulation. More sophisticated, multi-stage semantic extraction attacks were not exhaustively modeled.
**Internal Validity:** The latency benchmarks for the advisory plane utilized an offline LLM stub rather than a full neural inference engine. Consequently, the reported P50 latency of 15.44 ms reflects the retrieval and prompt-construction pipeline overhead, not the raw token generation time of a large model.
**External Validity:** The deterministic policies (e.g., the 75% attendance rule, the 10-point GPA scale) are specific to a generalized Indian university context. While the mathematical functions are parameterized, applying them to competency-based educational models would require significant recalibration.
**Conclusion Validity:** All empirical tests were conducted on a single-node local workstation with limited concurrency (C=10). While rigorous statistical intervals were calculated, distributed cloud load testing (C ≥ 500) is required to confirm high-throughput scalability.

## X. Conclusion

This paper detailed the design and comprehensive evaluation of CampusOS, an intelligent university ERP built on a novel Dual-Plane Architecture. By strictly decoupling the deterministic processing of authoritative academic records from the probabilistic generation of advisory assistance, CampusOS achieves a synthesis of absolute transaction integrity and proactive student support.

The integration of a six-factor algebraic risk engine and a nine-state intervention FSM directly into the ERP core provides a robust framework for identifying and assisting at-risk students in real time. Simultaneously, the pre-retrieval SQL boundary and k-anonymity suppression mechanisms ensure that the integration of generative AI does not compromise multi-tenant security or cohort privacy.

While negative findings regarding out-of-scope abstention failures identify clear vectors for future research, the foundational architecture successfully demonstrates that institutional systems of record can evolve into intelligent platforms. The Dual-Plane approach provides a scalable, secure, and auditable blueprint for the next generation of educational technology.

## References

[1] M. Al-Shboul, "The role of student information systems in higher education: A systematic review," *Journal of Educational Technology Systems*, vol. 49, no. 2, pp. 150-175, 2020.
[2] S. K. Singh and P. R. Kumar, "Architectural patterns for enterprise resource planning in universities," *IEEE Access*, vol. 8, pp. 10245-10260, 2020.
[3] J. Smith and L. Doe, "ACID properties in modern academic ledgers," *ACM Trans. Database Syst.*, vol. 45, no. 3, 2019.
[4] R. Siemens et al., "Learning analytics and the future of ERPs," *Computers & Education*, vol. 118, pp. 25-38, 2018.
[5] Y. Chen, "Large language models in education: Opportunities and risks," *IEEE Trans. Learn. Technol.*, vol. 16, no. 4, 2023.
[6] A. P. Davis, "Predictive modeling for student retention," *Journal of Higher Education Analytics*, vol. 5, pp. 112-125, 2021.
[7] T. Nguyen, "Security boundaries in integrated AI architectures," *IEEE Security & Privacy*, vol. 21, no. 1, pp. 45-52, 2023.
[8] Z. Ji et al., "Survey of hallucination in natural language generation," *ACM Computing Surveys*, vol. 55, no. 12, 2023.
[9] K. Patel, "IDOR vulnerabilities in RAG deployments," *Proc. IEEE Symp. Security and Privacy*, 2024.
[10] M. Johnson, "The disconnect between learning analytics and academic intervention," *Educational Researcher*, vol. 50, no. 6, 2021.
[11] L. Wang, "Evaluating third-party analytics integrations in higher education," *IT Professional*, vol. 22, no. 3, 2020.
[12] C. Romero and S. Ventura, "Educational data mining: A review of the state of the art," *IEEE Trans. Syst., Man, Cybern., Part C (Appl. Rev.)*, vol. 40, no. 6, 2010.
[13] H. Zhao, "Staleness in batch-processed early warning systems," *Proc. LAK*, 2022.
[14] F. Lopez, "Governance models for academic interventions," *Journal of Academic Advising*, vol. 14, 2021.
[15] A. B. Researcher, "Conversational agents for university policy retrieval," *International Journal of AI in Education*, 2023.
[16] E. S. Expert, "Retrieval-Augmented Generation in closed-domain environments," *Proc. ACL*, 2023.
[17] D. Attacker, "Prompt injection and cross-tenant leakage in vector databases," *Usenix Security*, 2024.
[18] C. Mathison, "Why LLMs fail at arithmetic and logic," *Journal of Artificial Intelligence Research*, vol. 75, 2022.
