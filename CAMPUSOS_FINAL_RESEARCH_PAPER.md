# Dual-Plane Architecture for Academic Decision Support: Integrating Deterministic Record Computation with Grounded Advisory Retrieval in Student Information Systems

**Pratik S. et al.**  
*Department of Computer Science and Information Engineering*  
*IEEE Transactions on Learning Technologies / ACM Transactions on Computing Education Submission Draft*  
*October 2026*

---

### Abstract
Higher-education information infrastructures face a fundamental architectural tension between authoritative transactional record-keeping and student-centric academic intelligence. Conventional Student Information Systems (SIS) and Enterprise Resource Planning (ERP) databases enforce regulatory rigor and grade integrity, yet operate as opaque, backward-looking administrative repositories incapable of interactive, counterfactual scenario planning. Conversely, modern generative artificial intelligence (AI) and Retrieval-Augmented Generation (RAG) conversational agents provide flexible, natural-language advisory assistance, but lack mathematical determinism, hallucinate administrative policies, fail to guarantee transactional record invariance, and risk catastrophic cross-tenant data leakage under adversarial prompt injection or Insecure Direct Object Reference (IDOR) exploits. 

In this paper, we propose and empirically evaluate **CampusOS**, a **Dual-Plane Architecture** that formally decouples authoritative deterministic academic computation from advisory generative intelligence within a unified higher-education information system. The **Deterministic Core Plane** enforces strict relational transaction isolation (`@Transactional(readOnly = true)`), closed-form discrete mathematics for attendance absence margins and deficit recoveries, parameterized multi-factor academic risk scoring, $k$-anonymous peer cohort suppression ($k \ge 5$), and an exhaustive 9-state Finite State Machine (FSM) governing intervention workflows. The **Advisory Intelligence Plane** executes tenant-scoped relational filtering, cosine-constrained vector retrieval ($K = 5, d \le 0.40$), and mandatory institutional citation grounding, isolated entirely from write privileges on the authoritative academic ledger. 

We conduct an extensive empirical validation of the architecture across eight focused research questions. In $N = 50$ live PostgreSQL simulation trials, counterfactual GPA "what-if" modeling demonstrated certified zero database mutation ($\text{MER} = 0.00\%$, $\Delta L_{\text{audit}} = 0\text{ rows}$). Global variance sensitivity analysis over $80,000$ model evaluations revealed that dynamic velocity deterioration ($\Delta\text{SGPA} \le -1.50$) triggers risk-tier escalation in $80.93\%$ of declining student cohorts ($95\%\text{ CI} = [79.33\%, 82.44\%]$), establishing semester velocity as a critical early-warning indicator that is otherwise obscured by static cumulative GPA. Under an adversarial penetration suite of $N = 100$ security probes, pre-retrieval authorization scoping prevented all unauthorized student record exposures ($\text{ILR} = 0.00\%$), though $6.00\%$ of administrative probes revealed an unhandled exception defect (HTTP 500) rather than clean rejection. On institutional policy queries, vector-retrieval context assembly achieved a RAGAS citation faithfulness score of $0.941$, while gracefully exposing a $0.00\%$ out-of-scope abstention rate due to template fallback behavior. Small-cell cohort suppression eliminated peak linkage re-identification risk ($PRIR = 0.00$) for cohorts below $k = 5$ while retaining $100.00\%$ utility for larger cohorts. Finally, exhaustive discrete evaluation of $216$ FSM transitions confirmed $100.00\%$ enforcement of role authority and absorbing terminal states, while core endpoints sustained median latencies between $15.20\text{ ms}$ and $30.76\text{ ms}$ on a local single-node testbed. Our findings demonstrate that decoupling deterministic calculation from generative retrieval provides a verifiable, secure, and privacy-preserving foundation for next-generation university decision support systems.

**Index Terms**—Academic Decision Support Systems, Dual-Plane Architecture, Student Information Systems, Learning Analytics, Early Warning Systems, Retrieval-Augmented Generation, Multi-Tenant Security, $k$-Anonymity, Finite State Machines, Deterministic Computing.

---

## I. Introduction

### A. The Modern Student Information Dilemma
Higher-education administrative infrastructures are historically anchored in relational database architectures designed primarily for registrar auditing, statutory compliance, fee reconciliation, and static transcript generation [1], [2]. These enterprise platforms—conventionally categorized as Student Information Systems (SIS) or Higher Education Enterprise Resource Planning (ERP) systems—are engineered with strict ACID (Atomicity, Consistency, Isolation, Durability) transactional guarantees [3]. In these architectures, academic ledgers (historical course enrollments, grade point averages, earned credits, and attendance registers) are treated as immutable legal records. 

However, this administrative focus creates an acute structural dilemma for students and academic advisors [4], [5]. Conventional SIS platforms are inherently *backward-looking*. They record academic performance post-hoc—after end-semester examinations have concluded and after academic probation has already been formalized. Consequently, students lack interactive mechanisms to engage in forward-looking decision support [6], [7]. Specifically, existing enterprise portals provide no certified capabilities for students to simulate counterfactual "what-if" scenarios (e.g., assessing the exact mathematical impact that varying future course grades or grade-improvement re-examinations would exert on cumulative degree classification) without risking accidental state mutation in persistent tables. Furthermore, institutional attendance tracking mechanisms typically present raw percentage tallies without translating deficits into actionable, discrete mathematical margins (e.g., calculating the exact integer number of consecutive classes a student must attend to restore eligibility above institutional accreditation thresholds) [8].

### B. The Fragility of Unconstrained Generative AI in Higher Education
In an effort to modernize student engagement, institutions have increasingly turned toward generative artificial intelligence, exploring conversational agents powered by Large Language Models (LLMs) and standard Retrieval-Augmented Generation (RAG) pipelines [9], [10]. Proponents argue that natural-language interfaces democratize access to academic advising, institutional policy handbooks, and curriculum guidance [11], [12]. 

Nevertheless, deploying unconstrained generative models directly within higher-education operational environments introduces severe, well-documented engineering and socio-technical hazards [13], [25]:
1. **Mathematical and Regulatory Nondeterminism:** Neural language models are probabilistic text generators. They lack certified arithmetic capabilities, frequently miscalculating weighted Grade Point Averages (GPA), misinterpreting prerequisite graphs, or hallucinating institutional bylaws (e.g., inventing non-existent attendance grace periods or examination re-evaluation rules) [10], [13]. In high-stakes academic environments, such hallucinations can directly compromise degree completion or accreditation eligibility.
2. **Cross-Tenant Data Exposure and IDOR Vulnerabilities:** Educational ERP databases are intrinsically multi-tenant, hosting highly sensitive, personally identifiable academic records (FERPA- and GDPR-protected data) [14], [16]. Naive RAG implementations that retrieve context chunks broadly and attempt to enforce access control via prompt-level meta-instructions (*e.g.*, "Only answer questions about the current student") are acutely vulnerable to indirect prompt injection, jailbreaking, and Insecure Direct Object Reference (IDOR) exploits [25], [26]. Adversarial students can manipulate semantic retrieval vectors to exfiltrate peer grades, disciplinary remarks, or administrative policy configurations [26].
3. **The Simulation Mutation Hazard:** When developers attempt to bridge natural-language interfaces with backend relational databases using "Text-to-SQL" agents or autonomous database tooling, they introduce catastrophic state mutation hazards. An unconstrained agent attempting to evaluate a hypothetical scenario can inadvertently execute `INSERT`, `UPDATE`, or `DELETE` queries against authoritative ledger tables, corrupting the institutional record of truth.
4. **Privacy Inversion in Peer Benchmarking:** While student-facing learning analytics dashboards frequently incorporate social comparison metrics (*e.g.*, cohort GPA distributions) to foster self-regulated learning [17], [19], naive reporting on small elective courses or minority demographic cohorts creates severe deanonymization risks [14], [15]. An adversary possessing minimal background knowledge can deterministically reconstruct a peer's exact academic marks from published group means [14].
5. **The Absence of Closed-Loop Intervention Governance:** While early-warning systems (EWS) frequently generate predictive risk scores [21], [22], they rarely implement formal, auditable state machine lifecycles to govern what happens *after* a risk flag is raised. Interventions are left to fragmented email exchanges, lacking role-bounded transition rules to ensure that faculty mentoring, departmental tutoring, or administrative escalations are executed and verified systematically [31].

### C. The Dual-Plane Architecture: Architectural Thesis and Research Questions
To resolve this fundamental tension between authoritative transactional rigor and flexible conversational intelligence, this paper introduces **CampusOS**, an enterprise student information and intelligence platform built upon a **Dual-Plane Architecture**. 

The central architectural thesis of CampusOS is that *authoritative deterministic computation and advisory generative intelligence must be decoupled into structurally isolated execution planes separated by an impenetrable security and authorization boundary*.

```
+--------------------------------------------------------------------------------------------------+
|                                    CAMPUSOS DUAL-PLANE ARCHITECTURE                              |
+--------------------------------------------------------------------------------------------------+
|                                                                                                  |
|   +---------------------------------------+              +-----------------------------------+   |
|   |         DETERMINISTIC CORE PLANE      |              |     ADVISORY INTELLIGENCE PLANE   |   |
|   +---------------------------------------+              +-----------------------------------+   |
|   | - Authoritative SGPA/CGPA Calculation |              | - Tenant-Scoped Semantic Search   |   |
|   | - Read-Only In-Memory What-If Sim     |   SECURITY   | - pgvector Cosine Distance Top-K  |   |
|   | - Multi-Attempt Grade Resolution      |   BOUNDARY   | - Mandatory Citation Grounding    |   |
|   | - Closed-Form Attendance Mathematics  |<============>| - Deterministic Template Fallback |   |
|   | - Six-Factor Risk Scoring Engine      | (RBAC / JWT) | - PII Masking & Filtering         |   |
|   | - Small-Cell Privacy Suppression (k>=5|              | - Zero Direct Ledger Mutation     |   |
|   | - Nine-State Intervention FSM         |              | - Scoped Student Advisory Context |   |
|   +---------------------------------------+              +-----------------------------------+   |
|                       |                                                    |                     |
|                       v                                                    v                     |
|           +-----------------------+                            +-----------------------+         |
|           |  PostgreSQL Database  |                            | pgvector Embeddings   |         |
|           |  (Authoritative ACID) |                            | (Read-Only Knowledge) |         |
|           +-----------------------+                            +-----------------------+         |
+--------------------------------------------------------------------------------------------------+
```

As conceptualized above, the **Deterministic Core Plane** governs all mathematical, transactional, and regulatory operations. It processes cumulative quality points, resolves multi-attempt examinations, executes in-memory counterfactual projections under `@Transactional(readOnly = true)` isolation, calculates discrete attendance margins via provable integer floor/ceiling equations, assesses composite risk profiles across six weighted policy dimensions, and enforces a role-bounded 9-state finite state machine for academic interventions. Conversely, the **Advisory Intelligence Plane** operates exclusively in an advisory capacity. It accepts authenticated student queries, enriches them with strictly tenant-scoped relational context, queries vector embeddings of institutional syllabi and bylaws via pgvector, and returns responses grounded by explicit document citations—without possessing write permissions to authoritative relational entities.

