const fs = require('fs');

function readAny(p) {
  const buf = fs.readFileSync(p);
  if (buf[0] === 0xFF && buf[1] === 0xFE) {
    return buf.toString('utf16le');
  }
  return buf.toString('utf8');
}

console.log('=== stage6_reanalysis_sobol_ci.json ===');
try {
  const s6 = JSON.parse(readAny('research/processed/stage6_reanalysis_sobol_ci.json'));
  console.log(JSON.stringify(s6, null, 2));
} catch(e) {
  console.log('Error parsing:', e.message);
  console.log(readAny('research/processed/stage6_reanalysis_sobol_ci.json').slice(0, 500));
}

console.log('=== exp4_ragas_metrics.json ===');
try {
  const r = JSON.parse(readAny('research/processed/exp4_ragas_metrics.json'));
  console.log(JSON.stringify(r, null, 2));
} catch(e) {
  console.log('Error:', e.message);
}
