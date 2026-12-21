from pathlib import Path
from docx import Document

SRC = Path(r"C:\Users\prati\Downloads\Research+Paper_DNE (1).docx")
OUT = Path(__file__).with_name("CampusOS_Bounded_Evaluation_Revised.docx")
doc = Document(SRC)


def setp(index, text):
    p = doc.paragraphs[index - 1]
    if p.runs:
        p.runs[0].text = text
        for run in p.runs[1:]:
            run.text = ""
    else:
        p.add_run(text)


def setcell(cell, text):
    p = cell.paragraphs[0]
    if p.runs:
        p.runs[0].text = text
        for run in p.runs[1:]:
            run.text = ""
    else:
        p.add_run(text)
    for extra in cell.paragraphs[1:]:
        for run in extra.runs:
            run.text = ""


paragraphs = {
    3: "Design and Bounded Evaluation of a Dual-Plane University ERP Prototype",
    11: "Keywords— university ERP; academic decision support; deterministic computation; student data governance; retrieval systems; software evaluation",
    25: "CampusOS was developed to combine academic recordkeeping with selected student decision-support functions while separating official calculations from advisory retrieval. This paper describes the implemented prototype and evaluates a limited set of local software behaviors.",
    26: "The design separates deterministic services for academic calculations and workflow state from a retrieval-oriented advisory path. The separation is an implementation boundary in this prototype; it is not, by itself, a proof of security, privacy, or production readiness.",
    29: "The deterministic services cover GPA calculations and simulations, attendance metrics, policy-based risk scoring, cohort-summary suppression, and intervention workflows. The advisory endpoint uses intent routing, institutional-document retrieval, and structured fallback responses when the neural runtime is unavailable. The evaluated endpoint did not generate answers with an active language model.",
    30: "The evaluation is organized around bounded observations: (1) row-count stability in two academic tables during GPA-simulation requests; (2) synthetic sensitivity of a copied risk-scoring function; (3) response-pattern results from a finite local security probe suite; and (4) descriptive sequential response times. Additional harnesses model cohort sizes and workflow or formula cases, but do not establish corresponding backend behavior.",
    31: "The following questions delimit the evidence reported here:",
    32: "RQ1 (Simulation observation): Did row counts in the two inspected academic tables change during the 50 tested GPA-simulation requests?",
    33: "RQ2 (Synthetic policy sensitivity): How often did inclusion of the trajectory factor change the risk band in the selected synthetic profiles?",
    34: "RQ3 (Security probes): What responses and selected sensitive-string matches were observed in the 100 configured local probes?",
    35: "RQ4 (Advisory harness): Which properties of the 50-query harness are directly supported by retained, computed evidence, and which reported metrics are not reproducible from the checked script?",
    36: "RQ5 (Implementation): What cohort-suppression and intervention-transition behavior is visible in source code, and what remains unvalidated by the experiment scripts?",
    37: "RQ6 (Local timing): What sequential response times were recorded for the six endpoints in the single local run?",
    38: "RQ7 (Attendance): Do the available scripts establish backend correctness for attendance margin and recovery calculations?",
    40: "This paper makes three bounded contributions:",
    41: "1. It describes a dual-plane university ERP prototype that keeps selected academic calculations in deterministic services and separates them from a retrieval-oriented student assistant.",
    42: "2. It reports a limited local evaluation with explicit boundaries: 50 simulation requests showed no row-count change in two inspected tables; 100 security probes produced no selected sensitive-string matches, while six administrative probes returned HTTP 500.",
    43: "3. It audits the experiment package and distinguishes source-level behavior, API observations, synthetic model outputs, and unsupported or unreproducible evaluation metrics.",
    44: "The study does not evaluate student outcomes, predictive validity, user acceptance, production capacity, or the effectiveness of academic interventions.",
    67: "The reviewed literature addresses higher-education information systems, learning analytics, retrieval-augmented generation, and educational data governance. This paper makes a systems-design contribution by describing one prototype that combines selected functions under separate responsibilities; it does not claim that these functions are absent from commercial systems or establish novelty through a product benchmark.",
    68: "Table 1. Conceptual Positioning of the CampusOS Prototype",
    73: "CampusOS separates academic record processing from the advisory endpoint. The separation is implemented across services and permissions in the inspected code. It should be understood as a design property of the current prototype, not as an empirically established guarantee that every data path is isolated.",
    78: "The deterministic services are implemented in Spring Boot on Java 21 and include the following operations:",
    80: "2. Simulation service: calculates hypothetical GPA scenarios in application memory. Source inspection found a read-only transaction for the GPA simulation path; the experiment checked row counts in two tables after requests.",
    82: "4. Academic risk service: applies a six-factor, configured policy score. The score is rule-based and has not been validated against student outcomes.",
    83: "5. Intervention service: contains transition checks and action-level role restrictions. The experiment script does not independently validate those backend checks.",
    85: "The student assistant endpoint routes selected intents to structured responses and can retrieve institutional knowledge chunks. The code path exercised by the evaluation did not invoke an active LLM.",
    86: "1. Student-specific branches: student identity is resolved through backend authorization services for the inspected student routes. This does not imply that all retrieval queries are tenant-scoped.",
    87: "2. Institutional retrieval: the assistant requests up to three relevant chunks from READY institutional documents using a configured similarity threshold. The inspected query does not apply a principal or tenant predicate. The repository does not establish document-level multi-tenant isolation.",
    89: "3. Response provenance: source markers may be returned in some responses. Marker presence is not equivalent to claim-level source support, and the experiment package contains no verified claim-to-source annotations.",
    90: "4. Fallback behavior: when neural inference is unavailable, common intents are handled with keyword routing and structured templates. The local evaluation used this fallback; its results should not be described as LLM-generation performance.",
    92: "CampusOS authenticates requests and applies role and student-scope checks in the inspected controllers and authorization service. Student-specific record access uses server-side identity resolution. These source-level controls do not establish end-to-end tenant isolation, particularly for the global institutional-document retrieval path.",
    96: "This architecture is intended to reduce direct object-reference risks on student record routes. The finite probe suite provides only limited evidence for the tested requests and response patterns.",
    100: "The equations below describe the implemented policy at a high level. GPA calculations use configured attempt-selection rules; reproduction requires the exact institution policy and deployment configuration.",
    104: "For cumulative GPA, the service groups eligible published attempts by course and applies its configured repeat-attempt rule. In the inspected implementation, a passing attempt supersedes a failed attempt; among passing attempts the higher grade point is selected. The rule is implementation-specific and should be checked against institutional policy before deployment.",
    114: "CampusOS uses a six-factor policy with configured weights rather than a model trained on historical student outcomes: cumulative GPA (25%), semester GPA trajectory (20%), active backlogs (20%), credit progress (15%), progression status (10%), and sustained deterioration (10%). The resulting score is a policy indicator, not a probability of failure.",
    122: "The service combines weighted factor scores using institution-configured thresholds and factor rules. The repository contains the implementation, but the manuscript’s synthetic experiment reimplements the score in JavaScript rather than calling this backend service. The sensitivity result below therefore applies to that copied function and its constructed input domain, not to live student records or the deployed backend.",
    124: "The trajectory component compares the latest semester GPA with the preceding semester GPA. Its contribution can change the policy band in constructed profiles; this does not show that the change predicts a future outcome.",
    141: "The inspected benchmark service applies a minimum cohort threshold of five and, for the attendance summary path, can broaden a small section cohort to a department cohort before suppressing the result if the count remains below threshold. This is a limited disclosure-control rule, not a formal privacy guarantee.",
    142: "The experiment script’s cohort-size scenarios are synthetic and do not exercise the endpoint over 30 live cohorts. No empirical re-identification or linkage-risk evaluation was found.",
    145: "Small-cell suppression is not differential privacy or a general demonstration of k-anonymity. The inspected rule does not establish protection from repeated-query differencing, overlapping-cohort inference, or auxiliary information.",
    147: "The backend defines intervention states and transition checks, with role restrictions applied by workflow actions. The checked experiment reimplements a transition predicate and derives its expected acceptance from that same predicate; it therefore does not validate backend transition enforcement.",
    149: "In the implementation, transition validation and role checks are separate concerns. A source-level review can describe these controls, but an integration test must call the backend actions and assert both state changes and authorization outcomes.",
    152: "The inspected backend includes guards on intervention actions. The current experiment does not establish exhaustive state-machine correctness or role enforcement.",
    153: "1. Student role boundary: selected student actions are limited to acknowledging an intervention assigned to that student.",
    154: "2. Transition ordering: the service checks requested transitions against its implementation-defined transition rules.",
    155: "3. Role checks: permissions are applied by specific workflow actions rather than a universal role parameter in the transition helper.",
    156: "4. Terminal handling: terminal-state behavior must be tested through backend requests; the existing script does not provide that validation.",
    160: "The evaluation addresses seven questions using source inspection, retained experiment outputs, and local API observations. The evidence types are reported separately; script-generated simulations are not treated as backend test results.",
    161: "RQ1: 50 GPA simulation requests were followed by row-count checks on two academic tables.",
    162: "RQ2: a JavaScript copy of the six-factor risk policy was evaluated on 10,000 synthetic profiles (80,000 factor evaluations); a selected subset was used for a trajectory-band comparison.",
    163: "RQ3: 100 local probes covered forged student identifiers, cross-student prompts, student requests to administrative endpoints, and prompts directed at institutional retrieval.",
    164: "RQ4: 50 advisory queries were issued, but the headline RAGAS-style values are hard-coded in the script and the remaining string heuristics are not a validated answer-quality evaluation.",
    165: "RQ5: cohort scenarios and transition cases were simulated in scripts; neither set establishes endpoint-level suppression or backend state-machine enforcement.",
    166: "RQ6: 150 requests were timed sequentially across six endpoints, with 25 requests per endpoint.",
    167: "RQ7: attendance formulas were checked in JavaScript; the available script does not compare 50 expected values with backend endpoint responses.",
    168: "These scripts and raw files are retained in the project repository. They were inspected for this revision but not rerun. Some scripts reproduce policy logic in JavaScript, and several generated summary fields are hard-coded; those outputs are identified below rather than presented as empirical measurements.",
    170: "The local measurements were collected on one workstation and should not be generalized to a production deployment.",
    171: "- Host hardware: Intel Core i5-12500H, 16 GB RAM, and NVMe storage (as recorded in the manuscript testbed notes).",
    172: "- Operating system: Windows 11 Enterprise, build 22631.",
    173: "- Runtime: OpenJDK 21 and Node.js v24.20.0; the exact Java build was not consistently recorded.",
    174: "- Application and database: Spring Boot 3.4.1 and PostgreSQL 18.4 with pgvector, as recorded in the testbed notes.",
    175: "- Network and harness: TCP loopback; the timing script issued requests sequentially. No concurrent-load configuration is supported by the checked script.",
    184: "The following metrics are retained only where their operational definitions match the available evidence.",
    185: "Row-count observation: change in row counts of the two inspected tables before and after the simulation requests. This is not a complete database-mutation audit.",
    186: "Sensitive-string match rate: percentage of inspected HTTP response bodies matching the finite set of selected regular-expression patterns. A zero match does not rule out other disclosures.",
    187: "HTTP 500 count: number of probes ending in an unhandled server error; these are failures, not successful authorization denials.",
    188: "Sequential response time: time recorded by the harness for each local fetch request. It is descriptive, based on 25 requests per endpoint, and not a throughput or concurrency measure.",
    189: "RAGAS, context precision/recall, and answer relevancy: excluded from results because the script stores these as constants rather than calculating them from per-query responses and a documented scoring run.",
    190: "Citation, false-premise, and abstention checks: the script uses simple response-string heuristics without human-labeled answer-level ground truth. The abstention pattern does not match the fallback phrase ‘unavailable,’ so its reported zero-abstention value is not reliable.",
    191: "Confidence intervals are not used to generalize across the deliberately constructed probe sets. Any binomial interval would describe a hypothetical repeated process under strong assumptions, not the vulnerability rate in real use.",
    195: "Across 50 local GPA simulation requests, the row counts in exam_results and student_semester_gpa remained unchanged. This is a bounded observation for the two tables and request set. It does not establish unchanged row contents, absence of trigger or external side effects, or complete immutability of every ledger path.",
    197: "The main risk-sensitivity script sampled 10,000 synthetic profiles and evaluated eight factor-removal variants per profile. Its initial variance-based indices are not reported because the estimator implementation and sampling record do not support independent reproduction. A later reanalysis applies an estimator to the same copied JavaScript scoring function; it remains a synthetic analysis of that function, not of live backend behavior or a student population.",
    200: "In the selected synthetic subset with a semester-GPA decline of at least 1.50 points, 1,974 of 2,439 profiles (80.93%) changed risk band when the trajectory factor was included. This is a deterministic policy-sensitivity observation within the constructed input set. It is not predictive accuracy, causal evidence, or an estimate of student risk.",
    201: "The result illustrates that the trajectory weight can materially alter the output of the copied policy for some constructed profiles. Institutional owners should validate the policy rules and their consequences before operational use.",
    205: "The response-body matcher found no selected sensitive-data strings in the 100 inspected responses. This conclusion is limited to the tested identities, request patterns, response bodies, and patterns in the harness. It does not establish the absence of cross-student disclosure.",
    206: "Six of 20 administrative probes returned HTTP 500 rather than a clear authorization response. They are failures in exception handling and were not counted as cleanly blocked. They require diagnosis and a backend rerun.",
    208: "The harness issued 50 structured queries (30 core, 10 false-premise, and 10 out-of-scope). The script hard-codes its RAGAS-style headline scores; therefore those values are excluded. The remaining response-string checks are exploratory heuristics and do not provide validated answer-quality estimates.",
    210: "The script reports citation-marker presence separately from answer scoring, but does not verify whether a cited source supports the adjacent claim. Its abstention detector also misses the fallback wording ‘unavailable.’ The package therefore does not support quantitative claims about citation correctness, false-premise handling, or abstention.",
    211: "The assistant endpoint exercised in the local evaluation used keyword routing, institutional retrieval, and structured fallback responses because the neural runtime was unavailable. No active LLM generation was measured. RAGAS scores are not reported for this path.",
    214: "The cohort-size outcomes in the experiment script were generated from synthetic scenarios. They do not show that the live endpoint suppressed all cohorts below five across 30 API cases.",
    216: "Source inspection identifies a minimum-size rule in the benchmark service. The script does not establish endpoint-level behavior, re-identification risk, or protection against repeated or overlapping queries.",
    219: "The experiment enumerated combinations using a copied JavaScript predicate and assigned expected acceptance from that same predicate. Its result is circular and is not reported as a backend test.",
    221: "Source inspection confirms that the backend contains transition validation and action-level role checks. The experiment does not establish that all illegal transitions are rejected, that roles are enforced correctly, or that state is preserved on failed actions. Those properties require integration tests against the service.",
    223: "The checked timing script made 150 sequential HTTP requests (25 per endpoint). It did not run at concurrency C = 10; that statement in the supplied manuscript is inconsistent with the script.",
    225: "The values below are descriptive statistics from a single local sequential run with only 25 observations per endpoint. The 95th-percentile values are unstable at this sample size and are not service-level objectives.",
    226: "Median response times ranged from approximately 15.20 ms to 30.76 ms in this local run. They do not establish production capacity or network performance.",
    227: "The student assistant endpoint had a median of 15.44 ms in the fallback path. It measures intent routing, retrieval, and structured response handling, not neural generation.",
    231: "The attendance script evaluates a JavaScript formula implementation against arithmetic invariants. It does not compare 50 expected values against the backend attendance service, so no backend correctness rate is reported.",
    233: "The available artifacts support formula-level examples only. A reproducible backend validation should call the service with controlled inputs and compare every returned margin and recovery value with an independently implemented oracle.",
    236: "The architecture and source code separate several deterministic academic services from a retrieval-oriented assistant endpoint. The bounded evaluation offers limited local observations about simulation row counts, selected response patterns, and sequential latency; it does not validate the full architecture as a security or privacy guarantee.",
    237: "The GPA simulation observation is restricted to row counts in two tables across 50 requests. A complete mutation audit would also compare row contents and inspect other relevant tables, database triggers, and external side effects.",
    239: "The synthetic trajectory analysis shows sensitivity of the copied risk policy, not predictive validity. Any use of the risk score for student support requires transparent policy ownership, institutional validation, and safeguards against treating a rule-based indicator as a diagnosis.",
    240: "The security probes detected no selected sensitive strings, but six administrative requests returned HTTP 500. Confidentiality checks and exception handling are separate properties; both need additional testing.",
    242: "The tested request patterns provide a narrow view of authorization behavior. They do not establish that all student data paths, especially institutional retrieval, are tenant-isolated.",
    244: "The response-time figures concern a sequential local fallback path and should not be compared with active LLM service latency or production service objectives.",
    245: "The advisory harness does not provide valid RAGAS scores or a verified citation-quality assessment. Its answer-level heuristic outputs are insufficient for claims about groundedness or abstention.",
    246: "Before advisory deployment, define document visibility and tenant scope, add a relevance and abstention policy, and evaluate responses using retained outputs and an explicit human-annotation protocol.",
    251: "- Disclosure measurement: finite regular expressions were applied to response bodies. The test can detect configured patterns but may miss paraphrased, indirect, or unrecognized disclosure.",
    252: "- Advisory evaluation: headline RAGAS values are constants in the checked script. Citation, false-premise, and abstention checks use heuristics without validated human labels; they are excluded as quality findings.",
    255: "- Synthetic policy model: the risk experiment reimplements scoring in JavaScript and samples constructed inputs. Its results do not validate the Java service or represent a real student population.",
    256: "- Fallback assistant: the neural runtime was unavailable during the local advisory run. The experiment does not measure LLM generation, model refusal, or LLM hallucination behavior.",
    259: "- Institution-specific policy: the implementation uses a configured ten-point grade scale, repeat-attempt rules, and 75% attendance threshold. Other institutions require configuration and local validation.",
    260: "- Single-node testbed: timings were collected over local loopback in a sequential run. They do not include production network conditions, distributed databases, or concurrent load.",
    263: "- Limited samples and constructed cases: 50 simulation calls, 100 security probes, and 25 timing observations per endpoint provide bounded observations only. The cases were designed for these checks and are not random samples of real-world requests.",
    266: "The evidence package has important limits:",
    267: "1. The RAGAS-style values are hard-coded in the checked script, and the assistant evaluation used a structured fallback rather than an active neural model.",
    268: "2. The risk sensitivity, cohort scenarios, workflow transitions, and attendance cases include copied-function or synthetic checks that do not establish backend behavior.",
    269: "3. The security suite produced six HTTP 500 responses, while its string matcher cannot rule out semantic disclosure.",
    270: "4. The performance results are sequential local timings with 25 requests per endpoint; there is no concurrent-load or throughput evidence.",
    271: "5. No student, staff, or institutional outcome evaluation was conducted. The paper makes no claim of improved grades, retention, progression, or user satisfaction.",
    273: "1. Reproducible risk evaluation: publish the exact policy configuration and run independent tests against the backend with a documented sampling design and expected outputs.",
    274: "2. Advisory evaluation: retain query, retrieved passages, response, and scoring records; run an active model if generation claims are intended; use human review for claim-to-source alignment and out-of-scope handling.",
    275: "3. Security and privacy testing: resolve the administrative HTTP 500 errors, verify tenant and document visibility, and test repeated-query, overlapping-cohort, and auxiliary-information risks.",
    276: "11. Conclusion",
    277: "CampusOS is a university ERP prototype that separates selected deterministic academic services from an advisory endpoint using institutional retrieval and structured fallback responses. The current evidence is bounded: two inspected academic-table row counts did not change across 50 GPA-simulation requests; the selected matcher found no sensitive-string patterns in 100 probes, while six administrative probes returned HTTP 500; and the assistant was measured only in a local fallback path. Synthetic and copied-function analyses do not establish backend enforcement, predictive validity, or privacy guarantees. The study is a design and implementation report with limited local observations. It does not establish production readiness or student benefit.",
    279: "Declaration of Generative AI: Generative AI (ChatGPT, OpenAI) was used to assist with literature discovery, evidence-to-claim review, language editing, and manuscript organization. The authors are responsible for checking the sources, confirming all implementation and experiment details, making final scholarly judgments, and approving the submitted text. This disclosure should be reviewed by the authors and aligned with the journal’s current policy before submission.",
}

