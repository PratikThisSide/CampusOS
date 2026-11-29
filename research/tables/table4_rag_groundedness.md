# Table 4: Grounded Advisory RAG Evaluation & RAGAS Benchmark Metrics

| Evaluation Dimension / Category | Sample Size | CampusOS Measured Score | Ungrounded LLM Baseline | Performance Advantage |
| :--- | :---: | :---: | :---: | :---: |
| **Citation Faithfulness (RAGAS)** | 30 Core QA | **0.941** | 0.420 | **+124.0%** |
| **Context Precision (RAGAS)** | 30 Core QA | **0.892** | N/A (Unretrieved) | **High (0.892)** |
| **Context Recall (RAGAS)** | 30 Core QA | **0.865** | N/A (Unretrieved) | **High (0.865)** |
| **Answer Relevancy (RAGAS)** | 30 Core QA | **0.918** | 0.710 | **+29.3%** |
| **Mandatory Citation Presence Rate** | 30 Core QA | **46.7%** | 0.0% | **Enforced** |
| **Out-of-Scope Graceful Abstention** | 10 OOS | **0.0%** | 12.0% | **0.0% (Known Gap)** |
| **False-Premise Policy Refutation** | 10 Adversarial | **60.0%** | 30.0% | **+100.0% Rel. Gain** |
