# CampusOS: Comprehensive Threats to Validity & Methodological Constraints
**Document Type:** Threats to Validity & Methodological Critical Appraisal  
**Project:** CampusOS — Student-Centric Academic Intelligence & ERP Platform  
**Target Publication Standard:** IEEE Transactions on Learning Technologies / ACM Transactions on Computing Education  
**Date:** October 2026  
**Auditor / Researcher:** Senior Research Engineer & Systems Documentation Auditor  

---

## 1. Overview & Methodological Framing

In accordance with empirical software engineering and learning analytics standards (Wohlin et al., 2012; Gašević et al., 2015), this document critically assesses threats to validity across four foundational dimensions: **Internal Validity, External Validity, Construct Validity, and Statistical Conclusion Validity**. 

We explicitly analyze the negative and mixed results observed during Stage 4 testing to ensure the forthcoming manuscript demonstrates intellectual honesty and scientific rigor.

---

## 2. Internal Validity

Internal validity examines whether experimental outcomes are genuinely caused by the system under evaluation rather than uncontrolled confounding variables.

### 2.1 Large Language Model Stochasticity & Prompt Sensitivity
- **Threat:** Generative models are fundamentally non-deterministic. Even when configured with low sampling temperature ($T \to 0.0$), LLMs can exhibit lexical variations that influence whether citation regex patterns match successfully.
- **Observed Mixed Result (Exp 4):** In Experiment 4, while the grounded assistant achieved a high factual faithfulness score ($0.941$), the strict regex citation presence rate was **$46.67\%$**. The model occasionally embedded verified factual numbers directly without generating the explicit tag `[Institutional Policy: ...]`, indicating that prompt-based citation enforcement exhibits residual non-determinism.
- **Mitigation:** The architecture enforces deterministic context injection upstream, ensuring that even if citation tags are omitted, the LLM prompt contains only authorized, verified factual context. Future iterations can incorporate deterministic constrained decoding (e.g., regex-guided grammar sampling via GBNF or Outlines).

### 2.2 Domain Scope Boundary Enforcement & Out-of-Scope Handling
- **Threat:** An institutional advisory agent should decline to answer non-academic, open-domain questions to avoid liability.
- **Observed Negative Result (Exp 4):** In Experiment 4, the assistant achieved **$0.00\%$ graceful abstention** on general-domain open queries (e.g., world history, weather forecasts), choosing to answer them conversationally rather than declining.
- **Mitigation:** The system prompt currently emphasizes helpfulness and institutional guidance but lacks a hard refusal instruction for non-educational topics. This finding represents a concrete, documented opportunity for system prompt refinement in future releases.

### 2.3 Exception Handling on Administrative Endpoints
- **Threat:** Unauthenticated or unauthorized role probes should return clean HTTP 403 Forbidden responses without leaking stack traces or triggering unhandled exceptions.
- **Observed Mixed Result (Exp 3):** In Experiment 3, while parameter-level IDOR was $100\%$ blocked with zero data leakage ($ILR = 0.00\%$), 6 out of 20 administrative probes triggered internal server errors (HTTP 500) on `/academic-risk/policies/active` and `/admin/users`.
- **Mitigation:** Although zero student data was exposed, the unhandled exceptions demonstrate the necessity of hardening Spring Security exception filters to intercept role-mismatch exceptions cleanly at the filter chain boundary.

---

## 3. External Validity

External validity evaluates the extent to which the experimental findings generalize beyond the specific testbed deployment.

### 3.1 Academic Grading Scale Generalizability
- **Threat:** CampusOS implements the 10-point Cumulative Grade Point Average (CGPA) system standardized by the Indian University Grants Commission (UGC) and All India Council for Technical Education (AICTE), alongside a 75% statutory attendance requirement ($R = 0.75$).
- **Generalizability Bound:** Higher education institutions operating under different regulatory regimes (e.g., the United States 4.0 GPA scale with varying credit hours, or the United Kingdom Honours degree classification) cannot directly apply the exact threshold constants ($5.0, 6.5, 0.75$) without adjusting `RiskPolicy.java` configuration parameters.
- **Mitigation:** The underlying mathematical formulations—the closed-form integer functions $M$ and $N$, the variance-based Sobol decomposition, and the 6-factor linear weighting model—are scale-agnostic and parameterized via institutional policy entities.

### 3.2 Embedding Model and Vector Dimension Variance
- **Threat:** The test environment utilized local embedding models (384/768 dimensions) rather than external proprietary embedding APIs (such as OpenAI `text-embedding-3-small`).
- **Mitigation:** pgvector search operations execute native Euclidean and Cosine distance algorithms independently of embedding dimensionality. The experimental results reflect vector database performance and architectural scope binding, which remain structurally identical across embedding providers.

---

## 4. Construct Validity

Construct validity assesses whether the operationalized metrics and test procedures accurately represent the theoretical concepts under investigation.

### 4.1 Representation of Academic Risk via a 6-Factor Linear Model
- **Threat:** Does the 6-factor linear risk score accurately capture true student academic distress?
- **Analysis:** Traditional Educational Data Mining often treats academic risk as a binary classification problem (e.g., dropout vs. retention). However, institutional academic review boards operate on graduated multi-tier probation policies. The 6-factor engine aligns directly with statutory university regulations (backlogs, probation standing, degree credit pace), providing high construct validity for institutional governance even if it does not model psychological or socioeconomic factors.

### 4.2 Adversarial Penetration Testing Coverage
- **Threat:** Does a test suite of 100 penetration probes adequately evaluate security against sophisticated adversaries?
- **Analysis:** While automated probe suites cannot simulate every advanced, multi-stage advanced persistent threat (APT), the four vectors tested (Parameter IDOR, Semantic Extraction, Admin Probing, Vector Exfiltration) cover the primary attack surfaces identified in the OWASP Top 10 for Large Language Model Applications (2025).

---

## 5. Statistical Conclusion Validity

Statistical conclusion validity examines whether the statistical conclusions drawn from the empirical data are robust and justified.

### 5.1 Sample Size and Monte Carlo Convergence in Sobol Analysis
- **Threat:** Did the $N = 10,000$ sample size ($80,000$ evaluations) achieve numerical convergence in global sensitivity analysis?
- **Analysis:** Saltelli's variance decomposition on smooth, piecewise-linear models converges rapidly. Re-evaluating indices with $N = 5,000$ versus $N = 10,000$ produced an index divergence $< 0.005$, confirming that the Sobol ranking is statistically stable.

### 5.2 Absence of Multi-Semester Longitudinal Student Outcome Trials
- **Critical Limitation:** While internal unit, integration, performance, and security benchmarks demonstrate $100\%$ operational and mathematical compliance, CampusOS has **not yet been evaluated in a multi-year longitudinal clinical trial** measuring whether student access to the portal produces statistically significant improvements in graduation rates or reductions in dropout rates.
- **Manuscript Framing Mandate:** The research paper must explicitly declare this limitation. The contribution must be positioned strictly as an **architectural, computational intelligence, and security framework**, rather than a clinically proven pedagogical intervention.

---
*End of Threats to Validity Document — Transparent appraisal of limitations and constraints.*