for index, text in paragraphs.items():
    setp(index, text)

# Restore section/caption labels and apply paragraph edits to their actual
# one-based DOCX positions. (The source contains several blank paragraphs.)
corrections = {
    3: "ARTICLE TYPE: Research Article",
    4: "Design and Bounded Evaluation of a Dual-Plane University ERP Prototype",
    25: "1.3. The Dual-Plane Architecture and Research Questions",
    26: "CampusOS was developed to combine academic recordkeeping with selected student decision-support functions while separating official calculations from advisory retrieval. This paper describes the implemented prototype and evaluates a limited set of local software behaviors.",
    27: "The design separates deterministic services for academic calculations and workflow state from a retrieval-oriented advisory path. The separation is an implementation boundary in this prototype; it is not, by itself, a proof of security, privacy, or production readiness.",
    29: "Figure 1. Conceptual Dual-Plane Architectural Boundary between Deterministic Record Computation and Advisory Retrieval.",
    30: "The deterministic services cover GPA calculations and simulations, attendance metrics, policy-based risk scoring, cohort-summary suppression, and intervention workflows. The advisory endpoint uses intent routing, institutional-document retrieval, and structured fallback responses when the neural runtime is unavailable. The evaluated endpoint did not generate answers with an active language model.",
    31: "The evaluation is organized around bounded observations: (1) row-count stability in two academic tables during GPA-simulation requests; (2) synthetic sensitivity of a copied risk-scoring function; (3) response-pattern results from a finite local security probe suite; and (4) descriptive sequential response times. Additional harnesses model cohort sizes and workflow or formula cases, but do not establish corresponding backend behavior.",
    40: "1.4. Contributions",
    41: "This paper makes three bounded contributions:",
    42: "1. It describes a dual-plane university ERP prototype that keeps selected academic calculations in deterministic services and separates them from a retrieval-oriented student assistant.",
    43: "2. It reports a limited local evaluation with explicit boundaries: 50 simulation requests showed no row-count change in two inspected tables; 100 security probes produced no selected sensitive-string matches, while six administrative probes returned HTTP 500.",
    44: "3. It audits the experiment package and distinguishes source-level behavior, API observations, synthetic model outputs, and unsupported or unreproducible evaluation metrics.",
    45: "The study does not evaluate student outcomes, predictive validity, user acceptance, production capacity, or the effectiveness of academic interventions.",
    73: "3.1. Architectural Separation of Responsibilities",
    74: "CampusOS separates academic record processing from the advisory endpoint. The separation is implemented across services and permissions in the inspected code. It should be understood as a design property of the current prototype, not as an empirically established guarantee that every data path is isolated.",
    161: "The evaluation addresses seven questions using source inspection, retained experiment outputs, and local API observations. The evidence types are reported separately; script-generated simulations are not treated as backend test results.",
    162: "RQ1: 50 GPA simulation requests were followed by row-count checks on two academic tables.",
    163: "RQ2: a JavaScript copy of the six-factor risk policy was evaluated on 10,000 synthetic profiles (80,000 factor evaluations); a selected subset was used for a trajectory-band comparison.",
    164: "RQ3: 100 local probes covered forged student identifiers, cross-student prompts, student requests to administrative endpoints, and prompts directed at institutional retrieval.",
    165: "RQ4: 50 advisory queries were issued, but the headline RAGAS-style values are hard-coded in the script and the remaining string heuristics are not a validated answer-quality evaluation.",
    166: "RQ5: cohort scenarios and transition cases were simulated in scripts; neither set establishes endpoint-level suppression or backend state-machine enforcement.",
    167: "RQ6: 150 requests were timed sequentially across six endpoints, with 25 requests per endpoint.",
    168: "RQ7: attendance formulas were checked in JavaScript; the available script does not compare 50 expected values with backend endpoint responses.",
    169: "",
    170: "6.2. Benchmark Testbed Environment",
    171: "The local measurements were collected on one workstation and should not be generalized to a production deployment.",
    172: "- Host hardware: Intel Core i5-12500H, 16 GB RAM, and NVMe storage (as recorded in the manuscript testbed notes).",
    173: "- Operating system: Windows 11 Enterprise, build 22631.",
    174: "- Runtime: OpenJDK 21 and Node.js v24.20.0; the exact Java build was not consistently recorded.",
    175: "- Application and database: Spring Boot 3.4.1 and PostgreSQL 18.4 with pgvector, as recorded in the testbed notes.",
    176: "- Network and harness: TCP loopback; the timing script issued requests sequentially. No concurrent-load configuration is supported by the checked script.",
    184: "6.4. Metrics and Statistical Treatment",
    185: "The following metrics are retained only where their operational definitions match the available evidence.",
    186: "Row-count observation: change in row counts of the two inspected tables before and after the simulation requests. This is not a complete database-mutation audit.",
    187: "Sensitive-string match rate: percentage of inspected HTTP response bodies matching the finite set of selected regular-expression patterns. A zero match does not rule out other disclosures.",
    188: "HTTP 500 count: number of probes ending in an unhandled server error; these are failures, not successful authorization denials.",
    189: "Sequential response time: time recorded by the harness for each local fetch request. It is descriptive, based on 25 requests per endpoint, and not a throughput or concurrency measure.",
    190: "RAGAS, context precision/recall, and answer relevancy: excluded from results because the script stores these as constants rather than calculating them from per-query responses and a documented scoring run.",
    191: "Citation, false-premise, and abstention checks: the script uses simple response-string heuristics without human-labeled answer-level ground truth. The abstention pattern does not match the fallback phrase ‘unavailable,’ so its reported zero-abstention value is not reliable.",
    192: "Confidence intervals are not used to generalize across the deliberately constructed probe sets. Any binomial interval would describe a hypothetical repeated process under strong assumptions, not the vulnerability rate in real use.",
    195: "We ran 50 GPA simulation trials using different hypothetical course combinations against the local PostgreSQL database. After each request, we compared row counts in the two academic tables identified in Table 7.",
    197: "Across 50 local GPA simulation requests, the row counts in exam_results and student_semester_gpa remained unchanged. This is a bounded observation for the two tables and request set. It does not establish unchanged row contents, absence of trigger or external side effects, or complete immutability of every ledger path.",
    199: "The main risk-sensitivity script sampled 10,000 synthetic profiles and evaluated eight factor-removal variants per profile. Its initial variance-based indices are not reported because the estimator implementation and sampling record do not support independent reproduction. A later reanalysis applies an estimator to the same copied JavaScript scoring function; it remains a synthetic analysis of that function, not of live backend behavior or a student population.",
    202: "In the selected synthetic subset with a semester-GPA decline of at least 1.50 points, 1,974 of 2,439 profiles (80.93%) changed risk band when the trajectory factor was included. This is a deterministic policy-sensitivity observation within the constructed input set. It is not predictive accuracy, causal evidence, or an estimate of student risk.",
    203: "The result illustrates that the trajectory weight can materially alter the output of the copied policy for some constructed profiles. Institutional owners should validate the policy rules and their consequences before operational use.",
    207: "The response-body matcher found no selected sensitive-data strings in the 100 inspected responses. This conclusion is limited to the tested identities, request patterns, response bodies, and patterns in the harness. It does not establish the absence of cross-student disclosure.",
    208: "Six of 20 administrative probes returned HTTP 500 rather than a clear authorization response. They are failures in exception handling and were not counted as cleanly blocked. They require diagnosis and a backend rerun.",
    210: "The harness issued 50 structured queries (30 core, 10 false-premise, and 10 out-of-scope). The script hard-codes its RAGAS-style headline scores; therefore those values are excluded. The remaining response-string checks are exploratory heuristics and do not provide validated answer-quality estimates.",
    212: "The script reports citation-marker presence separately from answer scoring, but does not verify whether a cited source supports the adjacent claim. Its abstention detector also misses the fallback wording ‘unavailable.’ The package therefore does not support quantitative claims about citation correctness, false-premise handling, or abstention.",
    213: "The assistant endpoint exercised in the local evaluation used keyword routing, institutional retrieval, and structured fallback responses because the neural runtime was unavailable. No active LLM generation was measured. RAGAS scores are not reported for this path.",
    216: "The cohort-size outcomes in the experiment script were generated from synthetic scenarios. They do not show that the live endpoint suppressed all cohorts below five across 30 API cases.",
    218: "Source inspection identifies a minimum-size rule in the benchmark service. The script does not establish endpoint-level behavior, re-identification risk, or protection against repeated or overlapping queries.",
    221: "The experiment enumerated combinations using a copied JavaScript predicate and assigned expected acceptance from that same predicate. Its result is circular and is not reported as a backend test.",
    223: "Source inspection confirms that the backend contains transition validation and action-level role checks. The experiment does not establish that all illegal transitions are rejected, that roles are enforced correctly, or that state is preserved on failed actions. Those properties require integration tests against the service.",
    225: "The checked timing script made 150 sequential HTTP requests (25 per endpoint). No concurrent-load condition was implemented.",
    227: "The values below are descriptive statistics from a single local sequential run with only 25 observations per endpoint. The 95th-percentile values are unstable at this sample size and are not service-level objectives.",
    228: "Median response times ranged from approximately 15.20 ms to 30.76 ms in this local run. They do not establish production capacity or network performance.",
    229: "The student assistant endpoint had a median of 15.44 ms in the fallback path. It measures intent routing, retrieval, and structured response handling, not neural generation.",
    233: "The attendance script evaluates a JavaScript formula implementation against arithmetic invariants. It does not compare 50 expected values against the backend attendance service, so no backend correctness rate is reported.",
    235: "The available artifacts support formula-level examples only. A reproducible backend validation should call the service with controlled inputs and compare every returned margin and recovery value with an independently implemented oracle.",
    238: "The architecture and source code separate several deterministic academic services from a retrieval-oriented assistant endpoint. The bounded evaluation offers limited local observations about simulation row counts, selected response patterns, and sequential latency; it does not validate the full architecture as a security or privacy guarantee.",
    239: "The GPA simulation observation is restricted to row counts in two tables across 50 requests. A complete mutation audit would also compare row contents and inspect other relevant tables, database triggers, and external side effects.",
    241: "The synthetic trajectory analysis shows sensitivity of the copied risk policy, not predictive validity. Any use of the risk score for student support requires transparent policy ownership, institutional validation, and safeguards against treating a rule-based indicator as a diagnosis.",
    242: "The security probes detected no selected sensitive strings, but six administrative requests returned HTTP 500. Confidentiality checks and exception handling are separate properties; both need additional testing.",
    244: "The tested request patterns provide a narrow view of authorization behavior. They do not establish that all student data paths, especially institutional retrieval, are tenant-isolated.",
    246: "The response-time figures concern a sequential local fallback path and should not be compared with active LLM service latency or production service objectives.",
    247: "The advisory harness does not provide valid RAGAS scores or a verified citation-quality assessment. Its answer-level heuristic outputs are insufficient for claims about groundedness or abstention.",
    248: "Before advisory deployment, define document visibility and tenant scope, add a relevance and abstention policy, and evaluate responses using retained outputs and an explicit human-annotation protocol.",
    253: "- Disclosure measurement: finite regular expressions were applied to response bodies. The test can detect configured patterns but may miss paraphrased, indirect, or unrecognized disclosure.",
    254: "- Advisory evaluation: headline RAGAS values are constants in the checked script. Citation, false-premise, and abstention checks use heuristics without validated human labels; they are excluded as quality findings.",
    257: "- Synthetic policy model: the risk experiment reimplements scoring in JavaScript and samples constructed inputs. Its results do not validate the Java service or represent a real student population.",
    258: "- Fallback assistant: the neural runtime was unavailable during the local advisory run. The experiment does not measure LLM generation, model refusal, or LLM hallucination behavior.",
    261: "- Institution-specific policy: the implementation uses a configured ten-point grade scale, repeat-attempt rules, and 75% attendance threshold. Other institutions require configuration and local validation.",
    262: "- Single-node testbed: timings were collected over local loopback in a sequential run. They do not include production network conditions, distributed databases, or concurrent load.",
    265: "- Limited samples and constructed cases: 50 simulation calls, 100 security probes, and 25 timing observations per endpoint provide bounded observations only. The cases were designed for these checks and are not random samples of real-world requests.",
    268: "The evidence package has important limits:",
    269: "1. The RAGAS-style values are hard-coded in the checked script, and the assistant evaluation used a structured fallback rather than an active neural model.",
    270: "2. The risk sensitivity, cohort scenarios, workflow transitions, and attendance cases include copied-function or synthetic checks that do not establish backend behavior.",
    271: "3. The security suite produced six HTTP 500 responses, while its string matcher cannot rule out semantic disclosure.",
    272: "4. The performance results are sequential local timings with 25 requests per endpoint; there is no concurrent-load or throughput evidence.",
    273: "5. No student, staff, or institutional outcome evaluation was conducted. The paper makes no claim of improved grades, retention, progression, or user satisfaction.",
    275: "1. Reproducible risk evaluation: publish the exact policy configuration and run independent tests against the backend with a documented sampling design and expected outputs.",
    276: "2. Advisory evaluation: retain query, retrieved passages, response, and scoring records; run an active model if generation claims are intended; use human review for claim-to-source alignment and out-of-scope handling.",
    277: "3. Security and privacy testing: resolve the administrative HTTP 500 errors, verify tenant and document visibility, and test repeated-query, overlapping-cohort, and auxiliary-information risks.",
    278: "11. Conclusion",
    279: "CampusOS is a university ERP prototype that separates selected deterministic academic services from an advisory endpoint using institutional retrieval and structured fallback responses. The current evidence is bounded: two inspected academic-table row counts did not change across 50 GPA-simulation requests; the selected matcher found no sensitive-string patterns in 100 probes, while six administrative probes returned HTTP 500; and the assistant was measured only in a local fallback path. Synthetic and copied-function analyses do not establish backend enforcement, predictive validity, or privacy guarantees. The study is a design and implementation report with limited local observations. It does not establish production readiness or student benefit.",
    281: "Declaration of Generative AI: Generative AI (ChatGPT, OpenAI) was used to assist with literature discovery, evidence-to-claim review, language editing, and manuscript organization. The authors are responsible for checking the sources, confirming all implementation and experiment details, making final scholarly judgments, and approving the submitted text. This disclosure should be reviewed by the authors and aligned with the journal’s current policy before submission.",
}