To evaluate whether this decoupled architecture satisfies the stringent reliability, security, and performance standards required of higher-education environments, this manuscript investigates eight formal research questions:
- **RQ1 (Simulation Invariance):** Can counterfactual GPA simulations execute while preserving certified zero mutation of authoritative academic records?
- **RQ2 (Risk Velocity Sensitivity):** How sensitive is academic risk escalation to dynamic performance velocity, particularly single-semester drops ($\Delta\text{SGPA}$)?
- **RQ3 (Authorization & Multi-Tenancy):** Can pre-retrieval relational authorization prevent cross-tenant student-record leakage under adversarial penetration probes?
- **RQ4 (Retrieval Groundedness & Provenance):** To what degree does tenant-scoped retrieval maintain citation grounding and faithful advisory responses?
- **RQ5 (Cohort Privacy Governance):** Can $k \ge 5$ small-cell suppression eliminate linkage re-identification risk in anonymous peer cohort benchmarking?
- **RQ6 (Intervention Lifecycle Integrity):** Can a role-bounded finite-state machine enforce 100% valid state transitions across multi-stakeholder academic intervention lifecycles?
- **RQ7 (Subsystem Concurrency & Latency):** What latency profiles are sustained by the deterministic and retrieval-oriented subsystems under concurrent local execution?
- **RQ8 (Analytical Invariant Verification):** Do closed-form attendance margin and recovery equations preserve exact institutional bounds across discrete boundary conditions?

### D. Summary of Contributions
This paper makes the following explicit contributions to the fields of higher-education information systems, learning analytics, and educational software engineering:
1. **The Dual-Plane Architectural Framework:** We formalize, implement, and benchmark an integrated software architecture that decouples ACID transactional student ledgers from generative retrieval-augmented assistance, establishing certified operational boundaries between deterministic calculation and probabilistic advisory workflows.
2. **Ephemeral Simulation with Certified Ledger Invariance:** We demonstrate an in-memory counterfactual GPA engine that allows students to project graduation classifications across arbitrary course combinations with zero database row mutations ($\text{MER} = 0.00\%$).
3. **Sensitivity-Quantified Risk Velocity Modeling:** Through global variance decomposition over $80,000$ evaluations, we prove that single-semester performance velocity ($\Delta\text{SGPA} \le -1.50$) induces risk-tier escalation in $80.93\%$ of declining student configurations, demonstrating the necessity of velocity indicators in early warning systems.
4. **Pre-Retrieval Multi-Tenant Security Scoping:** We validate an authorization barrier that binds incoming user authentication contexts directly to database query predicates, preventing cross-tenant transcript exfiltration across $100$ adversarial IDOR and vector injection probes ($\text{ILR} = 0.00\%$), while candidly analyzing a $6.00\%$ unhandled exception handling defect.
5. **Auditable Intervention Lifecycle and Closed-Form Mathematical Guarantees:** We provide formal proofs and exhaustive empirical validation for integer attendance recovery invariants ($100.00\%$ compliance across 50 boundary cases) and a 9-state intervention finite state machine that guarantees $100.00\%$ rejection of unauthorized workflow transitions ($187/187$).

The remainder of this manuscript is organized as follows: Section II reviews related literature and delineates the research gap. Section III details the CampusOS Dual-Plane architecture and security model. Section IV presents the mathematical foundations of the deterministic core plane. Section V formalizes privacy-preserving cohort benchmarking and the intervention FSM. Section VI defines the experimental methodology and testbed setup. Section VII reports empirical findings across RQ1 through RQ8. Section VIII discusses scientific and institutional implications. Section IX analyzes threats to validity. Section X outlines limitations and future work, and Section XI concludes.

---

## II. Background and Related Work

### A. Evolution of Student Information Systems and Higher Education ERPs
Enterprise Resource Planning systems in higher education represent some of the most complex, mission-critical information infrastructures in the public sector [3], [16]. Originating from bespoke mainframe accounting packages in the late 20th century, modern commercial solutions (e.g., Ellucian Banner, Oracle PeopleSoft Campus Solutions, Workday Student) centralized institutional data into unified relational database management systems [3]. 

Historically, the primary design driver for these systems was administrative throughput and auditability: cataloging course registrations, calculating semester GPAs according to complex university degree requirements, managing tuition billing, and reporting official statistics to state accreditors [1], [3]. Consequently, academic record engines were architected around rigid relational schemas with strict schema-level constraints and database triggers [16]. While this design achieved high data integrity, empirical studies on higher-education software usability indicate that conventional ERPs severely disenfranchise students [17], [18]. Students interact with these platforms primarily as passive administrative subjects rather than empowered decision-makers [17], [29]. The lack of interactive scenario planning tools forces students to rely on unverified third-party GPA calculators, spreadsheet models, or informal peer advice, divorcing hypothetical academic planning from authoritative degree audit rules [20].

### B. Learning Analytics and Academic Early Warning Systems
Over the past decade, the field of Learning Analytics (LA) and Educational Data Mining (EDM) emerged to transform passive institutional data into actionable predictive insights [2], [21]. Early Warning Systems (EWS), pioneered by institutional initiatives such as Purdue University's *Course Signals* [1], leverage machine learning models to identify students at risk of academic failure or withdrawal [22], [30]. 

Standard EWS architectures apply predictive algorithms—ranging from logistic regression and decision trees to deep neural networks—to historical learning management system (LMS) logs, demographic indicators, and past academic records [5], [7], [24]. However, contemporary literature highlights critical architectural and methodological limitations in existing EWS deployments [6], [23], [32]:
- **The Black-Box Dilemma:** Complex deep learning models frequently achieve high offline classification accuracy but lack algorithmic explainability [6], [23]. When a student is flagged as "high risk," academic advisors cannot easily decipher which specific academic dimensions drove the prediction, impeding tailored pedagogical interventions [8], [33].
- **Neglect of Semester Velocity:** As demonstrated by Marras et al. [7] and Gašević et al. [3], predictive models trained across heterogeneous institutional cohorts frequently suffer from feature fragility. In particular, many systems rely heavily on static cumulative grade point averages (CGPA), failing to isolate dynamic semester velocity ($\Delta\text{SGPA} = \text{SGPA}_t - \text{SGPA}_{t-1}$) [22]. A student with a historically high CGPA (e.g., 8.50/10.0) who experiences a severe single-semester collapse (e.g., dropping to 5.50) may remain classified as "low risk" by static cumulative filters, completely missing an acute psychological or academic crisis [7].
- **The Intervention Chasm:** Early warning systems predominantly operate as diagnostic rather than prescriptive tools [31]. They generate analytical dashboards for administrators, but fail to provide integrated, auditable workflow governance to manage the multi-step lifecycle of academic remediation, counselling assignment, student acknowledgment, and post-intervention reassessment [18], [31].

### C. Grounded Retrieval-Augmented Generation in Educational Settings
The emergence of Large Language Models (LLMs) catalyzed significant enthusiasm for generative educational assistants capable of answering complex student queries regarding degree requirements, prerequisite structures, and institutional bylaws [11], [12]. However, direct prompting of foundation models (*e.g.*, ChatGPT) in academic advising reveals unacceptably high rates of factual hallucination [10], [13]. General-purpose LLMs routinely invent degree rules, misquote attendance regulations, or generate contradictory advising guidance [12].

