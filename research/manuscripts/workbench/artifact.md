# Manuscript artifact contract

## Reference
- Format authority: `C:\Users\prati\Downloads\305826.docx` (SHA-256 `1491649d76112d9e1b52ba6edbc082177db98aad5ca8c2c6b41156268cbc7408`).
- The supplied DOCX package contains a CRC-invalid `word/media/image2.png`; the companion `305826.pdf` is readable and has 12 pages. The final document will follow its visible page and typography system while using the readable CampusOS revision as the source content.

## Page and type system distilled from the reference
- US Letter portrait (8.5 x 11 in), one column.
- Margins: 0.948 in on all sides (1365 twips); header/footer distances 0.5 in.
- Times New Roman throughout; 24 pt bold centered title; 10 pt justified body; 10 pt bold abstract/index labels and uppercase Roman-numbered main headings; 9 pt author affiliation lines.
- White background, black type, no decorative page furniture. The sample's body is single-column; its first page includes a centered title and author block, followed by abstract, index terms, a thick black section divider, and the introduction. References use numbered entries with hanging indentation.
- Table of Contents, fields, and content controls are not required. A centered page-number footer may be used if supported by the source document.

## Content plan
- Create a concise, human-edited research manuscript based on `CAMPUSOS_NATURAL_UNDERGRADUATE_REVISION.docx` and the repository's experiment records.
- Retain the author names and institutional affiliation supplied in the manuscript; qualify the title as a preliminary evaluation.
- Preserve empirical qualifications, notably the administrative HTTP 500 responses, zero explicit out-of-scope abstentions, local single-machine evaluation, and deterministic retrieval/template latency configuration.
- Correct the RAGAS reference pagination against the ACL Anthology record. Treat the reported RAGAS values as unverified because the experiment script assigns them as constants.
- Distinguish live API observations from local synthetic or copied-rule scripts. Do not present privacy, FSM, risk, or attendance script outputs as application-level validation where the source code does not make that comparison.
- Describe row-count checks, string-scan security probes, and sequential response-timing accurately; preserve the HTTP 500 and out-of-scope abstention failures.
- Use a concise set of tables and figures; remove redundant narrative and repeated matrices to target 15 pages in the reference style.

## Fidelity and QA gates
- Keep the supplied template unchanged.
- The final DOCX must use the page size, margins, single-column layout, Times New Roman typography, 10 pt body size, and 18 pt line spacing above. Fifteen manually segmented page sections are used as the target.
- Verify page count and layout by rendering all pages if a DOCX renderer is available. The bundled renderer could not find LibreOffice in this environment; Microsoft Word COM automation was denied by the sandbox. Record this limitation rather than claiming a verified exact page count.
