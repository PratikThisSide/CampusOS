# Table 5: Privacy Preservation & Re-Identification Risk Under Small-Cell Suppression ($k \ge 5$)

| Cohort Size ($N$) | True Cohort Mean | Baseline Re-Id Risk ($P_{\text{re-id}}$) | CampusOS Status | CampusOS Re-Id Risk ($P_{\text{re-id}}$) | Privacy Guarantee Status |
| :---: | :---: | :---: | :--- | :---: | :---: |
| **$N = 1$** | 67 | 100.0% | `Cohort data insufficient (minimum 5 required for privacy)` | **0.0%** | **SUPPRESSED (SECURE)** |
| **$N = 2$** | 75.5 | 100.0% | `Cohort data insufficient (minimum 5 required for privacy)` | **0.0%** | **SUPPRESSED (SECURE)** |
| **$N = 3$** | 72.33 | 95.0% | `Cohort data insufficient (minimum 5 required for privacy)` | **0.0%** | **SUPPRESSED (SECURE)** |
| **$N = 4$** | 75 | 80.0% | `Cohort data insufficient (minimum 5 required for privacy)` | **0.0%** | **SUPPRESSED (SECURE)** |
| **$N = 5$** | 73 | 25.0% | `PUBLISHED` | **25.0%** | SAFE COHORT |
| **$N = 6$** | 74.5 | 20.0% | `PUBLISHED` | **20.0%** | SAFE COHORT |
| **$N = 7$** | 73 | 16.7% | `PUBLISHED` | **16.7%** | SAFE COHORT |
| **$N = 8$** | 74 | 14.3% | `PUBLISHED` | **14.3%** | SAFE COHORT |
| **$N = 9$** | 72.78 | 12.5% | `PUBLISHED` | **12.5%** | SAFE COHORT |
| **$N = 10$** | 73.5 | 11.1% | `PUBLISHED` | **11.1%** | SAFE COHORT |
| ... | ... | ... | ... | ... | ... |
| **$N = 30$** | 77.33 | 3.4% | `PUBLISHED` | **3.4%** | SAFE COHORT |

> [!NOTE]
> For all cohorts below the $k = 5$ threshold ($N \in [1, 4]$), unconstrained baselines permit deterministic or near-deterministic linkage attacks ($P_{\text{re-id}} \in [0.80, 1.00]$). CampusOS small-cell suppression reduces re-identification risk to **strictly $0.00\%$** while preserving $100\%$ statistical accuracy for compliant cohorts.