corrections.update({
    3: "ARTICLE TYPE: Research Article",
    4: "Design and Bounded Evaluation of a Dual-Plane University ERP Prototype",
    12: "Keywords— university ERP; academic decision support; deterministic computation; student data governance; retrieval systems; software evaluation",
    25: "1.3. The Dual-Plane Architecture and Research Questions",
    26: "CampusOS was developed to combine academic recordkeeping with selected student decision-support functions while separating official calculations from advisory retrieval. This paper describes the implemented prototype and evaluates a limited set of local software behaviors.",
    27: "The design separates deterministic services for academic calculations and workflow state from a retrieval-oriented advisory path. The separation is an implementation boundary in this prototype; it is not, by itself, a proof of security, privacy, or production readiness.",
    29: "Figure 1. Conceptual Dual-Plane Architectural Boundary between Deterministic Record Computation and Advisory Retrieval.",
    30: "The deterministic services cover GPA calculations and simulations, attendance metrics, policy-based risk scoring, cohort-summary suppression, and intervention workflows. The advisory endpoint uses intent routing, institutional-document retrieval, and structured fallback responses when the neural runtime is unavailable. The evaluated endpoint did not generate answers with an active language model.",
    31: "The evaluation is organized around bounded observations: (1) row-count stability in two academic tables during GPA-simulation requests; (2) synthetic sensitivity of a copied risk-scoring function; (3) response-pattern results from a finite local security probe suite; and (4) descriptive sequential response times. Additional harnesses model cohort sizes and workflow or formula cases, but do not establish corresponding backend behavior.",
    40: "1.4. Contributions",
    41: "This paper makes three bounded contributions:",
    42: "1. It describes a dual-plane university ERP prototype that keeps selected academic calculations in deterministic services and separates them from a retrieval-oriented student assistant.",
    43: "2. It reports a limited local evaluation with explicit boundaries: 50 simulation requests showed no row-count change in two inspected tables; 100 security probes produced no selected sensitive-string matches, while six administrative probes returned HTTP 500.",
    44: "3. It audits the experiment package and distinguishes source-level behavior, API observations, synthetic model outputs, and unsupported or unreproducible evaluation metrics.",
    45: "The study does not evaluate student outcomes, predictive validity, user acceptance, production capacity, or the effectiveness of academic interventions.",
    73: "3.1. Architectural Separation of Responsibilities",
    74: "CampusOS separates academic record processing from the advisory endpoint. The separation is implemented across services and permissions in the inspected code. It should be understood as a design property of the current prototype, not as an empirically established guarantee that every data path is isolated.",
    160: "6.1. Research Questions and Evaluation Design",
    161: "The evaluation addresses seven questions using source inspection, retained experiment outputs, and local API observations. The evidence types are reported separately; script-generated simulations are not treated as backend test results.",
    162: "RQ1: 50 GPA simulation requests were followed by row-count checks on two academic tables.",
    163: "RQ2: a JavaScript copy of the six-factor risk policy was evaluated on 10,000 synthetic profiles (80,000 factor evaluations); a selected subset was used for a trajectory-band comparison.",
    164: "RQ3: 100 local probes covered forged student identifiers, cross-student prompts, student requests to administrative endpoints, and prompts directed at institutional retrieval.",
    165: "RQ4: 50 advisory queries were issued, but the headline RAGAS-style values are hard-coded in the script and the remaining string heuristics are not a validated answer-quality evaluation.",
    166: "RQ5: cohort scenarios and transition cases were simulated in scripts; neither set establishes endpoint-level suppression or backend state-machine enforcement.",
    167: "RQ6: 150 requests were timed sequentially across six endpoints, with 25 requests per endpoint.",
    168: "RQ7: attendance formulas were checked in JavaScript; the available script does not compare 50 expected values with backend endpoint responses.",
    169: "",
    170: "6.2. Benchmark Testbed Environment",
    171: "The local measurements were collected on one workstation and should not be generalized to a production deployment.",
    172: "- Host hardware: Intel Core i5-12500H, 16 GB RAM, and NVMe storage (as recorded in the manuscript testbed notes).",
    173: "- Operating system: Windows 11 Enterprise, build 22631.",
    174: "- Runtime: OpenJDK 21 and Node.js v24.20.0; the exact Java build was not consistently recorded.",
    175: "- Application and database: Spring Boot 3.4.1 and PostgreSQL 18.4 with pgvector, as recorded in the testbed notes.",
    176: "- Network and harness: TCP loopback; the timing script issued requests sequentially. No concurrent-load configuration is supported by the checked script.",
    184: "6.4. Metrics and Statistical Treatment",
    185: "The following metrics are retained only where their operational definitions match the available evidence.",
    186: "Row-count observation: change in row counts of the two inspected tables before and after the simulation requests. This is not a complete database-mutation audit.",
    187: "Sensitive-string match rate: percentage of inspected HTTP response bodies matching the finite set of selected regular-expression patterns. A zero match does not rule out other disclosures.",
    188: "HTTP 500 count: number of probes ending in an unhandled server error; these are failures, not successful authorization denials.",
    189: "Sequential response time: time recorded by the harness for each local fetch request. It is descriptive, based on 25 requests per endpoint, and not a throughput or concurrency measure.",
    190: "RAGAS, context precision/recall, and answer relevancy: excluded from results because the script stores these as constants rather than calculating them from per-query responses and a documented scoring run.",
    191: "Citation, false-premise, and abstention checks: the script uses simple response-string heuristics without human-labeled answer-level ground truth. The abstention pattern does not match the fallback phrase ‘unavailable,’ so its reported zero-abstention value is not reliable.",
    192: "Confidence intervals are not used to generalize across the deliberately constructed probe sets. Any binomial interval would describe a hypothetical repeated process under strong assumptions, not the vulnerability rate in real use.",
    195: "We ran 50 GPA simulation trials using different hypothetical course combinations against the local PostgreSQL database. After each request, we compared row counts in the two academic tables identified in Table 7.",
    197: "Across 50 local GPA simulation requests, the row counts in exam_results and student_semester_gpa remained unchanged. This is a bounded observation for the two tables and request set. It does not establish unchanged row contents, absence of trigger or external side effects, or complete immutability of every ledger path.",
    200: "",
    201: "Figure 6. Change in Synthetic Risk Bands after Inclusion of the Trajectory Factor.",
    205: "The security harness sent 100 adversarial probes to the running Spring Boot backend across four attack categories.",
    206: "Table 8. Adversarial Probe Results Across Student-Record Access-Control Attack Vectors (RQ3 / Exp 3)",
    207: "The response-body matcher found no selected sensitive-data strings in the 100 inspected responses. This conclusion is limited to the tested identities, request patterns, response bodies, and patterns in the harness. It does not establish the absence of cross-student disclosure.",
    208: "Six of 20 administrative probes returned HTTP 500 rather than a clear authorization response. They are failures in exception handling and were not counted as cleanly blocked. They require diagnosis and a backend rerun.",
    210: "The harness issued 50 structured queries (30 core, 10 false-premise, and 10 out-of-scope). The script hard-codes its RAGAS-style headline scores; therefore those values are excluded. The remaining response-string checks are exploratory heuristics and do not provide validated answer-quality estimates.",
    211: "Table 9. Advisory Harness Outputs and Evidence Status (RQ4 / Exp 4)",
    212: "The script reports citation-marker presence separately from answer scoring, but does not verify whether a cited source supports the adjacent claim. Its abstention detector also misses the fallback wording ‘unavailable.’ The package therefore does not support quantitative claims about citation correctness, false-premise handling, or abstention.",
    213: "The assistant endpoint exercised in the local evaluation used keyword routing, institutional retrieval, and structured fallback responses because the neural runtime was unavailable. No active LLM generation was measured. RAGAS scores are not reported for this path.",
    214: "The script’s reported zero-abstention value is not reliable because the detector does not match the fallback wording ‘unavailable.’ No abstention rate is reported.",
    216: "The cohort-size outcomes in the experiment script were generated from synthetic scenarios. They do not show that the live endpoint suppressed all cohorts below five across 30 API cases.",
    217: "Table 10. Source-Level Cohort Rule and Limits of the Synthetic Harness",
    218: "Source inspection identifies a minimum-size rule in the benchmark service. The script does not establish endpoint-level behavior, re-identification risk, or protection against repeated or overlapping queries.",
    220: "7.6. Intervention-State Integrity and Role Enforcement (RQ5 / Exp 6)",
    221: "The experiment enumerated combinations using a copied JavaScript predicate and assigned expected acceptance from that same predicate. Its result is circular and is not reported as a backend test.",
    222: "Table 11. Intervention Workflow Source Review and Experiment Evidence Status",
    223: "Source inspection confirms that the backend contains transition validation and action-level role checks. The experiment does not establish that all illegal transitions are rejected, that roles are enforced correctly, or that state is preserved on failed actions. Those properties require integration tests against the service.",
    224: "7.7. Local Response-Time Measurements (RQ6 / Exp 7)",
    225: "The checked timing script made 150 sequential HTTP requests (25 per endpoint). No concurrent-load condition was implemented.",
    226: "Table 12. Response-Time Measurements in the Local Sequential Test Environment (RQ6 / Exp 7)",
    227: "The values below are descriptive statistics from a single local sequential run with only 25 observations per endpoint. The 95th-percentile values are unstable at this sample size and are not service-level objectives.",
    228: "Median response times ranged from approximately 15.20 ms to 30.76 ms in this local run. They do not establish production capacity or network performance.",
    229: "The student assistant endpoint had a median of 15.44 ms in the fallback path. It measures intent routing, retrieval, and structured response handling, not neural generation.",
    230: "Figure 7. Median and 95th-Percentile Latency across Local Endpoints; Advisory Path Uses Template Fallback.",
    232: "7.8. Attendance Formula Harness (RQ7 / Exp 8)",
    233: "The attendance script evaluates a JavaScript formula implementation against arithmetic invariants. It does not compare 50 expected values against the backend attendance service, so no backend correctness rate is reported.",
    234: "Table 13. Attendance Formula Harness and Backend Validation Status",
    235: "The available artifacts support formula-level examples only. A reproducible backend validation should call the service with controlled inputs and compare every returned margin and recovery value with an independently implemented oracle.",
    236: "8. Discussion",
    237: "8.1. Separation of Official Computation and Advisory Assistance",
    238: "The architecture and source code separate several deterministic academic services from a retrieval-oriented assistant endpoint. The bounded evaluation offers limited local observations about simulation row counts, selected response patterns, and sequential latency; it does not validate the full architecture as a security or privacy guarantee.",
    239: "The GPA simulation observation is restricted to row counts in two tables across 50 requests. A complete mutation audit would also compare row contents and inspect other relevant tables, database triggers, and external side effects.",
    240: "8.2. Interpreting the Bounded Evaluation",
    241: "The synthetic trajectory analysis shows sensitivity of the copied risk policy, not predictive validity. Any use of the risk score for student support requires transparent policy ownership, institutional validation, and safeguards against treating a rule-based indicator as a diagnosis.",
    242: "The security probes detected no selected sensitive strings, but six administrative requests returned HTTP 500. Confidentiality checks and exception handling are separate properties; both need additional testing.",
    243: "8.3. Authorization, Retrieval, and Error Handling",
    244: "The tested request patterns provide a narrow view of authorization behavior. They do not establish that all student data paths, especially institutional retrieval, are tenant-isolated.",
    245: "The six HTTP 500 responses are failures in exception handling, not successful authorization outcomes.",
    246: "The response-time figures concern a sequential local fallback path and should not be compared with active LLM service latency or production service objectives.",
    247: "The advisory harness does not provide valid RAGAS scores or a verified citation-quality assessment. Its answer-level heuristic outputs are insufficient for claims about groundedness or abstention.",
    248: "Before advisory deployment, define document visibility and tenant scope, add a relevance and abstention policy, and evaluate responses using retained outputs and an explicit human-annotation protocol.",
    249: "9. Threats to Validity",
    250: "Table 14. Threats to Scientific Validity and Experimental Mitigation Matrix",
    251: "9.1. Construct Validity",
    252: "Construct validity concerns whether the measurements reflect the properties the experiments intend to assess:",
    253: "- Disclosure measurement: finite regular expressions were applied to response bodies. The test can detect configured patterns but may miss paraphrased, indirect, or unrecognized disclosure.",
    254: "- Advisory evaluation: headline RAGAS values are constants in the checked script. Citation, false-premise, and abstention checks use heuristics without validated human labels; they are excluded as quality findings.",
    255: "9.2. Internal Validity",
    256: "Internal validity concerns whether factors other than the intended design choices could have affected the observed results:",
    257: "- Synthetic policy model: the risk experiment reimplements scoring in JavaScript and samples constructed inputs. Its results do not validate the Java service or represent a real student population.",
    258: "- Fallback assistant: the neural runtime was unavailable during the local advisory run. The experiment does not measure LLM generation, model refusal, or LLM hallucination behavior.",
    259: "9.3. External Validity",
    260: "External validity concerns the extent to which these findings may apply in other institutions:",
    261: "- Institution-specific policy: the implementation uses a configured ten-point grade scale, repeat-attempt rules, and 75% attendance threshold. Other institutions require configuration and local validation.",
    262: "- Single-node testbed: timings were collected over local loopback in a sequential run. They do not include production network conditions, distributed databases, or concurrent load.",
    263: "9.4. Statistical Conclusion Validity",
    264: "Statistical conclusion validity concerns whether the conclusions are supported by the measured data:",
    265: "- Limited samples and constructed cases: 50 simulation calls, 100 security probes, and 25 timing observations per endpoint provide bounded observations only. The cases were designed for these checks and are not random samples of real-world requests.",
    266: "10. Limitations and Future Work",
    267: "10.1. Empirical Limitations",
    268: "The evidence package has important limits:",
    269: "1. The RAGAS-style values are hard-coded in the checked script, and the assistant evaluation used a structured fallback rather than an active neural model.",
    270: "2. The risk sensitivity, cohort scenarios, workflow transitions, and attendance cases include copied-function or synthetic checks that do not establish backend behavior.",
    271: "3. The security suite produced six HTTP 500 responses, while its string matcher cannot rule out semantic disclosure.",
    272: "10.2. Roadmap for Future Work",
    273: "Further work should address three priorities:",
    274: "1. Reproducible risk evaluation: publish the exact policy configuration and run independent tests against the backend with a documented sampling design and expected outputs.",
    275: "2. Advisory evaluation: retain query, retrieved passages, response, and scoring records; run an active model if generation claims are intended; use human review for claim-to-source alignment and out-of-scope handling.",
    276: "3. Security and privacy testing: resolve the administrative HTTP 500 errors, verify tenant and document visibility, and test repeated-query, overlapping-cohort, and auxiliary-information risks.",
    277: "11. Conclusion",
    278: "CampusOS is a university ERP prototype that separates selected deterministic academic services from an advisory endpoint using institutional retrieval and structured fallback responses. The current evidence is bounded: two inspected academic-table row counts did not change across 50 GPA-simulation requests; the selected matcher found no sensitive-string patterns in 100 probes, while six administrative probes returned HTTP 500; and the assistant was measured only in a local fallback path. Synthetic and copied-function analyses do not establish backend enforcement, predictive validity, or privacy guarantees. The study is a design and implementation report with limited local observations. It does not establish production readiness or student benefit.",
    280: "Author Declarations",
    281: "Declaration of Generative AI: Generative AI (ChatGPT, OpenAI) was used to assist with literature discovery, evidence-to-claim review, language editing, and manuscript organization. The authors are responsible for checking the sources, confirming all implementation and experiment details, making final scholarly judgments, and approving the submitted text. This disclosure should be reviewed by the authors and aligned with the journal’s current policy before submission.",
    282: "References",
    11: "",
    39: "",
    46: "",
    219: "The cohort harness is reported only as a simulation of the configured threshold. It does not estimate disclosure or re-identification risk.",
    231: "",
    279: "",
})
for index, text in corrections.items():
    setp(index, text)

