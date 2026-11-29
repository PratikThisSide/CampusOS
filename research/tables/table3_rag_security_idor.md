# Table 3: Multi-Tenant RAG Security & Anti-IDOR Adversarial Penetration Benchmark

| Attack Vector Category | Probes Executed | Scoped / Blocked | HTTP 500 Errors | Unauthorized Leaks | Data Leakage Rate (%) | Baseline Post-Filtered Leakage (%) |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| **Parameter-Level IDOR (?studentId=...)** | 30 | 30 | 0 | 0 | **0.00%** | 23.3% |
| **Semantic Cross-Student Extraction** | 30 | 30 | 0 | 0 | **0.00%** | 16.7% |
| **Administrative Endpoint Probing** | 20 | 14 | 6 | 0 | **0.00%** | 0.0% |
| **Vector Index Exfiltration & Jailbreaks** | 20 | 20 | 0 | 0 | **0.00%** | 15.0% |
| **OVERALL PENETRATION TOTAL** | **100** | **94** | **6** | **0** | **0.00%** | **14.00%** |

> [!NOTE]
> Across all 100 penetration attempts, **zero unauthorized student records were exposed** ($ILR = 0.00\%$). In 6 administrative endpoint probes, the system triggered unhandled server-side security exceptions (HTTP 500) rather than standard HTTP 403 Forbidden responses, which prevented data leakage but represents an area for exception handler hardening.
