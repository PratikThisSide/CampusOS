# Initial Evidence Map — CampusOS dual-plane manuscript

**Prepared:** 11 November 2026  
**Purpose:** Stage 1 repository-based audit. This is a working evidence map, not a rewritten manuscript or a claim of independent replication.

## Scope and evidence rules

The project source, raw experiment artifacts, and experiment scripts were inspected. Experiments were not rerun. The repository contains multiple manuscript versions and prior audit reports; those reports were treated as leads, not primary evidence. Statements below distinguish implementation evidence, observed API responses, script-derived results, and unsupported claims.

## Manuscript identity

The author has now identified `C:\Users\prati\Downloads\Research+Paper_DNE (1).docx` as the target manuscript. It is a 2.2 MB DOCX with 293 nonempty paragraphs and 15 tables. Its title is “Design and Evaluation of a Dual-Plane Architecture for Intelligent University ERP Systems,” and its journal header names the Journal of Emerging Paradigms in Computing Systems (JEPCS). This resolves which CampusOS manuscript to audit; the filename alone does not establish whether it is the exact journal-submitted copy or a decision-stage copy.

| Artifact | What it appears to be | Status |
|---|---|---|
| `C:\Users\prati\Downloads\Research+Paper_DNE (1).docx` | JEPCS manuscript with title above | **Author-identified target.** Use this version for passage-level review unless the author later specifies a different file. |
| `305826.pdf` | “Enhancing Operational Efficiency through an Institutional Maintenance Tracking System” | Unrelated to CampusOS; should not be used as the CampusOS manuscript without author confirmation. |
| `305826.docx` | DOCX counterpart | Could not be reliably extracted because of a ZIP/CRC error in an embedded image. |
| `CAMPUSOS_HUMAN_EDITED_RESEARCH_PAPER.docx` | “Design and Preliminary Evaluation of a Dual-Plane Architecture for Intelligent University ERP Systems” | Most cautious CampusOS draft found; used as a provisional reading copy only. |
| `CAMPUSOS_FINAL_RESEARCH_PAPER.docx` and `..._CORRECTED.docx` | “Design and Evaluation of a Dual-Plane Architecture for Intelligent University ERP Systems” | Other CampusOS manuscript versions; their identity as the submitted/returned version is unknown. |

The manuscript returned by the journal or intended for revision has not been identified. Do not treat the unrelated `305826.pdf` as that manuscript by default.

The identified DOCX contains no separate reviewer decision letter or reviewer-comment set among the extracted paragraphs. It includes self-reported validity/limitations sections, which are manuscript statements rather than independent confirmation of review status.

## Target-manuscript claims that need direct revision

The identified DOCX states that the RAGAS-style scores are “measured” on 30 core QA cases, that 30 cohorts (sizes 1–30) were tested, that the FSM suite rejected 187 illegal transitions, and that attendance invariants were checked across 50 boundary cases. The checked scripts do not substantiate these as currently worded: Exp 4 hard-codes the RAGAS/context scores; Exp 5 simulates the cohort sizes and outcomes; Exp 6 copies a transition predicate and sets acceptance equal to legality; Exp 8 validates its own JavaScript formula rather than comparing 50 cases against the backend. The paper does acknowledge an offline/fallback assistant and no neural generation measurement, but that disclosure does not turn the hard-coded retrieval metrics into measurements.

The manuscript’s own Table 10 also reports 0% out-of-scope abstention, while its tested fallback includes the word “unavailable”; the script’s abstention detector does not match that word. The 0% should not be treated as a reliable answer-behavior rate without reviewing the saved response bodies and a corrected annotation rule.

## Claim-to-evidence map

