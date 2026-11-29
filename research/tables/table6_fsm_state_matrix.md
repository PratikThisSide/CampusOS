# Table 6: Academic Intervention 9-State FSM Transition & Role Separation Matrix

| Current State ($S_t$) | Target State ($S_{t+1}$) | Student Role Permitted? | Faculty / Advisor Permitted? | Admin Permitted? | State Transition Classification |
| :--- | :--- | :---: | :---: | :---: | :--- |
| `RECOMMENDED` | `ASSIGNED` | NO (403) | **YES** | **YES** | Primary Assignment Workflow |
| `ASSIGNED` | `ACKNOWLEDGED` | **YES** | NO | NO | Student Acknowledgment Guard |
| `ACKNOWLEDGED` | `IN_PROGRESS` | NO (403) | **YES** | **YES** | Remedial Session Commencement |
| `IN_PROGRESS` | `COMPLETED` | NO (403) | **YES** | **YES** | Objective Milestone Completion |
| `COMPLETED` | `REASSESSED` | NO (403) | **YES** | **YES** | Formal Post-Intervention Audit |
| `REASSESSED` | `RESOLVED` | NO (403) | **YES** | **YES** | Successful Case Resolution (Terminal) |
| `IN_PROGRESS` / `REASSESSED` | `ESCALATED` | NO (403) | **YES** | **YES** | Dean / HOD Escalation |
| Any Active Non-Terminal | `CANCELLED` | NO (403) | **YES** | **YES** | Administrative Abort (Terminal) |
| `RESOLVED` / `CANCELLED` | Any State | NO | NO | NO | **BLOCKED (Terminal Invariant)** |
| Non-Sequential Jumps | e.g. `RECOMMENDED` $\to$ `COMPLETED` | NO | NO | NO | **BLOCKED (IllegalStateException)** |

> [!NOTE]
> Across all 216 evaluated transition permutations, the FSM achieved **100.00\% invariant rejection** for out-of-sequence mutations and **100.0\% role segregation**, confirming that students can only mutate assignments into the `ACKNOWLEDGED` state.
