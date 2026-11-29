// Stage 6 re-analysis (NOT a new experiment): recompute Sobol indices of the SAME
// rule-based risk function and SAME input domains/seed used by research/scripts/exp2_risk_sensitivity_sobol.cjs,
// using (a) correctly oriented Saltelli 2010 / Jansen 1999 estimators and (b) closed-form variance decomposition
// (the score is additive, so S_i = Var(component_i) / Var(Y) exactly under independent inputs).
const W = [25, 20, 20, 15, 10, 10];
function comps(cgpa, d, b, cr, p, det) {
  const c1 = cgpa < 5 ? 25 : cgpa < 6.5 ? Math.round(25 * ((6.5 - cgpa) / 1.5) * 100) / 100 : 0;
  const c2 = d <= -1.5 ? 20 : d <= -0.75 ? 10 : d < 0 ? 5 : 0;
  const c3 = b >= 3 ? 20 : b === 2 ? 14 : b >= 1 ? 8 : 0;
  const c4 = cr < 0.75 ? 15 : cr < 0.9 ? 7.5 : 0;
  const c5 = p === 3 ? 10 : p === 2 ? 7 : p === 1 ? 3 : 0;
  const c6 = det === 2 ? 10 : det === 1 ? 6 : 0;
  return [c1, c2, c3, c4, c5, c6];
}
const score = x => Math.min(100, Math.max(0, Math.round(comps(...x).reduce((a, b) => a + b, 0) * 100) / 100));
const tier = s => s <= 24.99 ? 0 : s <= 49.99 ? 1 : s <= 74.99 ? 2 : 3;
function mulberry32(a) { return function () { var t = a += 0x6D2B79F5; t = Math.imul(t ^ (t >>> 15), t | 1); t ^= t + Math.imul(t ^ (t >>> 7), t | 61); return ((t ^ (t >>> 14)) >>> 0) / 4294967296; }; }
const rng = mulberry32(1048576);
const N = 10000, k = 6;
const sp = () => [2 + rng() * 8, -3 + rng() * 6, Math.floor(rng() * 7), 0.4 + rng() * 0.8, Math.floor(rng() * 4), Math.floor(rng() * 3)];
const A = [], B = [];
for (let i = 0; i < N; i++) { A.push(sp()); B.push(sp()); }
const yA = A.map(score), yB = B.map(score);
const all = [...yA, ...yB];
const mu = all.reduce((a, b) => a + b, 0) / all.length;
const V = all.reduce((a, b) => a + (b - mu) ** 2, 0) / (all.length - 1);
const names = ['CGPA_PERFORMANCE', 'SGPA_TRAJECTORY', 'ACTIVE_BACKLOGS', 'CREDIT_PROGRESS', 'PROGRESSION_STATUS', 'PERFORMANCE_DETERIORATION'];
const out = [];
for (let f = 0; f < k; f++) {
  let s1 = 0, st = 0, buggyS = 0, buggyST = 0;
  for (let i = 0; i < N; i++) {
    const ABf = [...A[i]]; ABf[f] = B[i][f]; // A with column f from B (correct Saltelli A_B^(f))
    const y = score(ABf);
    s1 += yB[i] * (y - yA[i]);           // Saltelli 2010 first order
    st += (yA[i] - y) ** 2;               // Jansen total order
    const Cf = [...B[i]]; Cf[f] = A[i][f]; // Stage-4 construction (B with column f from A)
    const yc = score(Cf);
    buggyS += yB[i] * (yc - yA[i]);
    buggyST += (yA[i] - yc) ** 2;
  }
  out.push({ factor: names[f], weight: W[f], S1: +(s1 / N / V).toFixed(4), ST: +(st / (2 * N) / V).toFixed(4), stage4_S_unclamped: +(buggyS / N / V).toFixed(4), stage4_ST_unclamped: +(buggyST / (2 * N) / V).toFixed(4) });
}
// Closed form: Monte Carlo over a large independent sample of each component (inputs independent, model additive).
const big = mulberry32(7);
const M = 2000000;
const sums = Array(6).fill(0), sq = Array(6).fill(0);
for (let i = 0; i < M; i++) {
  const x = [2 + big() * 8, -3 + big() * 6, Math.floor(big() * 7), 0.4 + big() * 0.8, Math.floor(big() * 4), Math.floor(big() * 3)];
  const c = comps(...x);
  for (let j = 0; j < 6; j++) { sums[j] += c[j]; sq[j] += c[j] * c[j]; }
}
const compVar = sums.map((s, j) => sq[j] / M - (s / M) ** 2);
const totV = compVar.reduce((a, b) => a + b, 0);
out.forEach((o, j) => { o.analyticS = +(compVar[j] / totV).toFixed(4); o.componentVar = +compVar[j].toFixed(2); });
// Trajectory flip (replicates Stage 4 definition) + Wilson CI
let n = 0, x = 0;
for (let i = 0; i < N; i++) { if (A[i][1] <= -1.5) { n++; const c = [...A[i]]; c[1] = 0; if (tier(score(A[i])) !== tier(score(c))) x++; } }
const z = 1.959964, p = x / n;
const den = 1 + z * z / n, cen = (p + z * z / (2 * n)) / den, hw = z * Math.sqrt(p * (1 - p) / n + z * z / (4 * n * n)) / den;
// Clopper-Pearson for zero events
const cp0 = (nn, conf2sided) => 1 - Math.pow((1 - conf2sided) / 2, 1 / nn);
const cp0one = nn => 1 - Math.pow(0.05, 1 / nn);
console.log(JSON.stringify({
  N, meanY: +mu.toFixed(2), varY: +V.toFixed(2), analyticTotalVar: +totV.toFixed(2),
  sumS1: +out.reduce((a, o) => a + o.S1, 0).toFixed(4), sumAnalytic: +out.reduce((a, o) => a + o.analyticS, 0).toFixed(4),
  indices: out.sort((a, b) => b.analyticS - a.analyticS),
  trajectoryFlip: { n, x, rate: +(100 * p).toFixed(2), wilson95: [+(100 * (cen - hw)).toFixed(2), +(100 * (cen + hw)).toFixed(2)] },
  zeroEventUpperBounds: {
    n100_two_sided95: +(100 * cp0(100, 0.95)).toFixed(2), n100_one_sided95: +(100 * cp0one(100)).toFixed(2),
    n80_nonAdmin_two_sided95: +(100 * cp0(80, 0.95)).toFixed(2), n50_two_sided95: +(100 * cp0(50, 0.95)).toFixed(2)
  },
  ruleOf3_n50: +(300 / 50).toFixed(2)
}, null, 1));
