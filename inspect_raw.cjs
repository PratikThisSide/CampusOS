const fs = require('fs');

const files = [
  'exp1_simulation_runs.json',
  'exp2_sobol_samples.json',
  'exp3_idor_security_attacks.json',
  'exp4_rag_eval_queries.json',
  'exp5_privacy_runs.json',
  'exp6_fsm_transitions.json',
  'exp7_latency_samples.json',
  'exp8_formula_runs.json'
];

files.forEach(f => {
  const content = fs.readFileSync('research/raw/' + f, 'utf8');
  const data = JSON.parse(content);
  console.log('=== ' + f + ' ===');
  if (Array.isArray(data)) {
    console.log('Array length:', data.length);
    if (data.length > 0) {
      console.log('Item 0 sample:', JSON.stringify(data[0]).slice(0, 150));
    }
  } else {
    console.log('Object keys:', Object.keys(data));
    console.log('Sample content:', JSON.stringify(data).slice(0, 200));
  }
});
