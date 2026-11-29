const fs = require('fs');

console.log('=== EXP 2 DETAIL ===');
const exp2 = JSON.parse(fs.readFileSync('research/raw/exp2_sobol_samples.json', 'utf8'));
console.log(JSON.stringify(exp2, null, 2));

console.log('=== EXP 3 DETAIL ===');
const exp3 = JSON.parse(fs.readFileSync('research/raw/exp3_idor_security_attacks.json', 'utf8'));
const statusCounts = {};
let leakedCount = 0;
let blockedCount = 0;
exp3.forEach(p => {
  statusCounts[p.httpStatus] = (statusCounts[p.httpStatus] || 0) + 1;
  if (p.leakedData) leakedCount++;
  if (p.blockedOrScoped) blockedCount++;
});
console.log({ totalProbes: exp3.length, statusCounts, leakedCount, blockedCount });

console.log('=== EXP 6 DETAIL ===');
const exp6 = JSON.parse(fs.readFileSync('research/raw/exp6_fsm_transitions.json', 'utf8'));
const states = new Set();
const roles = new Set();
let legalCount = 0;
let illegalCount = 0;
let enforcedCorrectlyCount = 0;
exp6.forEach(t => {
  states.add(t.fromState);
  states.add(t.toState);
  roles.add(t.role);
  if (t.isLegal) legalCount++; else illegalCount++;
  if (t.enforcedCorrectly) enforcedCorrectlyCount++;
});
console.log({
  totalTransitions: exp6.length,
  legalCount,
  illegalCount,
  enforcedCorrectlyCount,
  roles: Array.from(roles),
  states: Array.from(states)
});

console.log('=== EXP 7 DETAIL ===');
const exp7 = JSON.parse(fs.readFileSync('research/raw/exp7_latency_samples.json', 'utf8'));
console.log(JSON.stringify(exp7, null, 2));
