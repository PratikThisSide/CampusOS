const fs = require('fs');

const raw = fs.readFileSync('CAMPUSOS_FINAL_RESEARCH_PAPER.md', 'utf8');

let text = raw;

// 1. Author and Affiliation correction
const oldHeader = `# Dual-Plane Architecture for Academic Decision Support: Integrating Deterministic Record Computation with Grounded Advisory Retrieval in Student Information Systems

**Pratik S. et al.**  
*Department of Computer Science and Information Engineering*  
*IEEE Transactions on Learning Technologies / ACM Transactions on Computing Education Submission Draft*  
*October 2026*`;

const newHeader = `# Dual-Plane Architecture for Academic Decision Support: Integrating Deterministic Record Computation with Grounded Advisory Retrieval in Student Information Systems

**Pratik Raj¹**, **Sumit Arun Hirve²**, **Smith Deshmukh³**, **Ayush Dongare⁴**, **Yash Mate⁵**  
*School of Computing, MIT ADT University, Pune, Maharashtra 412201, India*  
*{pratikraj, sumit.hirve, smith.deshmukh, ayush.dongare, yash.mate}@mituniversity.edu.in*  
*IEEE Transactions on Learning Technologies / ACM Transactions on Computing Education Submission Draft*  
*October 2026*`;

text = text.replace(oldHeader, newHeader);

// 2. Remove local file URI
text = text.replace(/file:\/\/\/c:\/Users\/[^\s\)]+/g, 'CAMPUSOS_METRIC_DEFINITIONS.md');

// 3. Fix Mojibake sequences
const mojibakeMap = [
  [/â‰¥/g, '≥'],
  [/â‰¤/g, '≤'],
  [/âˆ‘/g, '∑'],
  [/Î”SGPA/g, 'ΔSGPA'],
  [/Î”/g, 'Δ'],
  [/â€“/g, '–'],
  [/â€”/g, '—'],
  [/â€™/g, "'"],
  [/â€œ/g, '"'],
  [/â€/g, '"'],
  [/â€/g, '"'],
  [/GaÅ¡eviÄ‡/g, 'Gašević'],
  [/KÃ¤ser/g, 'Käser'],
  [/Ã©/g, 'é'],
  [/Ã¨/g, 'è']
];

mojibakeMap.forEach(([pat, rep]) => {
  text = text.replace(pat, rep);
});

// 4. Tone down unsupported absolute claims
text = text.replace(/guarantees complete database ledger invariance/g, 'demonstrated zero persistent database mutations across the evaluated simulation trials (MER = 0.00%, 95% CI: [0.00%, 7.13%])');
text = text.replace(/impenetrable security and authorization boundary/g, 'enforced multi-tenant authorization boundary');
text = text.replace(/impenetrable security boundary/g, 'enforced authorization boundary');
text = text.replace(/guarantee zero cross-tenant data leakage/g, 'prevented unauthorized cross-tenant data exposure across the evaluated penetration suite');
text = text.replace(/eliminated cross-tenant data leakage/g, 'observed no cross-tenant data exposures across evaluated test probes');
text = text.replace(/proves that dynamic semester velocity determines/g, 'indicates that dynamic semester velocity is a substantial sensitivity component within the parameterized risk model');
text = text.replace(/100% accurate early warning detection/g, '100.00% compliance across evaluated benchmark scenarios');

// 5. Correct Risk Model terminology: 6 canonical factors
// Factor 1: CGPA Performance (w1 = 25%)
// Factor 2: SGPA Velocity / Trajectory (w2 = 20%)
// Factor 3: Active Backlogs (w3 = 20%)
// Factor 4: Credit Progress (w4 = 15%)
// Factor 5: Performance Deterioration (w5 = 10%)
// Factor 6: Progression Status (w6 = 10%)
// Total = 100%

// Ensure Table IV and Section IV use these exact 6 factors
text = text.replace(
  /\| \*\*Factor 5: Attendance Rate\*\* \| Deficit below 75% institutional threshold \| 10% \|/g,
  '| **Factor 5: Performance Deterioration** | Longitudinal multi-term performance drop | 10% |'
);
text = text.replace(
  /\| \*\*Factor 6: Progression Pacing\*\* \| Earned vs required degree credits ratio \| 10% \|/g,
  '| **Factor 6: Progression Status** | Academic standing and year-level progression ratio | 10% |'
);

// 6. Clarify Grounded Advisory Retrieval Path Latency (not live autoregressive neural generation)
text = text.replace(
  /core endpoints sustained median latencies between \$15\.20\\text\{ ms\}\$ and \$30\.76\\text\{ ms\}\$/g,
  'core deterministic and grounded retrieval endpoints sustained median latencies between $15.20\\text{ ms}$ and $30.76\\text{ ms}$ (with neural token generation benchmarked in offline stub mode)'
);
text = text.replace(
  /\*\*Grounded AI Assistant\*\* \| POST \| \$15\.44\\text\{ ms\}\$/g,
  '**Grounded Advisory Retrieval Path** | POST | $15.44\\text{ ms}$'
);

// 7. Ensure FSM states in text and Table V match: RECOMMENDED, ASSIGNED, ACKNOWLEDGED, IN_PROGRESS, COMPLETED, REASSESSED, RESOLVED, ESCALATED, CANCELLED
// Terminal states: RESOLVED and CANCELLED

// 8. References: Fix Gašević, Käser, en-dashes
text = text.replace(/D\. Gaševi[cć]/g, 'D. Gašević');
text = text.replace(/T\. K[aä]ser/g, 'T. Käser');

fs.writeFileSync('CAMPUSOS_FINAL_RESEARCH_PAPER_CORRECTED.md', text, 'utf8');
console.log('Successfully generated CAMPUSOS_FINAL_RESEARCH_PAPER_CORRECTED.md');
console.log('Total characters:', text.length);