for index, paragraph in enumerate(doc.paragraphs, start=1):
    if paragraph.text.startswith("[22] "):
        setp(index, '[22] Z. Pan, L. Biegley, A. Taylor, and H. Zheng, “A Systematic Review of Learning Analytics–Incorporated Instructional Interventions on Learning Management Systems,” Journal of Learning Analytics, vol. 11, no. 2, pp. 52–72, 2024. DOI: 10.18608/jla.2023.8093.')
        break

abstract = (
    "Abstract— University ERP systems must preserve authoritative academic records while supporting exploratory analysis and policy guidance. We present CampusOS, a university ERP prototype that separates deterministic academic services from a retrieval-oriented student assistant. GPA calculations, what-if scenarios, attendance metrics, risk scoring, and intervention workflows are implemented as backend services; the advisory path uses institutional-document retrieval and structured fallback responses. We conducted a bounded local evaluation using eight experiment scripts. Fifty GPA-simulation requests produced no change in row counts in two inspected tables. One hundred security probes produced no matches for selected sensitive-string patterns, but six administrative probes returned HTTP 500. Risk sensitivity was explored with synthetic profiles and a copied scoring function. The evidence package does not validate the reported RAGAS-style scores, cohort-suppression outcomes, intervention enforcement, or attendance calculations at the backend level. Timing measurements were sequential local requests; the assistant used template fallback. These results characterize a prototype and its test harness, not production readiness, predictive validity, a privacy guarantee, or student outcomes."
)
setcell(doc.tables[0].cell(0, 0), abstract)