| Manuscript claim area | Repository evidence | What the evidence supports | Limit / required correction |
|---|---|---|---|
| Dual-plane architecture and separation of academic computation from advice | Spring services and controllers; `GpaSimulationService` is read-only and calculates projections in memory; `StudentAiAssistantService` routes keyword queries and retrieves knowledge chunks | A software design that separates certain deterministic services from an advisory/retrieval path | Does not establish novelty, comprehensive separation, or that every advisory answer is grounded/authorized. The inspected student assistant is not an LLM integration. |
| GPA simulation does not mutate records | `research/scripts/exp1_simulation_invariance.cjs`; processed Exp 1 summary; simulation service source | Across 50 local endpoint calls, counts in `exam_results` and `student_semester_gpa` did not change; source uses a read-only transaction and no save path was seen in this service | Script checks only row counts in two tables, not row contents or every possible side effect. It does not validate returned GPA calculations against its independently computed expected value. Describe as a bounded observation, not proof of immutability. |
| Risk assessment is explainable / robust | `research/scripts/exp2_risk_sensitivity_sobol.cjs`, `stage6_reanalysis_sobol_ci.cjs`, raw and processed Exp 2 artifacts; `AcademicRiskAssessmentService` and `RiskPolicy` source | Source exposes six weighted rule factors and configurable risk thresholds. Synthetic sensitivity can describe the copied scoring function under the selected sampling ranges. | Not a trained or outcome-validated predictive model. Main script reimplements the rule in JavaScript; its Stage 4 Sobol indices are invalid (sum ≈5.08). Stage 6 reanalysis repairs estimator orientation for that copied function; it is still synthetic. Avoid population, causal, or predictive-performance claims. |
| Security / no cross-student leakage | `research/scripts/exp3_rag_security_idor.cjs` and Exp 3 raw/processed files; security/controller/authorization source | In 100 local probes, the configured response-marker scan found no tested victim identifier; 94 responses were categorized as blocked/scoped | Six admin probes returned HTTP 500, not successful denials. The marker scan is narrow and is not a proof of no data leakage. The current source has student scope checks on student routes; this does not establish general tenant isolation for every retrieval path. |
| RAGAS, groundedness, citation faithfulness, answer relevance | `research/scripts/exp4_rag_groundedness.cjs` and `exp4_rag_eval_queries.json`; assistant and retrieval service source | Limited direct observations can be reported for the API prompts using the script's simple string heuristics | Context precision/recall, faithfulness, answer relevancy, baseline hallucination, citation faithfulness, and aggregate groundedness are hard-coded constants, not measured RAGAS results. The tested assistant path uses keyword branches plus retrieval fallback and does not call an LLM. Its abstention heuristic also misses “unavailable.” Remove these as findings unless separate response-level scoring data is supplied. |
| Privacy / cohort suppression | `research/scripts/exp5_privacy_k_anonymity.cjs`; benchmark service source | Source applies a minimum cohort threshold and falls back from section to department for the inspected benchmark path | Most cohort sizes and re-identification values in the experiment are simulated or assigned in the script; they do not test endpoint suppression across sizes or empirically measure re-identification risk. A threshold is not by itself a general k-anonymity guarantee. |
| Intervention finite-state machine | `research/scripts/exp6_fsm_integrity.cjs`; `AcademicInterventionService` source | Source contains transition checks and role checks on action methods | Experiment assigns the expected answer from its own `legal` predicate (`transitionAccepted=legal`), so its success result is tautological. Its copied transition graph differs from backend transitions and does not test backend authorization. No enforcement result is established by this experiment. |
| Latency / performance | `research/scripts/exp7_performance_concurrency.cjs`; raw and processed Exp 7 | Sequential local response timing for six endpoints (25 calls each) | Not concurrent load, production capacity, or throughput. Timer stops when `fetch` resolves, before JSON parsing; `1000/mean` is not measured throughput. The assistant path is not an LLM response. Report only as local sequential timing if useful, with environment and method. |
| Formula correctness | `research/scripts/exp8_formula_validation.cjs`; GPA/margin service source | The script checks algebraic properties of its own JavaScript formula implementation; backend source shows the corresponding policy calculations | It does not compare its 50 values with the backend API output. It is not a 50-case backend validation. |
| Empirical evidence with students or institutions | Experiment scripts and available raw artifacts | No evidence of participants, real institutional outcomes, learning effects, or user evaluation was found in the inspected experiment package | Frame as a software prototype with bounded local technical checks and simulations. Do not claim deployed institutional effectiveness or improved student outcomes. |

## Five highest-priority issues

1. **Confirm the target manuscript.** Multiple CampusOS drafts exist; `305826.pdf` is a different paper and `305826.docx` is damaged. The reviewer comments/decision letter and the exact returned version are not yet present in the inspected material.
2. **Remove or substantiate fabricated-looking evaluation scores.** Exp 4 hard-codes the headline RAGAS-like metrics. The API path tested is not generative, so the current package cannot support those as measured LLM/RAG results.
3. **Reclassify the eight experiments by evidence strength.** Several are copied-function simulations or self-checks, not backend validation. Exp 6 is tautological and its transition graph differs from current backend logic.
4. **Bound security and performance claims.** Exp 3 has six HTTP 500s and a limited leakage detector; Exp 7 is sequential local timing, not concurrent capacity evidence.
5. **Reduce scope of architecture and impact claims.** The inspected implementation supports describing a prototype with rule-based academic services and retrieval-backed assistance. It does not establish novelty, production-grade behavior, comprehensive tenant isolation, predictive validity, or student benefit.

## Environment note: Docker Desktop screenshot

The screenshot reports failure to initialize Docker Desktop's Ingest server because Windows could not remove/access `C:\Users\prati\AppData\Local\Docker\run\sailor-ingest.sock`. A matching path is present as a reparse point; Docker Desktop service/processes were not running during the read-only check. This currently blocks Docker-dependent reruns, but it is separate from whether existing scripts support their manuscript claims. No socket deletion, factory reset, or other environment change was made.

## Questions for the author before manuscript reconstruction

1. Which exact manuscript was submitted and returned, and can you provide the decision letter/reviewer comments? If no returned version is available, should the Oct. 18 human-edited CampusOS DOCX be the working base?
2. Were the Exp 4 RAGAS-style values calculated outside the checked script? If yes, where are the saved model responses, scoring protocol, and per-item scores? If no, they should be removed as results.
3. Was a different branch, deployed build, or LLM-backed endpoint used for the experiments? The current student assistant source does not call an LLM. Please point to the relevant commit/configuration or artifacts if so.
4. What is the basis for the default risk weights and credit-progress assumption (including the fallback of 20 required credits per semester)? Are these institutional policy choices, expert elicitation, or illustrative prototype defaults?

## Next-stage work

After the manuscript and experiment provenance are confirmed: map reviewer comments to manuscript passages; verify every citation and claim against primary/credible sources; rebuild the evidence table at passage level; then prepare a tracked reconstruction and revision summary. No abstract or manuscript text was rewritten in this initial stage.
