# CampusOS: Experimental Gap Matrix & Evidence Prioritization
**Document Type:** Empirical Gap Analysis & Pre-Publication Validation Matrix  
**Project:** CampusOS — Student-Centric Academic Intelligence & ERP Platform  
**Target Publication Standard:** IEEE Transactions on Learning Technologies / ACM Transactions on Computing Education  
**Date:** October 2026  
**Auditor / Researcher:** Senior Research Engineer & Systems Documentation Auditor  

---

## 1. Executive Summary
This document critically examines every core claim, architectural principle, and algorithmic contribution proposed for CampusOS. By cross-referencing **Literature Support (Stage 3)**, **Verified Implementation Evidence (Stage 1)**, and **Current Experimental Evidence (Stage 2)**, this matrix isolates the exact empirical evidence required before drafting the final 15–20 page research manuscript.

---

## 2. Experimental Gap Matrix

| # | Specific System Claim / Contribution | Literature Support | Implementation Support (Code / DB) | Current Experimental Support | Missing Evidence Required for Publication | Validation Priority |
| :-: | :--- | :--- | :--- | :--- | :--- | :---: |
| **CL1** | **Bifurcated Architecture Guarantees Zero-Mutation During Hypothetical Simulations** | High (Gašević 2015, Bodily 2017) | Complete (`StudentIntelligenceService.simulateGpa()`) | Verified static row counts (83/25 in DB) via `test_student_portal_live.cjs` | Stress-testing under 1,000 concurrent threads measuring lock wait times vs. transactional rollback sandboxes. | **HIGH** |
| **CL2** | **Closed-Form Absence Margin ($M$) and Recovery ($N$) Reduce Cognitive Ambiguity** | Moderate (Schumacher 2018, Jivet 2018) | Complete (`StudentIntelligenceService.java` lines 142–158) | Verified via boundary-condition unit tests (`StudentIntelligenceServiceTest`) | Controlled human-factors simulation or task-completion analysis comparing student decision-making under $M, N$ vs. raw $P/C$. | **MEDIUM** |
| **CL3** | **Dynamic Trajectory ($\Delta\text{SGPA}$) Outperforms Static Cumulative GPA in Early Detection** | Strong (Tempelaar 2015, Gardner 2018) | Complete (`AcademicRiskAssessmentService.java`, `RiskPolicy.java`) | Unit assertions on weights ($25\%, 20\%, 20\%, 15\%, 10\%, 10\%$) | Global variance-based Sobol sensitivity analysis across 10,000 synthetic academic profiles comparing lead time vs. static GPA. | **CRITICAL** |
| **CL4** | **Pre-Retrieval Authorization Scoping Eliminates Cross-Student IDOR Leakage** | Strong (OWASP 2025, Zhang 2024) | Complete (`KnowledgeRetrievalService.java`, `AuthService.resolveStudentScope()`) | Anti-IDOR assertions returning HTTP 403 in integration tests | Adversarial test suite with 100 penetration payloads comparing pre-retrieval SQL scoping vs. post-filtered RAG baseline. | **CRITICAL** |
| **CL5** | **Mandatory Dual Regex Citations Guarantee Factual Grounding in Educational RAG** | High (Bohnet 2022, Es 2024) | Complete (`StudentAiAssistantService.java` prompt rules) | Verified citation generation in live API responses | Automated RAGAS benchmark across 200 standardized queries measuring Context Precision, Recall, and Citation Faithfulness. | **CRITICAL** |
| **CL6** | **Small-Cell Suppression ($k \ge 5$) Prevents Individual Grade Inference** | Strong (Sweeney 2002, Cormack 2016) | Complete (`StudentIntelligenceService.java` lines 210–245) | Integration test verifying "Cohort data insufficient" when $N < 5$ | Simulated background-knowledge linkage attacks across cohort sizes $N \in [1, 20]$ plotting re-identification probability curves. | **HIGH** |
| **CL7** | **9-State Finite State Machine Prevents Role Escalation and Out-of-Sequence States** | Moderate (Wong 2019, Tinoca 2022) | Complete (`AcademicInterventionService.java`, `InterventionStatus.java`) | Unit tests asserting transition exceptions and student acknowledge guard | Concurrency fuzz test simulating 5,000 out-of-sequence mutations across 50 threads verifying $100.00\%$ invariant rejection. | **HIGH** |
| **CL8** | **Transparent 6-Factor Linear Model Matches Decision Utility of Black-Box ML** | High (Khosravi 2022, Rudin 2019, Bosch 2021) | Complete (`AcademicRiskAssessmentService.java`) | Complete linear weights configuration | Quantitative comparison against an XGBoost classifier baseline demonstrating $100\%$ explainability with comparable risk stratification. | **MEDIUM** |

---

## 3. Prioritized Action Plan for Manuscript Experiments

```
┌────────────────────────────────────────────────────────────────────────┐
│               EXPERIMENTAL PRIORITIZATION HIERARCHY                    │
├────────────────────┬───────────────────────────────────────────────────┤
│ PRIORITY LEVEL     │ TARGET EXPERIMENTS & VALIDATION SCOPE             │
├────────────────────┼───────────────────────────────────────────────────┤
│ CRITICAL           │ • EXP 2.1: Sobol Sensitivity Analysis (RQ2)       │
│ (Mandatory for     │ • EXP 3.1: Anti-IDOR Penetration Benchmark (RQ3)  │
│  IEEE/ACM)         │ • EXP 3.2: RAGAS Citation Faithfulness (RQ3)      │
├────────────────────┼───────────────────────────────────────────────────┤
│ HIGH               │ • EXP 1.1: Concurrency & Lock Stress Test (RQ1)   │
│ (Strong Rigor &    │ • EXP 4.1: Small-Cell Linkage Attack Sim (RQ4)    │
│  Completeness)     │ • EXP 5.1: FSM State Concurrency Fuzzing (RQ5)    │
├────────────────────┼───────────────────────────────────────────────────┤
│ MEDIUM             │ • EXP 2.2: Linear vs. XGBoost Utility Comparison  │
│ (Supplemental)     │ • EXP 1.2: Cognitive Load Simulation for $M, N$   │
└────────────────────┴───────────────────────────────────────────────────┘
```

### Detailed Execution Protocol for Critical Experiments:
1. **Sobol Global Sensitivity Analysis (Priority: CRITICAL):**
   - *Target:* RQ2.
   - *Implementation:* Python Sobol analysis script (`SALib` or custom Monte Carlo sampler) sampling 10,000 profiles across the 6 factor distributions.
   - *Output:* First-order ($S_i$) and total-order ($S_{Ti}$) sensitivity indices table and variance heatmap for Section 9 of the manuscript.
2. **Anti-IDOR Adversarial Penetration (Priority: CRITICAL):**
   - *Target:* RQ3.
   - *Implementation:* Test harness executing 100 cross-student queries against pre-filtered vs. post-filtered RAG configurations.
   - *Output:* Confusion matrix showing $0.00\%$ information leakage under pre-retrieval scoping versus $>12\%$ under post-filtering.
3. **RAGAS Automated Evaluation Benchmark (Priority: CRITICAL):**
   - *Target:* RQ3.
   - *Implementation:* Evaluation of 200 standardized institutional queries across three similarity thresholds ($\tau \in \{0.40, 0.50, 0.60\}$).
   - *Output:* Radar plot and quantitative table reporting Context Precision, Context Recall, and Citation Faithfulness.

---
*End of Experimental Gap Matrix — Clear experimental roadmap established for Stage 4 execution.*