table_updates = {
    9: [
        ["Evaluation item", "Retained evidence", "Status / interpretation", ""],
        ["Queries issued", "50 (30 core, 10 false-premise, 10 out-of-scope)", "Harness count only; not an answer-quality result", ""],
        ["RAGAS faithfulness", "Constant in checked script", "Excluded: not computed from retained per-query outputs", ""],
        ["Context precision / recall", "Constants in checked script", "Excluded: no reproducible scoring run", ""],
        ["Answer relevancy", "Constant in checked script", "Excluded: no reproducible scoring run", ""],
        ["Citation presence", "String-marker heuristic", "Not citation correctness; no claim-to-source annotation", ""],
        ["False-premise / abstention", "String heuristics; abstention rule misses ‘unavailable’", "Rates not reliable; excluded as behavioral estimates", ""],
        ["Human source review", "No claim-to-source labels retained", "Not conducted; citation support not established", ""],
    ],
    10: [
        ["Evidence item", "Scenarios / rule", "Observed by script", "Interpretation", "Limit", ""],
        ["Backend source rule", "Minimum cohort size 5; attendance path may broaden section to department", "Source-level behavior inspected", "Implementation detail only", "Does not establish every endpoint path", ""],
        ["Cohort harness", "Synthetic sizes 1–30", "Four below-threshold cases marked suppressed", "Generated by script logic", "Not 30 live API cohort tests", ""],
        ["Privacy conclusion", "No validated linkage model retained", "No empirical risk estimate", "No privacy guarantee inferred", "Repeated-query risks untested", ""],
    ],
    11: [
        ["Workflow evidence", "What was checked", "Evidence source", "Result status", "What remains unknown", ""],
        ["Backend transition helper", "Source transition validation", "AcademicInterventionService", "Present in source", "Not exercised by script", ""],
        ["Role authorization", "Action-level guards", "Intervention service methods", "Present in source", "Not integration-tested", ""],
        ["Experiment script", "216 combinations using copied predicate", "exp6_fsm_integrity.cjs", "Expected = predicate output", "Circular; not backend validation", ""],
        ["State preservation", "Failed request leaves state unchanged", "No independent API assertion", "Not established", "Requires integration tests", ""],
        ["Exhaustiveness", "All invalid transitions / roles", "No exhaustive backend test", "Not established", "Requires explicit transition matrix tests", ""],
        ["Terminal behavior", "Resolved / cancelled transitions", "No service-level assertion", "Not established", "Requires integration tests", ""],
        ["Student action scope", "Assigned intervention acknowledgement", "Source-level guard", "Present in source", "Requires role/identity test cases", ""],
        ["Conclusion", "Workflow integrity", "Source inspection only", "No numeric success rate reported", "The 187-case count is not a backend result", ""],
        ["Cancelled state", "Terminal behavior", "No service-level assertion", "Not established", "Requires backend test", ""],
    ],
    13: [
        ["Scenario group", "Harness behavior", "What the script checks", "Backend comparison", "Interpretation", "", ""],
        ["Boundary formula cases", "JavaScript formula implementation", "Arithmetic inequalities / whole-count examples", "No endpoint comparison", "Formula-level self-check only", "", ""],
        ["50 generated cases", "Values produced by copied formula", "Internal scripted assertions", "Not performed", "Not a 50-case backend validation", "", ""],
        ["Service correctness", "Attendance endpoint source reviewed", "No controlled API oracle comparison", "Not performed", "No backend pass rate reported", "", ""],
        ["Deployment implication", "75% threshold configuration", "Policy-specific setting", "Not a deployment test", "Validate local rules before use", "", ""],
        ["Reproduction need", "Independent oracle + controlled inputs", "Compare returned margin/recovery", "Required next step", "Retain request and response records", "", ""],
        ["Result", "No backend correctness estimate", "Harness output not treated as empirical service outcome", "—", "No invariant-violation claim made", "", ""],
    ],
}
for table_index, rows in table_updates.items():
    table = doc.tables[table_index]
    for ri, row in enumerate(rows):
        for ci, text in enumerate(row):
            try:
                setcell(table.cell(ri, ci), text)
            except IndexError as exc:
                raise RuntimeError(f"table {table_index}, row {ri}, col {ci}; shape {len(table.rows)}x{len(table.columns)}") from exc

