# CampusOS manuscript revision summary

**Working source:** `C:\Users\prati\Downloads\Research+Paper_DNE (1).docx`  
**Revised manuscript:** `CampusOS_Bounded_Evaluation_Revised.docx`  
**Scope:** Evidence-calibrated academic revision. The supplied source was preserved; the revised manuscript is a separate file.

## Main changes

- Retitled the paper **“Design and Bounded Evaluation of a Dual-Plane University ERP Prototype”** to align the scope with the evidence.
- Rewrote the abstract, research questions, contributions, methods, results, discussion, threats to validity, limitations, and conclusion to distinguish implementation details from API observations and synthetic/scripted outputs.
- Kept the GPA simulation finding at its measured scope: row counts in two named tables did not change across 50 local requests. The manuscript no longer implies that every row value or side effect was checked.
- Retained the 80.93% trajectory-band change only as a result on constructed profiles evaluated with a copied JavaScript scoring function. Removed the unverified Sobol rankings and any implication of predictive validity.
- Reported the 100 security probes as a finite string-matcher result and retained the six administrative HTTP 500 responses as failures. Removed broad claims of complete isolation.
- Removed the hard-coded RAGAS-style scores and unreliable abstention rate as findings. The paper explains that the evaluated assistant used keyword routing, retrieval, and structured templates without active LLM generation.
- Reclassified cohort, intervention, and attendance script results as simulated or formula-level checks, not backend validation. Corrected the FSM count and stopped claiming 187 backend rejections.
- Corrected the benchmark description and testbed table: the latency script made sequential local requests; it did not run at concurrency 10. The reported latency remains descriptive for 25 requests per endpoint.
- Qualified retrieval authorization: the inspected institutional-document query did not apply a principal or tenant predicate. The manuscript no longer claims general multi-tenant retrieval isolation.
- Replaced the unverified bibliography item [22] with a verified 2024 systematic review on learning-analytics instructional interventions (DOI 10.18608/jla.2023.8093).
- Updated the generative-AI disclosure to cover literature discovery, evidence-to-claim review, editing, and organization. Authors should confirm it matches their actual use and the journal’s current rules before submission.

## Evidence that remains limited

The scripts were inspected but not rerun. The paper still reports limited observations from the retained artifacts; it does not report a new independent replication. There is no student/staff evaluation, production load test, active-LLM evaluation, backend validation of every intervention transition, complete database mutation audit, or measured privacy guarantee. The six HTTP 500 security responses and document-scope behavior require engineering follow-up before deployment.

## Source checks

Selected bibliographic records were checked against publisher, proceedings, or official-source pages: ERP references [1] and [2]; RAG references [3] and [31]; OWASP and secure-RAG sources [7] and [8]; and learning-analytics sources [13], [16], [17]–[20], [22], and [25]–[28]. This was a targeted check, not a complete passage-by-passage citation audit of all 31 references. Authors should verify every remaining reference and each sentence it supports before submission.

## Author actions before submission

1. Confirm the final AI-use disclosure and journal policy.
2. Verify all technical descriptions against the final branch/build and archived raw outputs.
3. Complete citation-to-claim review for all references, especially references not listed under “Source checks.”
4. Have all listed authors review the revised manuscript, approve the claims, and take responsibility for the submitted work.