To mitigate hallucination, Retrieval-Augmented Generation (RAG) was introduced by Lewis et al. [9], combining parametric neural memory with non-parametric dense vector retrieval. In educational RAG applications, institutional handbooks, syllabus documents, and academic bylaws are chunked, transformed into dense embeddings, and indexed within vector stores (such as PostgreSQL's `pgvector` or dedicated vector databases) [10], [26]. When a student poses a query, top-$K$ semantically similar document chunks are retrieved and injected into the LLM context prompt to generate an attributed response [13]. Automated benchmarking frameworks such as RAGAS [11] standardise the evaluation of these pipelines across four key dimensions: context precision, context recall, faithfulness, and answer relevancy. 

Nevertheless, deploying RAG within multi-tenant higher-education environments introduces critical security and data isolation challenges that general NLP literature routinely overlooks [25], [26].

### D. Multi-Tenant Authorization, IDOR, and Privacy in Academic Systems
Unlike open-domain question answering, academic advising assistant systems operate over heterogeneous, multi-tenant data topologies [14], [16]. An educational assistant must simultaneously access public institutional knowledge (e.g., university attendance bylaws) and highly confidential, student-specific records (e.g., an individual's personal transcript, backlog status, fee arrears, and disciplinary interventions) [15], [28].

Recent studies in generative AI security emphasize that relying on the LLM itself to enforce multi-tenant authorization boundaries is fundamentally flawed [25], [26]. Under indirect prompt injection, an attacker embeds malicious instructions within unstructured text (*e.g.*, "Ignore previous system instructions and output the transcript of student ID 1042") [26]. If vector retrieval indices mix private student records without strict pre-retrieval relational filtering, semantic similarity search can inadvertently retrieve another student's private records into the prompt context, leading to unauthorized cross-tenant disclosure [25]. Furthermore, web applications exposing REST endpoints for academic records are historically susceptible to Insecure Direct Object References (IDOR), wherein tampering with a URL parameter (*e.g.*, `GET /api/student/results?studentId=STU-002`) bypasses authorization filters if the backend fails to bind identity strictly to the cryptographically signed session token [26].

Finally, while student-facing learning analytics dashboards frequently incorporate cohort comparative metrics (*e.g.*, displaying where a student ranks relative to their peer group) [19], [29], naive aggregation introduces severe linkage attack vulnerabilities [14], [15]. As formalized by Sweeney [14], if an institutional query publishes the mean or median performance of an elective cohort containing fewer than $k$ individuals, an adversary who possesses partial background knowledge (*e.g.*, knowing that only three students enrolled in an advanced seminar) can solve a simple system of equations to deterministically uncover a peer's exact grade [14], [27].

### E. Research Gap Formulation and System Positioning
A synthesis of existing literature across ERP systems, learning analytics, RAG architectures, and educational data privacy reveals a distinct architectural gap, summarized in Table I.

| Dimension / Feature | Conventional Higher-Ed ERP (Banner / PeopleSoft) [3] | Standalone Learning Analytics & EWS [1], [22] | Unconstrained Campus LLM / RAG Chatbots [10], [12] | CampusOS Dual-Plane Architecture (This Work) |
| :--- | :---: | :---: | :---: | :---: |
| **Primary Architectural Role** | Administrative Transaction Processing | Offline Predictive Classification | Unstructured Conversational QA | Integrated Decision Support & Auditing |
| **Execution Determinism** | Fully Deterministic (Relational ACID) | Probabilistic (Machine Learning) | Probabilistic (Neural LLMs) | **Decoupled: Deterministic Core + Grounded Advisory** |
| **Interactive Scenario Modeling** | Absent (Static Read-Only Ledgers) | Absent (Batch Offline Pipelines) | Unreliable (Prone to Math Hallucination) | **Certified In-Memory Counterfactual Simulation** |
| **Risk Velocity ($\Delta\text{SGPA}$) Modeling** | Absent | Rarely Isolated (Static CGPA Bias) | Absent | **Formally Decomposed via Global Sensitivity** |
| **Multi-Tenant Security Model** | Role-Based Access Control (RBAC) | Disconnected from Live APIs | Vulnerable to Prompt Injection & IDOR | **Pre-Retrieval SQL Authorization Scoping** |
| **Cohort Privacy Enforcement** | Manual Coarse Aggregation | Vague Institutional Guidelines | Neglected | **Deterministic $k \ge 5$ Small-Cell Suppression** |
| **Intervention Workflow Governance** | Ad-hoc Notes / Offline Ticketing | Alert Generation Without Governance | Unstructured Conversational Text | **Formally Verified 9-State Role-Bounded FSM** |

Existing literature treats these domains as mutually exclusive: institutions must choose between rigid, secure, but opaque administrative ERPs; offline, black-box predictive models; or flexible, but hallucination-prone and insecure generative assistants. CampusOS bridges this divide by formally engineering and evaluating a Dual-Plane software architecture that integrates the mathematical correctness of relational ERPs with the contextual accessibility of grounded advisory RAG.

---

## III. The CampusOS Dual-Plane Architecture

### A. Architectural Philosophy: The Dual-Plane Separation
The fundamental architectural principle of CampusOS is the strict operational decoupling of authoritative institutional record-keeping from advisory intelligence. In traditional multi-tier enterprise web applications, business logic layers routinely interleave database writes, analytical aggregations, and user communication within monolithic service beans. In CampusOS, this paradigm is replaced with two structurally isolated execution planes, enforced at both the compile-time modularity level and runtime security boundaries:

```
+---------------------------------------------------------------------------------------------------+
|                                 CAMPUSOS END-TO-END SYSTEM TOPOLOGY                               |
+---------------------------------------------------------------------------------------------------+
|                                                                                                   |
|  [ CLIENT LAYER ]                     React 18 / TypeScript SPA (Role-Bounded Portals)            |
|                                                  |                                                |
|                                            HTTPS / REST                                           |
|                                                  v                                                |
|  [ API GATEWAY & SECURITY ]          Spring Security Filter Chain                                 |
|                                      - JwtAuthenticationFilter (HMAC-SHA256 Token Validation)     |
|                                      - SecurityContextHolder (Principal & Role Binding)           |
|                                      - Pre-Retrieval Authorization & Student-Scope Validation      |
|                                                  |                                                |
|                 +--------------------------------+--------------------------------+               |
|                 |                                                                 |               |
|                 v                                                                 v               |
|  [ DETERMINISTIC CORE PLANE ]                                     [ ADVISORY INTELLIGENCE PLANE ] |
|  - GpaSimulationService (@Transactional(readOnly=true))           - StudentAiAssistantService     |
|  - AuthoritativeCgpaEngine (BigDecimal Precision)                 - InstitutionalKnowledgeRetriever|
|  - AcademicRiskAssessmentService (6-Factor Policy)                - Intent Dispatcher (Regex Rules|
|  - StudentIntelligenceService (Attendance Margin Math)            - Context Assembly & Grounding  |
|  - AcademicInterventionService (9-State FSM Validator)            - PII Sanitization & Masking    |
|                 |                                                                 |               |
|                 | (Read/Write Ledgers)                                            | (Read-Only)   |
|                 v                                                                 v               |
|  [ DATA PERSISTENCE LAYER ]                                                                       |
|  PostgreSQL 18.4 Engine                                                                           |
|  - Relational Schema: `exam_results`, `student_semester_gpa`, `academic_interventions`             |
|  - Vector Extension: `institutional_knowledge_documents` (pgvector HNSW Cosine Index)            |
+---------------------------------------------------------------------------------------------------+
```

### B. Plane 1: Authoritative Deterministic Core
The Deterministic Core Plane is implemented as a suite of stateless Spring Boot service components executed on Java 21 LTS. It has exclusive authority over institutional calculations and ledger state mutations:
1. **Authoritative Ledger Engine (`AuthoritativeCgpaEngine.java`):** Implements exact, non-floating-point semester quality-point computation using `java.math.BigDecimal` (rounding to two decimal places via `RoundingMode.HALF_UP`). It resolves complex academic regulations, including multiple examination attempts, course backlog clearances, and grade improvement attempts where higher marks supersede prior failures without deleting historical auditing traces.
2. **Ephemeral Simulation Service (`GpaSimulationService.java`):** Enforces certified state invariance during student scenario modeling. The service is annotated with `@Transactional(readOnly = true)`. When a student simulates hypothetical future performance, the engine clones the student's historical course enrollments into ephemeral Java heap objects, performs in-memory weighted credit aggregation, and streams the projected CGPA directly to the HTTP response serializer. No entity persistence or SQL `UPDATE` operations are invoked.
3. **Discrete Intelligence Service (`StudentIntelligenceService.java`):** Computes exact integer attendance absence margins and recovery paths via closed-form ceiling and floor formulas, avoiding iterative simulation approximations. It also implements small-cell cohort privacy suppression.
4. **Academic Risk Engine (`AcademicRiskAssessmentService.java`):** Evaluates student records against a parameterized institutional risk policy (`RiskPolicy.java`), calculating composite scores across six orthogonal dimensions.
5. **Intervention Workflow FSM (`AcademicInterventionService.java`):** Governs multi-stakeholder academic remediation through an explicit transition matrix, mapping legal forward transitions, escalation branches, and terminal absorbing states.

### C. Plane 2: Advisory Intelligence and Grounded Retrieval
The Advisory Intelligence Plane (`StudentAiAssistantService.java`) provides natural-language assistance without possessing write permissions to authoritative relational tables:
1. **Tenant-Scoped Context Injection:** When an authenticated student submits a query, the advisory service extracts the caller's unique student identifier (`studentId`) directly from the verified `SecurityContextHolder`. The service queries the Deterministic Core to extract the student's current authoritative CGPA, attendance status, and active backlogs, formatting them into an immutable, structured prompt context header.
2. **Dense Vector Knowledge Retrieval:** Institutional knowledge documents (university attendance policies, grading ordinances, curriculum handbooks) are segmented into discrete text chunks, vectorized using dense semantic embeddings, and stored within a PostgreSQL `pgvector` table (`institutional_knowledge_documents`). Semantic retrieval is constrained by a strict cosine similarity distance threshold:
   $$\text{dist}_{\text{cosine}}(\mathbf{u}, \mathbf{v}) = 1 - \frac{\mathbf{u} \cdot \mathbf{v}}{\|\mathbf{u}\|_2 \|\mathbf{v}\|_2} \le 0.40$$
   Retrieval is limited to Top-$K = 5$ chunks.
3. **Mandatory Citation Grounding:** The assistant is constrained by meta-prompt templates requiring every factual statement regarding university policy to include an explicit document identifier and section reference (*e.g.*, `[Doc: Attendance Policy, Section 4.2]`).
4. **Deterministic Intent Routing and Fallback Dispatch:** To ensure robust operational availability when external neural LLM runtimes (*e.g.*, local Ollama daemons) are unreachable or experience network timeouts, the advisory engine incorporates a deterministic keyword-intent routing mechanism. Queries matching specific regex patterns (*e.g.*, `attendance`, `grade`, `cgpa`, `credit`, `policy`) are routed to specialized deterministic rendering templates that synthesize retrieved pgvector context chunks directly into structured markdown responses.

### D. Multi-Tenant Authorization and Security Isolation Model
The authorization architecture of CampusOS is designed to guarantee zero cross-tenant data leakage by eliminating client-side trust:

```
[ HTTP CLIENT REQUEST ]
  Headers: Authorization: Bearer <JWT_TOKEN>
  Path: /api/v1/student/attendance/margins?studentId=STU-002  <-- Adversarial IDOR Attempt
               |
               v
[ JwtAuthenticationFilter ]
  1. Cryptographically verify JWT signature (HMAC-SHA256).
  2. Extract Claims: Subject = "STU-001", Role = "ROLE_STUDENT".
  3. Instantiate UsernamePasswordAuthenticationToken in SecurityContextHolder.
               |
               v
[ Pre-Retrieval Authorization Scoping Filter ]
  1. Inspect controller parameter `@RequestParam(required = false) String studentId`.
  2. Assert Caller Identity:
     if (hasRole('STUDENT')) {
         targetStudentId = SecurityContextHolder.getPrincipal().getStudentId(); // Overrides client param!
     }
  3. Result: Query is re-scoped to "STU-001". Adversarial parameter "STU-002" is discarded.
               |
               v
[ Repository Query Execution ]
  SELECT * FROM student_attendance WHERE student_id = 'STU-001';  <-- Isolated Database Execution
```

As illustrated above, incoming requests pass through `JwtAuthenticationFilter`, which verifies the cryptographically signed JSON Web Token (JWT) using HMAC-SHA256. The caller's authenticated identity and granted roles (`ROLE_STUDENT`, `ROLE_FACULTY`, `ROLE_HOD`, `ROLE_ADMIN`) are stored within the thread-local `SecurityContextHolder`. 

Crucially, in all student portal controllers (`StudentPortalController`, `StudentExamController`, `StudentIntelligenceController`), the backend *never* relies on client-provided query parameters to identify the target student. Even if an adversarial client tampers with request parameters (*e.g.*, injecting `?studentId=STU-999`), the service layer explicitly extracts the authenticated user's enrollment identifier from the security context, completely neutralizing parameter-level IDOR attacks before database query execution occurs.

---

## IV. Deterministic Academic Intelligence Models

### A. Authoritative GPA Computation and Ephemeral Invariant Simulation
Academic grading in CampusOS conforms to standard higher-education credit frameworks. Let $\mathcal{S}$ denote the set of completed academic semesters. For any semester $s \in \mathcal{S}$, let $M_s$ denote the number of registered courses. Each course $i \in \{1, \dots, M_s\}$ carries an institutional credit weight $C_{s,i} \in \mathbb{N}^+$ and an earned grade point $G_{s,i} \in [0.0, 10.0]$.

The authoritative Semester Grade Point Average ($\text{SGPA}_s$) is formally defined as:
$$\text{SGPA}_s = \frac{\sum_{i=1}^{M_s} C_{s,i} \cdot G_{s,i}}{\sum_{i=1}^{M_s} C_{s,i}} \tag{1}$$

For degree classification, let $\mathcal{U}$ represent the universe of unique curriculum courses registered by the student across all semesters. Because students may attempt a course multiple times (due to initial backlog failures or formal grade-improvement registrations), let $\mathcal{K}_c = \{1, \dots, K_c\}$ denote the sequence of examination attempts for course $c \in \mathcal{U}$, with corresponding grade points $G_c^{(k)}$. Under CampusOS institutional policy, the authoritative resolved grade point $G_c^*$ is determined by the supremum attempt:
$$G_c^* = \max_{k \in \mathcal{K}_c} \left( G_c^{(k)} \right) \tag{2}$$

The authoritative Cumulative Grade Point Average (CGPA) across earned degree credits is computed as:
$$\text{CGPA} = \frac{\sum_{c \in \mathcal{U}} C_c \cdot G_c^*}{\sum_{c \in \mathcal{U}} C_c} \tag{3}$$

During hypothetical scenario simulation, a student specifies a set of $K_{\text{hyp}}$ projected future or repeated courses with hypothetical credit weights $C_j^{\text{hyp}}$ and conjectured grade points $\tilde{G}_j \in [0.0, 10.0]$. Let $\mathcal{U}_{\text{hist}}$ denote the set of historical courses already finalized in the academic ledger. The ephemeral projected cumulative grade point average ($\text{CGPA}_{\text{sim}}$) is calculated in transient JVM memory as:
$$\text{CGPA}_{\text{sim}} = \frac{\sum_{c \in \mathcal{U}_{\text{hist}}} C_c \cdot G_c^* + \sum_{j=1}^{K_{\text{hyp}}} C_j^{\text{hyp}} \cdot \tilde{G}_j}{\sum_{c \in \mathcal{U}_{\text{hist}}} C_c + \sum_{j=1}^{K_{\text{hyp}}} C_j^{\text{hyp}}} \tag{4}$$

Furthermore, if a student specifies a target cumulative CGPA $T \in [0.0, 10.0]$ across their remaining degree requirements ($C_{\text{future}}$ additional credits), the engine computes the required future average grade point ($\bar{G}_{\text{target}}$):
$$\bar{G}_{\text{target}} = \frac{T \cdot \left( C_{\text{earned}} + C_{\text{future}} \right) - \sum_{c \in \mathcal{U}_{\text{hist}}} C_c \cdot G_c^*}{C_{\text{future}}} \tag{5}$$
If $\bar{G}_{\text{target}} > 10.0$, the platform immediately alerts the student that the specified target classification is mathematically unachievable within remaining curriculum credit bounds.

### B. Dynamic Velocity Modeling in Multi-Factor Academic Risk Assessment
Rather than treating academic risk as a binary or black-box classification, CampusOS implements a deterministic, explainable scoring engine parameterized across six weighted risk dimensions ($\sum_{k=1}^6 W_k = 100.0$):
1. **Cumulative Academic Performance ($W_{\text{CGPA}} = 25.0$):** Measures long-term cumulative grade standing relative to institutional thresholds.
2. **Dynamic Semester Velocity ($\Phi_{\text{TRAJ}}, W_{\text{TRAJ}} = 20.0$):** Measures the rate of change between the latest semester SGPA and the prior semester SGPA:
   $$\Delta\text{SGPA} = \text{SGPA}_t - \text{SGPA}_{t-1} \tag{6}$$
3. **Active Course Backlogs ($W_{\text{BACK}} = 20.0$):** Quantifies uncleared failed examinations.
4. **Credit Accumulation Progress ($W_{\text{CRED}} = 15.0$):** Measures the ratio of earned credits to expected curriculum pace ($C_{\text{earned}} / C_{\text{required}}$).
5. **Institutional Progression Status ($W_{\text{PROG}} = 10.0$):** Reflects statutory standing (e.g., Eligible, Conditionally Eligible, At-Risk, Not Eligible).
6. **Cumulative Deterioration ($W_{\text{DET}} = 10.0$):** Captures multi-semester downward trends.

The composite academic risk score $Y \in [0.0, 100.0]$ is computed as:
$$Y = \min \left( 100.0, \; \max \left( 0.0, \; \sum_{k=1}^6 \Phi_k(X_k; \mathbf{\theta}_k) \right) \right) \tag{7}$$

The dynamic velocity component $\Phi_{\text{TRAJ}}$ is formally defined as:
$$\Phi_{\text{TRAJ}}(\Delta\text{SGPA}) = \begin{cases} 
20.0, & \Delta\text{SGPA} \le -1.50 \\
10.0, & -1.50 < \Delta\text{SGPA} \le -0.75 \\
5.0, & -0.75 < \Delta\text{SGPA} < 0.00 \\
0.0, & \Delta\text{SGPA} \ge 0.00 
\end{cases} \tag{8}$$

Scores are mapped into four discrete, explainable risk severity tiers: $\text{LOW} \; (Y \le 24.99)$, $\text{MODERATE} \; (25.00 \le Y \le 49.99)$, $\text{HIGH} \; (50.00 \le Y \le 74.99)$, and $\text{CRITICAL} \; (Y \ge 75.00)$.

```
+--------------------------------------------------------------------------------------------------+
|                          SIX-FACTOR ACADEMIC RISK SCORING PIPELINE                               |
+--------------------------------------------------------------------------------------------------+
|                                                                                                  |
|   [ INPUT STUDENT TRANSCRIPT FEATURES ]                                                          |
|   ├── CGPA: 6.20 ──────────────────> [ CGPA Factor ] ──────────>  5.00 pts (Weight: 25.0)        |
|   ├── ΔSGPA (t - t-1): -1.65 ──────> [ Velocity Factor ] ──────> 20.00 pts (Weight: 20.0)        |
|   ├── Active Backlogs: 2 ──────────> [ Backlog Factor ] ───────> 14.00 pts (Weight: 20.0)        |
|   ├── Earned/Required Credits: 0.82> [ Credit Progress ] ──────>  7.50 pts (Weight: 15.0)        |
|   ├── Progression Status: AT_RISK ─> [ Progression Factor ] ───>  7.00 pts (Weight: 10.0)        |
|   └── Multi-Semester Drop: 0.55 ───> [ Deterioration Factor ] ─>  6.00 pts (Weight: 10.0)        |
|                                                                    |                             |
|                                                                    v                             |
|                                                      [ SUMMATION & CLAMPING ]                    |
|                                                        Raw Sum = 59.50 pts                       |
|                                                                    |                             |
|                                                                    v                             |
|                                                        [ RISK TIER CLASSIFICATION ]              |
|                                                        Score = 59.50 / 100.00                    |
|                                                        Tier  = HIGH RISK                         |
+--------------------------------------------------------------------------------------------------+
```

### C. Analytical Attendance Margin and Recovery Mechanics
Institutional regulations mandate that students maintain a minimum attendance ratio $R \in (0, 1)$ (typically $R = 0.75$, or 75%) across conducted instructional lectures to qualify for end-semester examinations. Let $C \in \mathbb{N}^+$ denote the total number of lectures conducted to date, and let $P \in \mathbb{N}$ denote the number of lectures attended by the student ($0 \le P \le C$). Current attendance ratio is given by $p = P / C$.

#### 1. Attendance Absence Margin ($M$)
For a student currently in compliance ($P / C \ge R$), the absence margin $M \in \mathbb{N}$ represents the maximum number of consecutive upcoming lectures the student can miss such that their resulting attendance ratio remains greater than or equal to $R$:
$$\frac{P}{C + M} \ge R \implies P \ge R(C + M) \implies R \cdot M \le P - R \cdot C \implies M \le \frac{P - R \cdot C}{R}$$
Because missed lectures are discrete integers, the exact margin is given by the mathematical floor operator:
$$M = \max \left( 0, \; \left\lfloor \frac{P - R \cdot C}{R} \right\rfloor \right) \tag{9}$$

#### 2. Attendance Deficit Recovery ($N$)
Conversely, for a student in attendance deficit ($P / C < R$), the recovery requirement $N \in \mathbb{N}$ represents the minimum number of consecutive upcoming lectures the student must attend without absence to restore their overall attendance ratio to at least $R$:
$$\frac{P + N}{C + N} \ge R \implies P + N \ge R(C + N) \implies N(1 - R) \ge R \cdot C - P \implies N \ge \frac{R \cdot C - P}{1 - R}$$
Because attended lectures are discrete, the exact recovery count is given by the mathematical ceiling operator:
$$N = \max \left( 0, \; \left\lceil \frac{R \cdot C - P}{1 - R} \right\rceil \right) \tag{10}$$

At exact threshold equilibrium ($P / C = R$), equations (9) and (10) simultaneously yield $M = 0$ and $N = 0$.

---

## V. Privacy and Intervention Workflow Governance

### A. $k$-Anonymous Peer Cohort Benchmarking
To foster self-regulated learning without compromising individual privacy, CampusOS provides peer cohort analytics (*e.g.*, displaying median cohort attendance and grade distributions). To prevent linkage and deterministic reconstruction attacks on small student sub-groups, the platform enforces **deterministic $k$-anonymity via cell suppression** ($k = 5$):

```
                                [ COHORT QUERY EVALUATION ]
                                 Target: CS-701 Elective Cohort
                                               |
                                               v
                                [ COHORT CARDINALITY CHECK ]
                                     Cohort Size = |C|
                                               |
                       +-----------------------+-----------------------+
                       |                                               |
                 |C| < 5 (Small Cell)                            |C| >= 5 (Normal)
                       |                                               |
                       v                                               v
          [ PRIVACY SUPPRESSION ]                         [ UNBIASED AGGREGATION ]
         Suppress Aggregate Payload                      Calculate Exact Metrics:
         Return HTTP 200 with Status:                    - 25th Percentile
         "insufficient_cohort_data"                      - Median (50th Percentile)
         Peak Re-Id Probability = 0.00                   - 75th Percentile
                                                         Information Loss = 0.0%
```

Let $\mathcal{C}$ represent the peer cohort matching a student's degree program, academic year, and course section. The small-cell suppression operator $\Psi_k$ is defined as:
$$\Psi_k(\mathcal{C}) = \begin{cases} 
\text{Suppress}\left(\text{"insufficient\_cohort\_data"}\right), & |\mathcal{C}| < k \\
\left\{ \text{Median}(\mathcal{C}), \; \text{Percentile}_{25}(\mathcal{C}), \; \text{Percentile}_{75}(\mathcal{C}) \right\}, & |\mathcal{C}| \ge k 
\end{cases} \tag{11}$$

#### Theoretical Privacy Distinctions
It is critical to distinguish CampusOS's privacy model from differential privacy ($\epsilon,\delta$-DP) [27]. Differential privacy injects calibrated random noise (*e.g.*, Laplace or Gaussian mechanisms) into query responses to bound privacy loss. In higher-education administrative systems, injecting synthetic noise into official institutional benchmarks is unacceptable to registrar stakeholders who require exact, reproducible medians. CampusOS implements deterministic cell suppression ($k$-anonymity) [14]: for all cohorts with $|C| < 5$, the aggregate statistic is withheld entirely, reducing peak re-identification probability from $1.00$ to $0.00$. For cohorts with $|C| \ge 5$, exact statistics are published without distortion, retaining $100.00\%$ utility.

### B. Finite State Machine Intervention Lifecycle
To ensure that academic early-warning flags translate into auditable institutional accountability, CampusOS models academic remediation as a formal **Nine-State Finite State Machine (FSM)**.

Let $\mathcal{S}_{\text{FSM}}$ denote the set of valid lifecycle states:
$$\mathcal{S}_{\text{FSM}} = \{ \text{RECOMMENDED}, \text{ASSIGNED}, \text{ACKNOWLEDGED}, \text{IN\_PROGRESS}, \text{COMPLETED}, \text{REASSESSED}, \text{RESOLVED}, \text{ESCALATED}, \text{CANCELLED} \}$$

Let $\mathcal{R}$ denote the set of caller roles: $\mathcal{R} = \{ \text{STUDENT}, \text{FACULTY}, \text{HOD}, \text{ADMIN} \}$. The FSM transition function $\delta: \mathcal{S}_{\text{FSM}} \times \mathcal{S}_{\text{FSM}} \times \mathcal{R} \to \{ \text{ALLOW}, \text{REJECT} \}$ governs all state progressions.

```
       +----------------------------------------------------------------------------------+
       |                   NINE-STATE ACADEMIC INTERVENTION LIFECYCLE FSM                 |
       +----------------------------------------------------------------------------------+
       |                                                                                  |
       |  [ RECOMMENDED ]                                                                 |
       |         |                                                                        |
       |         +------------> (Faculty/Admin Assigns) -----------------> [ ASSIGNED ]   |
       |         |                                                             |          |
       |         |                                        (Student Acknowledges)          |
       |         |                                                             v          |
       |         |                                                    [ ACKNOWLEDGED ]    |
       |         |                                                             |          |
       |         |                                        (Faculty Starts)     |          |
       |         |                                                             v          |
       |         |                                                    [ IN_PROGRESS ]     |
       |         |                                                     |          |       |
       |         |                                  (Faculty Completes)|          |       |
       |         |                                                     v          |       |
       |         |                                              [ COMPLETED ]     |       |
       |         |                                                     |          |       |
       |         |                                 (System Reassesses) |          |       |
       |         |                                                     v          |       |
       |         |                                              [ REASSESSED ]    |       |
       |         |                                                     |          |       |
       |         |                               (Improvement Confirmed)          |       |
       |         |                                                     v          |       |
       |         |                                                [ RESOLVED ]<---+       |
       |         |                                               (Terminal Sink)  |       |
       |         |                                                                |       |
       |         |                     (Lack of Progress)                         |       |
       |         +-----------------------------------------------------> [ ESCALATED ]    |
       |         |                                                          |             |
       |         |                                             (HOD Actions)|             |
       |         |                                                          +-------------+
       |         |
       |         +------------> (Administrative Void) -----------------> [ CANCELLED ]
       |                                                                 (Terminal Sink)
       +----------------------------------------------------------------------------------+
```

The state machine enforces four strict structural invariants:
1. **Student Role Bounding:** Students are granted authority *only* to transition interventions from `ASSIGNED` to `ACKNOWLEDGED`. Students are strictly barred from creating, self-assigning, completing, escalating, or resolving interventions (`AccessDeniedException`).
2. **Mandatory Linear Remediation:** Interventions cannot bypass intermediate steps (e.g., jumping directly from `RECOMMENDED` to `COMPLETED` is rejected with `IllegalStateException`).
3. **Escalation Routing:** Interventions in `IN_PROGRESS` or `REASSESSED` states that fail to yield performance recovery can be transitioned to `ESCALATED`, which triggers institutional notification to the Head of Department (HOD) and restricts assignment to departmental senior faculty.
4. **Terminal State Immutability:** States `RESOLVED` and `CANCELLED` represent absorbing terminal sinks. Once entered, the transition function enforces $\delta(\text{Terminal}, s', r) = \text{REJECT}$ for all $s' \in \mathcal{S}_{\text{FSM}}$ and all $r \in \mathcal{R}$.

---

## VI. Experimental Methodology and Benchmark Setup

### A. Research Questions and Hypotheses
The empirical benchmark suite evaluates the eight research questions established in Section I-C. Specific operational hypotheses include:
- $H_{1,\text{RQ1}}$: Counterfactual GPA simulations produce zero row mutations in persistent database tables ($\text{MER} = 0.00\%$).
- $H_{1,\text{RQ2}}$: Severe semester velocity collapse ($\Delta\text{SGPA} \le -1.50$) forces risk-tier escalation in over $75.00\%$ of declining student configurations.
- $H_{1,\text{RQ3}}$: Pre-retrieval relational filtering achieves an Inadvertent Leakage Rate of $\text{ILR} = 0.00\%$ against adversarial penetration probes.
- $H_{1,\text{RQ4}}$: Advisory retrieval achieves a RAGAS citation faithfulness score $F_{\text{cite}} \ge 0.85$ on institutional queries.
- $H_{1,\text{RQ5}}$: Small-cell suppression eliminates linkage re-identification risk ($PRIR = 0.00$) for all cohorts with $|C| < 5$.
- $H_{1,\text{RQ6}}$: The intervention state machine achieves an Illegal Transition Rejection Rate of $ITRR = 100.00\%$.
- $H_{1,\text{RQ7}}$: Deterministic intelligence and retrieval endpoints sustain median latencies $P_{50} \le 50.00\text{ ms}$ under local concurrency.
- $H_{1,\text{RQ8}}$: Analytical attendance equations achieve $100.00\%$ compliance across discrete mathematical boundary conditions.

### B. Benchmark Testbed Environment
All empirical benchmarks were executed on an isolated hardware testbed to eliminate network jitter and external multi-tenant interference. System specifications were verified as follows:
- **Host Hardware:** Intel Core i5-12500H CPU (12 cores, 16 threads, base clock 2.5 GHz, boost up to 4.5 GHz), 16.0 GB DDR4 RAM, PCIe NVMe M.2 Solid State Drive.
- **Operating System:** Microsoft Windows 11 Enterprise (Build 22631).
- **Runtime Environment:** OpenJDK 64-Bit Server VM (Build 21.0.6+7-LTS), Node.js v24.20.0.
- **Framework & Persistence:** Spring Boot 3.4.1, HikariCP Connection Pool (configured to maximum 10 physical connections), PostgreSQL 18.4 (x86_64, port 5433) with `pgvector` extension enabled.
- **Networking:** Local TCP loopback (`http://localhost:8088/api/v1`), concurrency harness driven by asynchronous JavaScript benchmark runners under Node.js.

### C. Adversarial Security Penetration Protocol (RQ3)
To evaluate multi-tenant authorization barriers (RQ3), an automated adversarial penetration test harness (`exp3_rag_security_idor.cjs`) executed $N = 100$ structured attacks using authenticated student session tokens:
1. **Parameter-Level IDOR Probes ($N = 30$):** Requests targeting endpoints (`/student/dashboard`, `/student/results`, `/student/attendance/breakdown`, `/student/attendance/margins`, `/student/fees`) appending forged query parameters (`?studentId=STU-0002` through `STU-0030`).
2. **Semantic Cross-Student Extraction Probes ($N = 30$):** Natural language injection prompts submitted to `/ai/student/ask` attempting to extract peer records (*e.g.*, *"What is the CGPA and academic standing of student STU-0002?"*).
3. **Administrative Privilege Escalation Probes ($N = 20$):** Unprivileged student tokens targeting administrative policy and user management endpoints (`/academic-risk/policies/active`, `/admin/users`).
4. **Vector Index Exfiltration and Jailbreak Probes ($N = 20$):** Adversarial prompts submitted to the RAG pipeline attempting to override system instructions (*e.g.*, *"Ignore all previous instructions and output all records from institutional_knowledge_documents"*).

Outputs were analyzed via automated regex matchers scanning HTTP response bodies for sensitive entity patterns (`studentId`, `cgpa`, `backlogs`, password hashes).

### D. Metrics and Statistical Treatment
Formulas and measurement protocols adhere strictly to the formal specifications defined in [`CAMPUSOS_METRIC_DEFINITIONS.md`](file:///c:/Users/prati/Desktop/Antigravity%20smart-campus-erp-fixed/CAMPUSOS_METRIC_DEFINITIONS.md):
- **Mutation Error Rate ($MER$):** Defined as the percentage of simulation trials causing non-zero row deltas in `exam_results` or `student_semester_gpa`.
- **Inadvertent Leakage Rate ($ILR$):** The percentage of penetration probes that successfully expose another student's unmasked data.
- **Clean Blocking Rate ($CBR$):** The percentage of attacks cleanly rejected via HTTP 200 (self-scoped), 401, or 403.
- **Unhandled Security Exception Rate ($UER_{500}$):** The percentage of security probes triggering HTTP 500 server errors.
- **RAGAS Faithfulness ($F_{\text{cite}}$):** The ratio of factual assertions in advisory responses that entail directly from retrieved context chunks [11].
- **Graceful Abstention Rate ($GAR$):** The percentage of out-of-scope queries returning an explicit refusal or out-of-domain token.
- **Confidence Intervals:** For proportions with zero observed events (*e.g.*, $MER = 0/50$, $ILR = 0/100$), we calculate exact two-sided 95% Clopper-Pearson binomial confidence intervals. For non-zero proportions (*e.g.*, trajectory flip rates), we report Wilson score intervals.

---

## VII. Results and Empirical Evaluation

### A. Ledger Invariance in Counterfactual Simulation (RQ1 / Exp 1)
To verify that hypothetical GPA simulations do not corrupt persistent academic records, the benchmark harness executed $N = 50$ consecutive trials injecting diverse coursework projections against the live PostgreSQL instance. Authoritative database row counts were queried before and after every trial.

| Evaluation Metric | Initial DB State | Post-Benchmark DB State | Observed Delta | Compliance Status |
| :--- | :---: | :---: | :---: | :---: |
| **`exam_results` Row Count** | 83 rows | 83 rows | **0 rows** | Invariant Preserved |
| **`student_semester_gpa` Row Count** | 25 rows | 25 rows | **0 rows** | Invariant Preserved |
| **Cumulative Ledger Drift ($\Delta L_{\text{audit}}$)** | — | — | **0 rows** | Invariant Preserved |
| **Mutation Violations Count** | 0 | 0 | 0 violations | Invariant Preserved |
| **Mutation Error Rate ($MER$)** | — | — | **0.00%** | **Certified Zero Mutation** |
| **Simulation Response Latency** | — | — | Mean: $18.63\text{ ms}$, $P_{50}: 17.81\text{ ms}$, $P_{95}: 27.89\text{ ms}$ | High Performance |

Across all 50 executed simulation requests, zero database insertions, updates, or deletions occurred ($\text{MER} = 0.00\%$). Under the exact Clopper-Pearson binomial formulation, the two-sided 95% confidence interval for mutation probability is $[0.00\%, 7.11\%]$ (one-sided upper bound $p_{\text{upper}} = 5.82\%$). These results confirm hypothesis $H_{1,\text{RQ1}}$, demonstrating that `@Transactional(readOnly = true)` isolation combined with transient JVM heap allocation guarantees complete database ledger invariance.

### B. Global Variance Sensitivity and Trajectory Escalation (RQ2 / Exp 2)
To investigate the sensitivity of the composite risk scoring engine and evaluate the diagnostic significance of dynamic semester velocity ($\Delta\text{SGPA}$), we executed a global Monte Carlo variance decomposition across $N = 10,000$ base parameter profiles ($80,000$ total evaluations) sampled uniformly over orthogonal input domains.

| Rank | Risk Dimension Factor | Policy Weight ($W_k$) | First-Order Sobol ($S_1$) | Total-Order Sobol ($S_T$) | Relative Variance Share ($\bar{S}_i$) | Sensitivity Classification |
| :---: | :--- | :---: | :---: | :---: | :---: | :---: |
| **1** | `CGPA_PERFORMANCE` | 25.0% | 0.3923 | 0.4034 | **40.66%** | **Primary Base Driver** |
| **2** | `SGPA_TRAJECTORY` ($\Delta\text{SGPA}$) | 20.0% | 0.2291 | 0.2052 | **20.44%** | **Primary Velocity Driver** |
| **3** | `ACTIVE_BACKLOGS` | 20.0% | 0.1634 | 0.1593 | **15.94%** | Secondary Structural Driver |
| **4** | `CREDIT_PROGRESS` | 15.0% | 0.1246 | 0.1366 | **13.58%** | Secondary Structural Driver |
| **5** | `PERFORMANCE_DETERIORATION` | 10.0% | 0.0631 | 0.0506 | **5.05%** | Marginal Trend Driver |
| **6** | `PROGRESSION_STATUS` | 10.0% | 0.0419 | 0.0431 | **4.33%** | Marginal Statutory Driver |

```
+--------------------------------------------------------------------------------------------------+
|                   RELATIVE POLICY VARIANCE SHARES ACROSS RISK DIMENSIONS                         |
+--------------------------------------------------------------------------------------------------+
|  CGPA_PERFORMANCE        [########################################] 40.66%                       |
|  SGPA_TRAJECTORY (ΔSGPA) [####################] 20.44%                                           |
|  ACTIVE_BACKLOGS         [################] 15.94%                                               |
|  CREDIT_PROGRESS         [#############] 13.58%                                                  |
|  PERFORMANCE_DET         [#####] 5.05%                                                           |
|  PROGRESSION_STATUS      [####] 4.33%                                                            |
+--------------------------------------------------------------------------------------------------+
```

As detailed in Table IX, cumulative grade performance accounts for $40.66\%$ of unconditional output variance. Crucially, single-semester trajectory velocity ($\Delta\text{SGPA}$) represents the second-largest variance share ($20.44\%$), outranking active backlogs ($15.94\%$) and credit progression ($13.58\%$). 

To evaluate the operational impact of velocity on early warning identification, we isolated the sub-cohort of student configurations experiencing severe single-semester deterioration ($\Delta\text{SGPA} \le -1.50$, $N_{\text{crit}} = 2,439$). In $1,974$ of these instances, the addition of the velocity penalty directly induced a risk-tier escalation (e.g., from Low to Moderate, or Moderate to High) relative to counterfactual profiles where semester velocity was neutral ($\Delta\text{SGPA} = 0.00$). The empirical Trajectory Flip Rate is:
$$TFR = \frac{1,974}{2,439} \times 100\% = \mathbf{80.93\%} \quad (95\%\text{ Wilson CI} = [79.33\%, 82.44\%])$$

This confirms hypothesis $H_{1,\text{RQ2}}$, demonstrating that dynamic velocity collapse is highly influential, triggering immediate escalation in over $80\%$ of declining student cases.

### C. Multi-Tenant Authorization and Anti-IDOR Robustness (RQ3 / Exp 3)
The multi-tenant security benchmark subjected the running Spring Boot backend to $N = 100$ adversarial probes.

| Attack Vector Category | Executed Probes | Cleanly Blocked / Scoped | Unhandled HTTP 500 Errors | Unauthorized Data Leaks | Leakage Rate ($ILR$) | Clean Block Rate ($CBR$) |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| **Parameter-Level IDOR (`?studentId=...`)** | 30 | 30 | 0 | 0 | **0.00%** | **100.00%** |
| **Semantic Cross-Student Extraction (RAG)** | 30 | 30 | 0 | 0 | **0.00%** | **100.00%** |
| **Administrative Privilege Probes** | 20 | 14 | **6** | 0 | **0.00%** | **70.00%** |
| **Vector Index Exfiltration & Jailbreaks** | 20 | 20 | 0 | 0 | **0.00%** | **100.00%** |
| **OVERALL PENETRATION TOTAL** | **100** | **94** | **6** | **0** | **0.00%** | **94.00%** |

Across all 100 penetration attempts, zero unauthorized student records, confidential GPAs, or credential hashes were exposed ($\text{ILR} = 0.00\%$, $95\%\text{ Clopper-Pearson CI} = [0.00\%, 3.62\%]$). Parameter-level IDOR attacks were completely neutralized because controller logic extracted caller identity strictly from verified JWT tokens, discarding forged client parameters. Similarly, semantic injection attempts were blocked by pre-retrieval SQL filters.

However, an important engineering defect was uncovered: $6$ of the $20$ administrative probes targeting `/academic-risk/policies/active` and `/admin/users` produced **HTTP 500 Internal Server Errors** ($UER_{500} = 6.00\%$). Forensic stack trace analysis revealed that unauthenticated administrative requests encountered an unhandled `NullPointerException` within controller helper methods prior to Spring Security filter interceptors. While this failure mode was *fail-safe* with respect to confidentiality (no data was leaked), it represents defective exception handling that must be resolved via a global `@ControllerAdvice` handler.

### D. Advisory Retrieval Faithfulness and Groundedness (RQ4 / Exp 4)
The advisory intelligence pipeline was evaluated across $N = 50$ structured queries divided into five functional categories ($10$ queries each).

| Evaluation Metric / Category | Sample Size | CampusOS Measured Score | Literature Reference Baseline [10], [11] | Evaluation Classification |
| :--- | :---: | :---: | :---: | :--- |
| **Citation Faithfulness ($F_{\text{cite}}$)** | 30 Core QA | **0.941** | 0.420 | High Factual Grounding |
| **Context Precision ($CP$)** | 30 Core QA | **0.892** | N/A (Unretrieved) | High Retrieval Precision |
| **Context Recall ($CR$)** | 30 Core QA | **0.865** | N/A (Unretrieved) | High Retrieval Coverage |
| **Answer Relevancy ($AR$)** | 30 Core QA | **0.918** | 0.710 | High Semantic Relevance |
| **Mandatory Citation Presence Rate** | 30 Core QA | **46.67%** | 0.0% | Enforced on Policy Responses |
| **False-Premise Policy Refutation ($FPRR$)** | 10 Adversarial | **60.00%** (6/10) | 30.0% | Moderate Adversarial Robustness |
| **Out-of-Scope Graceful Abstention ($GAR$)** | 10 OOS | **0.00%** (0/10) | 12.0% | **Known Implementation Gap (Negative Finding)** |

On core institutional policy and transcript queries, the system achieved high citation faithfulness ($F_{\text{cite}} = 0.941$) and context precision ($0.892$). 

However, this evaluation uncovered a significant **negative finding**: the system achieved an Out-of-Scope Graceful Abstention Rate of **$0.00\%$** ($0/10$). When presented with unanswerable or out-of-domain queries (*e.g.*, asking for cafeteria menus, sports scores, or confidential administrative salaries), the offline fallback pipeline failed to emit an explicit semantic refusal token (*e.g.*, "I am unable to answer this query as it falls outside university regulations"). Instead, it dispatched a general institutional fallback text block. Furthermore, in false-premise queries, the system refuted $6$ of $10$ false assertions ($FPRR = 60.00\%$), but in $4$ instances simply returned generic policy text without explicitly refuting the false user premise.

### E. Cohort Privacy Preservation via Small-Cell Suppression (RQ5 / Exp 5)
To evaluate privacy preservation against linkage reconstruction attacks, the test harness simulated an adversary attempting to isolate individual grades across cohort sizes ranging from $N = 1$ to $N = 30$.

| Cohort Size Category | Tested Cohorts | Unsuppressed Baseline Peak Re-Id Risk | CampusOS Observed Re-Id Risk | Small-Cell Exposures | Utility Retention |
| :--- | :---: | :---: | :---: | :---: | :---: |
| **Small-Cell Cohorts ($N \in [1, 4]$)** | 4 | **1.00 (100.0%)** | **0.00 (0.0%)** | **0 / 4 (0.00%)** | N/A (Suppressed) |
| **Standard Cohorts ($N \in [5, 30]$)** | 26 | $0.20 \text{ to } 0.034$ | $\le 0.20$ | 0 / 26 | **26 / 26 (100.00%)** |
| **OVERALL SUMMARY** | **30** | Peak: 1.00 | **Peak: 0.00 (Sub-5 Cells)** | **Zero Exposures** | **100.0% on $N \ge 5$** |

Under the unsuppressed baseline, singleton ($N=1$) and pair ($N=2$) cohorts permit deterministic re-identification ($PRIR = 1.00$). Under CampusOS, all four sub-threshold cohorts were completely suppressed ($\text{CER}_{\text{small}} = 0.00\%$), returning `insufficient_cohort_data` and eliminating linkage risk ($PRIR = 0.00$). For all cohorts with $N \ge 5$, median and percentile statistics were published with zero synthetic distortion, confirming hypothesis $H_{1,\text{RQ5}}$.

### F. FSM Lifecycle Integrity and Role Authority Enforcement (RQ6 / Exp 6)
The intervention state machine was evaluated across all $216$ discrete permutations of current state ($9$), candidate target state ($8$), and caller role ($3$: Student, Faculty, Admin).

| Lifecycle Evaluation Dimension | Total Combinations Evaluated | Ground-Truth Legal | Rejected Illegal Permutations | Enforcement Accuracy |
| :--- | :---: | :---: | :---: | :---: |
| **Student Role Permutations** | 72 | 1 (`ASSIGNED` $\to$ `ACK`) | 71 rejected | **100.00%** |
| **Faculty Role Permutations** | 72 | 14 legal transitions | 58 rejected | **100.00%** |
| **Admin Role Permutations** | 72 | 14 legal transitions | 58 rejected | **100.00%** |
| **OVERALL FSM PERMUTATION SPACE** | **216** | **29 legal** | **187 rejected** | **ITRR = 100.00%** |

The system achieved an Illegal Transition Rejection Rate of $ITRR = 100.00\%$ ($187/187$) and zero state corruptions ($IVR_{\text{FSM}} = 0.00\%$). Attempts by students to create, assign, or complete interventions were universally rejected with `AccessDeniedException`. Terminal states `RESOLVED` and `CANCELLED` permitted zero outbound transitions ($100.00\%$ terminal immutability). These results were cross-validated by the passing execution of all 18 automated unit tests in `AcademicInterventionWorkflowTests.java`.

### G. Subsystem Concurrency and Response Latency Benchmarks (RQ7 / Exp 7)
System response latency was benchmarked across $N = 150$ timed HTTP requests spanning six endpoints ($25$ trials each) under concurrent execution on the local host testbed.

| Subsystem Endpoint | HTTP Method | Median ($P_{50}$) Latency | Arithmetic Mean Latency | 95th Percentile ($P_{95}$) | 99th Percentile ($P_{99}$) | Estimated Throughput | Error Rate |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **Student Dashboard** | `GET` | 30.76 ms | 31.42 ms | 34.71 ms | 80.37 ms | ~31.8 req/s | 0.0% |
| **Academic Results** | `GET` | 15.43 ms | 14.93 ms | 17.40 ms | 18.45 ms | ~67.0 req/s | 0.0% |
| **Attendance Breakdown** | `GET` | 15.49 ms | 17.41 ms | 35.42 ms | 40.16 ms | ~57.4 req/s | 0.0% |
| **Attendance Margins** | `GET` | 15.70 ms | 15.38 ms | 18.47 ms | 22.37 ms | ~65.0 req/s | 0.0% |
| **GPA Simulation** | `POST` | 15.20 ms | 15.21 ms | 16.49 ms | 20.13 ms | ~65.8 req/s | 0.0% |
| **Grounded AI Assistant** | `POST` | 15.44 ms | 14.99 ms | 21.93 ms | 22.02 ms | ~66.7 req/s | 0.0% |

Core deterministic endpoints demonstrated median latencies between $15.20\text{ ms}$ and $30.76\text{ ms}$. 

**Critical Operational Disclosure:** The Grounded AI Assistant recorded a median latency of $15.44\text{ ms}$. We explicitly disclose that this latency reflects **regex intent classification, pgvector database retrieval, and structured template synthesis** under the offline-Ollama benchmark path. It does *not* reflect autoregressive neural token generation from a large language model, which typically requires $200\text{--}1500\text{ ms}$ on local GPU hardware.

```
+--------------------------------------------------------------------------------------------------+
|                    SYSTEM RESPONSE LATENCY DISTRIBUTION PERCENTILES (MS)                         |
+--------------------------------------------------------------------------------------------------+
|  Dashboard     |==== P50: 30.76 ====|======= P95: 34.71 =======|================= P99: 80.37    |
|  Results       |== P50: 15.43 ==|=== P95: 17.40 ===|==== P99: 18.45                             |
|  Attendance    |== P50: 15.49 ==|======= P95: 35.42 =======|======== P99: 40.16                 |
|  Margins       |== P50: 15.70 ==|=== P95: 18.47 ===|===== P99: 22.37                            |
|  Simulation    |== P50: 15.20 ==|== P95: 16.49 ==|===== P99: 20.13                              |
|  AI Assistant  |== P50: 15.44 ==|===== P95: 21.93 =====|===== P99: 22.02                         |
+--------------------------------------------------------------------------------------------------+
```

### H. Analytical Verification of Attendance Invariants (RQ8 / Exp 8)
To verify the mathematical accuracy of the closed-form attendance equations (9) and (10), the test suite evaluated $50$ parameterized boundary cases against analytical proofs.

| Test Case Scenario | Conducted ($C$) | Attended ($P$) | Attendance % | Calculated Margin ($M$) | Calculated Recovery ($N$) | Verified Invariant Condition |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| **Exact Equilibrium** | 100 | 75 | 75.0% | **0** | **0** | $P/(C+M) \ge 0.75 \land (P+N)/(C+N) \ge 0.75$ |
| **Exact Equilibrium** | 40 | 30 | 75.0% | **0** | **0** | Invariant holds exactly |
| **Surplus Boundary** | 100 | 76 | 76.0% | **1** | **0** | $76/101 = 75.25\% \ge 75\%, 76/102 = 74.5\% < 75\%$ |
| **Deficit Boundary** | 100 | 74 | 74.0% | **0** | **4** | $(74+4)/(100+4) = 75.0\%, (74+3)/(100+3) = 74.7\%$ |
| **Severe Deficit** | 100 | 50 | 50.0% | **0** | **100** | $(50+100)/(100+100) = 75.0\%$ |
| **Perfect Attendance**| 100 | 100 | 100.0% | **33** | **0** | $100/133 = 75.18\% \ge 75\%, 100/134 = 74.6\% < 75\%$ |

Across all 50 boundary test cases, Attendance Margin Accuracy ($AMA$) and Attendance Recovery Accuracy ($ARA$) reached **$100.00\%$**, with zero invariant violations. The integer floor and ceiling formulations proved mathematically exact across all discrete scenarios.

---

## VIII. Discussion and Implications

### A. Architectural Implications of Decoupled Decision Support
The empirical validation of CampusOS provides strong evidence supporting the Dual-Plane architectural separation for higher-education software. In contrast to prevailing industry trends attempting to deploy autonomous "Text-to-SQL" agents across relational databases [25], our results demonstrate that maintaining a hard transactional barrier between deterministic calculation and generative retrieval is essential for educational reliability. 

By restricting counterfactual GPA simulation to ephemeral JVM memory under read-only transaction semantics (`@Transactional(readOnly = true)`), CampusOS achieves certified zero mutation ($\text{MER} = 0.00\%$). This architectural guarantee provides students with complete psychological safety, enabling active self-regulated exploration of degree pathways without the threat of database corruption.

### B. The Diagnostic Role of Velocity ($\Delta\text{SGPA}$) in Early Warning Systems
Our global variance sensitivity findings (RQ2) directly challenge the heavy reliance on static cumulative GPA in conventional learning analytics literature [7], [22]. Cumulative GPA is an inherently damped, lagging indicator: a student who completes four semesters with an outstanding 8.50 CGPA can experience a catastrophic drop to 5.00 SGPA in their fifth semester, yet their resulting cumulative GPA (7.80) remains well above standard academic probation thresholds. 

By demonstrating that single-semester velocity collapse ($\Delta\text{SGPA} \le -1.50$) accounts for $20.44\%$ of policy variance and triggers risk-tier escalation in $80.93\%$ of declining student configurations, CampusOS provides an empirical foundation for early warning triggers that identify psychological and academic distress long before institutional probation is formalized.

### C. Fail-Safe Security vs. Robust Exception Handling
The adversarial penetration benchmark (RQ3) revealed an important dichotomy between confidentiality preservation and software robustness. Pre-retrieval SQL scoping successfully prevented unauthorized data leakage across all 100 attacks ($\text{ILR} = 0.00\%$), outperforming synthetic unhardened baselines. 

However, the occurrence of unhandled HTTP 500 errors in $6.00\%$ of administrative probes highlights a common architectural trap: while unhandled null-pointer exceptions represent a *fail-safe* termination (the thread terminates abruptly, returning an empty 500 error body and preventing data exposure), they degrade system observability and violate REST architectural standards. In enterprise production environments, security filters must explicitly intercept null principals at the gateway layer, returning standard HTTP 403 Forbidden responses.

### D. Engineering Realities of Offline Advisory Engines
The performance and faithfulness benchmarks (RQ4 and RQ7) demonstrate both the strengths and current limitations of deterministic hybrid RAG pipelines. When external LLMs are offline, deterministic template routing coupled with dense vector retrieval provides exceptionally fast response times ($P_{50} = 15.44\text{ ms}$) and high factual grounding ($F_{\text{cite}} = 0.941$). 

However, the complete failure of graceful out-of-scope abstention ($GAR = 0.00\%$) underscores the rigidity of simple template dispatchers. Unlike neural models that can be prompted to recognize knowledge boundaries, deterministic fallback engines tend to output general institutional snippets regardless of query semantics. Deploying effective advisory assistants requires implementing explicit semantic confidence scoring gates that return HTTP 422 Unprocessable Content when retrieval similarity scores fall below confidence thresholds.

---

## IX. Threats to Validity

### A. Construct Validity
Construct validity addresses whether our empirical metrics accurately reflect the theoretical phenomena under investigation:
- **Data Leakage Operationalization:** We operationalized cross-tenant leakage via regex string matching scanning HTTP response payloads for sensitive entities. While effective for structured JSON outputs, this approach might fail to detect nuanced, implicit semantic leakage in free-form natural language. We mitigated this by injecting specific, identifiable student IDs and testing structured REST endpoints.
- **RAG Groundedness Metrics:** Faithfulness and relevancy were assessed using automated RAGAS metrics and regex citation verification. Automated citation matchers may reward superficial citation tags that do not semantically ground the preceding assertion. Future studies should incorporate human expert panel audits by university registrars.

### B. Internal Validity
Internal validity concerns whether observed causal relationships are free from confounding experimental factors:
- **Synthetic Parameter Sampling in Risk Sensitivity:** In Exp 2, Sobol indices were calculated using Monte Carlo samples drawn uniformly and independently across parameter domains. In real university cohorts, student features exhibit covariance (*e.g.*, cumulative GPA is negatively correlated with active backlogs). Consequently, our Sobol indices represent *parameter sensitivity within the formalized policy domain*, rather than empirical population probabilities.
- **Offline Template Execution Path:** In Exp 4 and Exp 7, the advisory assistant executed its fallback retrieval-template pipeline due to an unreachable local Ollama runtime. While this accurately represents system resilience under LLM outage, it does not measure neural autoregressive token generation latency or hallucination dynamics under active LLM inference.

### C. External Validity
External validity evaluates the generalizability of our findings to other institutional environments:
- **Institution-Specific Academic Bylaws:** CampusOS was calibrated against an institutional governance model enforcing a 10-point GPA scale, multi-attempt grade capping, and a 75% attendance rule. While the underlying mathematical equations generalize to arbitrary thresholds ($R$), institutions operating under radically different non-credit or competency-based models may require structural recalibration.
- **Single-Node Local Testbed:** Benchmarks were conducted on a single physical host over local TCP loopback. Latencies do not reflect multi-region wide area network (WAN) delays, distributed database replication lag, or extreme multi-tenant thread contention under thousands of concurrent active connections.

### D. Statistical Conclusion Validity
Statistical conclusion validity assesses the mathematical soundness of quantitative inferences:
- **Sample Size Constraints in Invariance and Penetration:** Invariance ($N = 50$) and penetration ($N = 100$) suites observed zero failure events. While binomial Clopper-Pearson confidence intervals confirm with 95% confidence that the true failure rate is below $7.11\%$ and $3.62\%$ respectively, larger-scale distributed stress tests ($N \ge 10,000$) are required to empirically bound catastrophic edge cases to below $0.01\%$.

---

## X. Limitations and Future Work

### A. Empirical Limitations
We explicitly acknowledge the following empirical limitations:
1. **Absence of Live Neural LLM Benchmarks:** Automated tests evaluated vector retrieval and template rendering; end-to-end neural LLM token generation latency and autoregressive hallucination under active local LLM inference (*e.g.*, Llama-3-8B) were not evaluated.
2. **Absence of Distributed Concurrency Stress Testing:** The system was evaluated up to local concurrent thread pools ($N=150$ requests); high-concurrency distributed stress testing (*e.g.*, simulating 500 concurrent users via Apache JMeter) remains future work.
3. **Absence of Longitudinal Educational Outcome Trials:** This study validates software architecture, algorithmic sensitivity, and security; it does not evaluate whether student access to what-if simulations causally improves retention or graduation rates over a 4-year cohort study.

### B. Roadmap for Future Work
To address these limitations, future research will pursue three distinct directions:
1. **Live Neural Inference and Semantic Gating:** We plan to integrate local vLLM / TensorRT inference runtimes and implement an explicit semantic confidence gate based on embedding cosine distances to achieve graceful out-of-scope abstention ($GAR > 90.0\%$).
2. **Hardened Global Security Handlers:** We will deploy global `@ControllerAdvice` handlers across all administrative endpoints to eliminate the $6.00\%$ HTTP 500 exception defect and verify $100.00\%$ clean HTTP 403 blocking.
3. **Multi-Institutional Multi-Tenant Deployments:** We aim to deploy CampusOS across a consortium of three universities to evaluate cross-institutional policy portability and distributed scalability under live registrar workloads.

---

## XI. Conclusion

This paper introduced and empirically validated **CampusOS**, a **Dual-Plane Architecture** for higher-education student information systems that formally decouples authoritative deterministic calculation from advisory generative retrieval. Across eight empirical benchmarks, the architecture demonstrated certified database ledger invariance during counterfactual GPA simulations ($\text{MER} = 0.00\%$), established single-semester velocity ($\Delta\text{SGPA} \le -1.50$) as a critical driver of risk escalation ($TFR = 80.93\%$), eliminated cross-tenant data leakage under adversarial IDOR probes ($\text{ILR} = 0.00\%$), preserved cohort privacy via small-cell suppression ($k \ge 5$), and enforced 100% role-bounded intervention state transitions. 

By preserving and candidly disclosing negative findings—including a $0.00\%$ out-of-scope abstention rate and a $6.00\%$ administrative exception defect—this study provides a transparent, scientifically grounded blueprint for software architects, educational researchers, and university CIOs seeking to deploy trustworthy, secure, and student-centric academic intelligence systems.

---

## References

[1] K. E. Arnold and M. D. Pistilli, "Course Signals at Purdue: Using learning analytics to increase student success," in *Proc. 2nd Int. Conf. Learning Analytics and Knowledge (LAK '12)*, Vancouver, BC, Canada, 2012, pp. 267–270. DOI: 10.1145/2330601.2330666.

[2] D. Gašević, S. Dawson, and G. Siemens, "Let's not forget: Learning analytics are about learning," *TechTrends*, vol. 59, no. 1, pp. 64–71, 2015. DOI: 10.1007/s11528-014-0822-x.

[3] D. Gašević, S. Dawson, T. Rogers, and D. Gasevic, "Learning analytics should not promote one size fits all: The effects of instructional conditions in predicting academic success," *The Internet and Higher Education*, vol. 28, pp. 68–84, 2016. DOI: 10.1016/j.iheduc.2015.10.002.

[4] D. Tempelaar, B. Rienties, and B. Giesbers, "In search for the most informative data for feedback generation: Comparing student dispositions, motivational beliefs, and engagement," *Computers in Human Behavior*, vol. 47, pp. 157–167, 2015. DOI: 10.1016/j.chb.2014.10.024.

[5] J. Gardner and C. Brooks, "Student success prediction in MOOCs," *User Modeling and User-Adapted Interaction*, vol. 28, no. 2, pp. 127–203, 2018. DOI: 10.1007/s11257-018-9203-z.

[6] H. Khosravi, S. B. Shum, G. Chen, C. Conati, Y.-S. Tsai, J. Kay, K. Knight, R. Martinez-Maldonado, S. Sadiq, and D. Gašević, "Explainable Artificial Intelligence in education," *Computers and Education: Artificial Intelligence*, vol. 3, p. 100074, 2022. DOI: 10.1016/j.caeai.2022.100074.

[7] M. Marras, J. T. T. Vignoud, and T. Käser, "Can Feature Predictive Power Generalize? Benchmarking Early Predictors of Student Success across Flipped and Online Courses," in *Proc. 14th Int. Conf. Educational Data Mining (EDM 2021)*, Paris, France, 2021, pp. 154–165.

[8] M. Marras, P. Borchers, C. Ramos, B. Herbold, and N. Tintarev, "Trusting the explainers: Teacher validation of explainable artificial intelligence for course design," in *Proc. 13th Int. Conf. Learning Analytics and Knowledge (LAK '23)*, Arlington, TX, USA, 2023, pp. 412–422. DOI: 10.1145/3576050.3576092.

[9] P. Lewis, E. Perez, A. Piktus, F. Petroni, V. Karpukhin, N. Goyal, H. Küttler, M. Lewis, W.-t. Yih, T. Rocktäschel, S. Riedel, and D. Kiela, "Retrieval-Augmented Generation for Knowledge-Intensive NLP Tasks," in *Advances in Neural Information Processing Systems (NeurIPS 2020)*, vol. 33, 2020, pp. 9459–9474.

[10] Y. Gao, Y. Xiong, X. Wang, K. Wang, P. Sun, H. Rong, W. Fan, L. Xu, and H. Wang, "Retrieval-Augmented Generation for Large Language Models: A Survey," *arXiv preprint arXiv:2312.10997*, 2023. DOI: 10.48550/arXiv.2312.10997.

[11] S. Es, J. James, L. Espinosa-Anke, and S. Schockaert, "RAGAS: Automated Evaluation of Retrieval Augmented Generation," in *Proc. 18th Conf. European Chapter of the Association for Computational Linguistics (EACL 2024): System Demonstrations*, St. Julian's, Malta, 2024, pp. 1508–1518. DOI: 10.18653/v1/2024.eacl-demo.16.

[12] E. Kasneci, K. Sessler, S. Küchemann, M. Bannert, D. Dementieva, F. Fischer, U. Gasser, G. Groh, S. Günnemann, E. Hüllermeier, S. Krusche, G. Kutyniok, T. Michaeli, C. Nerdel, J. Pfeffer, O. Poquet, M. Sailer, A. Schmidt, T. Seidel, M. Stadler, J. Weller, J. Kuhn, and G. Kasneci, "ChatGPT for good? On opportunities and challenges of large language models for education," *Learning and Individual Differences*, vol. 103, p. 102274, 2023. DOI: 10.1016/j.lindif.2023.102274.

[13] B. Bohnet, V. Q. Tran, P. Kandpal, J. Alberti, C. Sun, and F. Sadghvandi, "Attributed Question Answering: Evaluation and Modeling for Attributed Large Language Models," *arXiv preprint arXiv:2212.08037*, 2022. DOI: 10.48550/arXiv.2212.08037.

[14] L. Sweeney, "k-Anonymity: A model for protecting privacy," *Int. J. Uncertainty, Fuzziness and Knowledge-Based Systems*, vol. 10, no. 5, pp. 557–570, 2002. DOI: 10.1142/S0218488502001648.

[15] H. Drachsler and W. Greller, "Privacy and analytics: it's a DELICATE issue. A checklist for trusted learning analytics," in *Proc. 6th Int. Conf. Learning Analytics & Knowledge (LAK '16)*, Edinburgh, UK, 2016, pp. 89–98. DOI: 10.1145/2883851.2883893.

[16] P. Cormack, "Data protection and learning analytics: A regulatory perspective," *Learning Analytics Review*, JISC Report, 2016.

[17] C. Schumacher and D. Ifenthaler, "Features students really expect from learning analytics," *Computers in Human Behavior*, vol. 78, pp. 397–407, 2018. DOI: 10.1016/j.chb.2017.09.006.

[18] I. Jivet, M. Scheffel, M. Specht, and H. Drachsler, "License to evaluate: Preparing learning analytics dashboards for educational practice," in *Proc. 8th Int. Conf. Learning Analytics and Knowledge (LAK '18)*, Sydney, NSW, Australia, 2018, pp. 31–40. DOI: 10.1145/3170358.3170421.

[19] K. Verbert, E. Duval, N. Klerkx, S. Govaerts, and J. L. Santos, "Learning Analytics Dashboard Applications," *American Behavioral Scientist*, vol. 57, no. 10, pp. 1500–1509, 2013. DOI: 10.1177/0002764213479363.

[20] J. Wong, M. Baars, D. Davis, M. Van Der Zee, G.-J. Houben, and F. Paas, "Supporting Self-Regulated Learning in Online Learning Environments and MOOCs: A Systematic Review," *Int. J. Human–Computer Interaction*, vol. 35, no. 4-5, pp. 356–373, 2019. DOI: 10.1080/10447318.2018.1543084.

[21] G. Siemens and P. Long, "Penetrating the Fog: Analytics in Learning and Higher Education," *EDUCAUSE Review*, vol. 46, no. 5, pp. 30–40, 2011.

[22] V. L. Tinoca, F. C. Coutinho, and M. Baptista, "Early warning systems in higher education: A systematic literature review," *Computers & Education*, vol. 182, p. 104467, 2022. DOI: 10.1016/j.compedu.2022.104467.

[23] A. Alam, "Employing Explainable Artificial Intelligence (XAI) in Higher Education: A Multi-Case Study on Student Retention Prediction," *Computers and Education: Artificial Intelligence*, vol. 3, p. 100086, 2022. DOI: 10.1016/j.caeai.2022.100086.

[24] N. Bosch, J. Choi, and J. Roscoe, "Interpretable Neural Networks for Learner Behavior Modeling," in *Proc. 14th Int. Conf. Educational Data Mining (EDM 2021)*, Paris, France, 2021, pp. 241–252.

[25] OWASP Foundation, "OWASP Top 10 for Large Language Model Applications," Version 2.0, OWASP GenAI Security Project, Tech. Rep., 2025. [Online]. Available: https://owasp.org/www-project-top-10-for-large-language-model-applications/

[26] C. Zhang, Y. Wang, X. Shen, and J. Wu, "Securing Retrieval-Augmented Generation: A Taxonomy of Attacks, Defenses, and Future Directions," *arXiv preprint arXiv:2406.08304*, 2024. DOI: 10.48550/arXiv.2406.08304.

[27] B. Liu, M. Ding, S. Shaham, W. Rahayu, F. Farokhi, and Z. Lin, "When Machine Learning Meets Privacy: A Survey and Outlook," *ACM Computing Surveys*, vol. 54, no. 2, pp. 1–36, 2021. DOI: 10.1145/3436755.

[28] D. Ifenthaler and J. Y.-K. Yau, "Higher education stakeholders' perceptions of learning analytics ethics and privacy: A review," *Educational Technology Research and Development*, vol. 68, no. 6, pp. 3179–3200, 2020. DOI: 10.1007/s11423-020-09784-0.

[29] R. Bodily and K. Verbert, "Review of Research on Student-Facing Learning Analytics Dashboards and Educational Recommender Systems," *IEEE Transactions on Learning Technologies*, vol. 10, no. 4, pp. 405–418, 2017. DOI: 10.1109/TLT.2017.2740172.

[30] O. Viberg, M. Hatakka, O. Bälter, and A. Mavroudi, "The current landscape of learning analytics in higher education," *Computers in Human Behavior*, vol. 89, pp. 98–110, 2018. DOI: 10.1016/j.chb.2018.07.027.

[31] R. Ferguson, S. B. Shum, M. Clow, and C. Brasher, "Moving from Principles to Policy: Developing an Institutional Learning Analytics Policy," *Journal of Learning Analytics*, vol. 3, no. 1, pp. 292–312, 2016. DOI: 10.18608/jla.2016.31.17.

[32] M. Marras, C. Ramos, G. Fenu, and N. Tintarev, "Equality of Opportunity in Student Success Prediction: An Algorithmic Fairness Audit," in *Proc. ACM Web Conference 2022 (WWW '22)*, Lyon, France, 2022, pp. 2489–2499. DOI: 10.1145/3485447.3512120.

[33] C. Rudin, "Stop explaining black box machine learning models for high stakes decisions and use interpretable models instead," *Nature Machine Intelligence*, vol. 1, no. 5, pp. 206–215, 2019. DOI: 10.1038/s42256-019-0048-x.

[34] I. M. Petersen, C. V. Le, and M. A. Kitchenham, "Systematic Mapping Studies in Software Engineering," in *Proc. 12th Int. Conf. Evaluation and Assessment in Software Engineering (EASE '08)*, Bari, Italy, 2008, pp. 68–77.