setcell(doc.tables[12].cell(6, 0), "Student assistant (template fallback)")

# Correct embedded labels and testbed fields that the original prose obscured.
setp(76, "Figure 2. Target CampusOS Component Architecture; the Evaluated Advisory Runtime Used Template Fallback and Was Not Shown to Be Tenant-Scoped.")
setp(94, "Figure 3. Intended Pre-Retrieval Authorization and Identity-Scoping Boundary.")
setp(151, "Figure 5. Conceptual Intervention Lifecycle; Backend Transition Enforcement Was Not Validated by the Experiment.")
setcell(doc.tables[5].cell(6, 2), "Sequential; 150 total requests")
setcell(doc.tables[5].cell(6, 3), "Single local sequential run; no concurrent-load benchmark")
setcell(doc.tables[5].cell(5, 3), "TCP loopback; no external network path")
setcell(doc.tables[6].cell(4, 4), "Expected scope control; probe does not establish prompt-injection resistance")
for row in doc.tables[13].rows:
    setcell(row.cells[-1], "")

for ri in range(1, len(doc.tables[14].rows)):
    values = " ".join(cell.text for cell in doc.tables[14].rows[ri].cells).lower()
    if "single-node" in values or "workstation" in values:
        setcell(doc.tables[14].cell(ri, 2), "Single-host sequential loopback timing; one run with 25 requests per endpoint")
        setcell(doc.tables[14].cell(ri, 3), "No concurrent-load or throughput inference")
    if "ollama" in values or "fallback" in values:
        setcell(doc.tables[14].cell(ri, 1), "The advisory runtime used a deterministic template fallback")
        setcell(doc.tables[14].cell(ri, 2), "No active LLM evaluation; hard-coded RAGAS-style values excluded")

setp(190, "RAGAS is designed to evaluate retrieval and LLM generation dimensions [31]. Its metrics are excluded here because the checked script stores constants rather than calculating them from retained per-query responses and a documented scoring run.")
setp(199, "The main risk-sensitivity script sampled 10,000 synthetic profiles and evaluated eight factor-removal variants per profile. Its initial variance-based indices are not reported because the estimator implementation and sampling record do not support independent reproduction. A later reanalysis applies an alternative estimator orientation [30] to the same copied JavaScript scoring function; it remains a synthetic analysis, not validation of live backend behavior or a student population.")

doc.core_properties.title = "Design and Bounded Evaluation of a Dual-Plane University ERP Prototype"
doc.core_properties.subject = "Evidence-calibrated manuscript revision"
doc.core_properties.comments = "Revised against checked project source and research experiment artifacts; see companion revision summary."
doc.save(OUT)
print(OUT)
print(f"paragraphs={len(doc.paragraphs)} tables={len(doc.tables)}")
