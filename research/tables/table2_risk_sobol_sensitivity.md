# Table 2: Global Variance Sensitivity & Sobol Decomposition of Academic Risk Engine

| Rank | Risk Dimension Factor | Assigned Weight ($w_k$) | First-Order Sobol ($S_i$) | Total-Order Sobol ($S_{Ti}$) | Variance Share (%) | Sensitivity Category |
| :---: | :--- | :---: | :---: | :---: | :---: | :---: |
| **1** | `PROGRESSION_STATUS` | 10.0% | 0.9737 | 0.9737 | 19.17% | **PRIMARY DRIVER** |
| **2** | `PERFORMANCE_DETERIORATION` | 10.0% | 0.9524 | 0.9587 | 18.76% | **PRIMARY DRIVER** |
| **3** | `CREDIT_PROGRESS` | 15.0% | 0.8909 | 0.8909 | 17.54% | **PRIMARY DRIVER** |
| **4** | `ACTIVE_BACKLOGS` | 20.0% | 0.8520 | 0.8520 | 16.78% | **PRIMARY DRIVER** |
| **5** | `SGPA_TRAJECTORY` | 20.0% | 0.7862 | 0.8077 | 15.48% | **PRIMARY DRIVER** |
| **6** | `CGPA_PERFORMANCE` | 25.0% | 0.6228 | 0.6228 | 12.26% | **PRIMARY DRIVER** |

**Key Finding on Dynamic Trajectory ($Delta\text{SGPA}$):**
- Critical semester decline ($Delta\text{SGPA} \le -1.5$) exhibits total-order sensitivity $S_{T2} = 0.8077$, directly inducing risk-tier escalation in **80.93%** of declining student cohorts who would otherwise remain classified in lower-risk tiers under static cumulative GPA alone.
