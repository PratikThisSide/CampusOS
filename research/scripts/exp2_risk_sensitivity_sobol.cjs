const fs = require('fs');
const path = require('path');

// Authoritative formula from AcademicRiskAssessmentService.java & RiskPolicy.java
function evaluateStudentRiskScore(cgpa, deltaSgpa, backlogs, creditRatio, progressionCode, detCode) {
  // Policy weights
  const W_CGPA = 25.0;
  const W_SGPA_TRAJ = 20.0;
  const W_BACKLOG = 20.0;
  const W_CREDIT = 15.0;
  const W_PROG = 10.0;
  const W_DET = 10.0;

  // 1. CGPA Factor
  let ptsCgpa = 0.0;
  if (cgpa < 5.0) {
    ptsCgpa = W_CGPA;
  } else if (cgpa < 6.5) {
    const range = 6.5 - 5.0; // 1.5
    const shortfall = 6.5 - cgpa;
    ptsCgpa = Math.round((W_CGPA * (shortfall / range)) * 100) / 100;
  } else {
    ptsCgpa = 0.0;
  }

  // 2. SGPA Trajectory Factor (delta = latest - previous)
  let ptsTraj = 0.0;
  if (deltaSgpa <= -1.5) {
    ptsTraj = W_SGPA_TRAJ; // 20.0
  } else if (deltaSgpa <= -0.75) {
    ptsTraj = Math.round(W_SGPA_TRAJ * 0.5 * 100) / 100; // 10.0
  } else if (deltaSgpa < 0.0) {
    ptsTraj = Math.round(W_SGPA_TRAJ * 0.25 * 100) / 100; // 5.0
  } else {
    ptsTraj = 0.0;
  }

  // 3. Backlog Factor
  let ptsBacklog = 0.0;
  if (backlogs >= 3) {
    ptsBacklog = W_BACKLOG; // 20.0
  } else if (backlogs === 2) {
    ptsBacklog = Math.round(W_BACKLOG * 0.7 * 100) / 100; // 14.0
  } else if (backlogs >= 1) {
    ptsBacklog = Math.round(W_BACKLOG * 0.4 * 100) / 100; // 8.0
  } else {
    ptsBacklog = 0.0;
  }

  // 4. Credit Progress Factor (ratio = earned / required)
  let ptsCredit = 0.0;
  if (creditRatio < 0.75) {
    ptsCredit = W_CREDIT; // 15.0
  } else if (creditRatio < 0.90) {
    ptsCredit = Math.round(W_CREDIT * 0.5 * 100) / 100; // 7.5
  } else {
    ptsCredit = 0.0;
  }

  // 5. Progression Status (0=ELIGIBLE, 1=CONDITIONALLY_ELIGIBLE, 2=AT_RISK, 3=NOT_ELIGIBLE)
  let ptsProg = 0.0;
  if (progressionCode === 3) ptsProg = W_PROG; // 10.0
  else if (progressionCode === 2) ptsProg = Math.round(W_PROG * 0.7 * 100) / 100; // 7.0
  else if (progressionCode === 1) ptsProg = Math.round(W_PROG * 0.3 * 100) / 100; // 3.0
  else ptsProg = 0.0;

  // 6. Deterioration Factor (0=None, 1=BaselineDrop, 2=ConsecutiveDrops)
  let ptsDet = 0.0;
  if (detCode === 2) ptsDet = W_DET; // 10.0
  else if (detCode === 1) ptsDet = Math.round(W_DET * 0.6 * 100) / 100; // 6.0
  else ptsDet = 0.0;

  const rawTotal = ptsCgpa + ptsTraj + ptsBacklog + ptsCredit + ptsProg + ptsDet;
  const finalScore = Math.min(100.0, Math.max(0.0, Math.round(rawTotal * 100) / 100));

  let tier = 'LOW';
  if (finalScore <= 24.99) tier = 'LOW';
  else if (finalScore <= 49.99) tier = 'MODERATE';
  else if (finalScore <= 74.99) tier = 'HIGH';
  else tier = 'CRITICAL';

  return { score: finalScore, tier, components: [ptsCgpa, ptsTraj, ptsBacklog, ptsCredit, ptsProg, ptsDet] };
}

// Pseudo-random uniform sampler with fixed seed for reproducibility
function mulberry32(a) {
  return function() {
    var t = a += 0x6D2B79F5;
    t = Math.imul(t ^ (t >>> 15), t | 1);
    t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  }
}

async function runExp2() {
  console.log('--- Starting Experiment 2: Risk Model Global Sensitivity (Sobol Analysis) ---');
  const rng = mulberry32(1048576); // Seed = 2^20

  const N = 10000; // Sample size
  const k = 6;     // Number of factors

  // Generate Saltelli sample matrices A and B (N x 6)
  // Input domains:
  // 0: CGPA in [2.0, 10.0]
  // 1: deltaSGPA in [-3.0, +3.0]
  // 2: backlogs in [0, 6] (integer)
  // 3: creditRatio in [0.4, 1.2]
  // 4: progressionCode in {0, 1, 2, 3}
  // 5: detCode in {0, 1, 2}
  function samplePoint() {
    return [
      2.0 + rng() * 8.0,
      -3.0 + rng() * 6.0,
      Math.floor(rng() * 7),
      0.4 + rng() * 0.8,
      Math.floor(rng() * 4),
      Math.floor(rng() * 3)
    ];
  }

  const matrixA = [];
  const matrixB = [];
  for (let i = 0; i < N; i++) {
    matrixA.push(samplePoint());
    matrixB.push(samplePoint());
  }

  // Evaluate f(A) and f(B)
  const yA = new Float64Array(N);
  const yB = new Float64Array(N);
  for (let i = 0; i < N; i++) {
    yA[i] = evaluateStudentRiskScore(...matrixA[i]).score;
    yB[i] = evaluateStudentRiskScore(...matrixB[i]).score;
  }

  // Compute total sample variance
  let sumY = 0, sumY2 = 0;
  for (let i = 0; i < N; i++) {
    sumY += yA[i];
    sumY2 += yA[i] * yA[i];
  }
  const meanY = sumY / N;
  const varY = (sumY2 / N) - (meanY * meanY);

  // Compute First-order (S_i) and Total-order (S_Ti) indices using Saltelli estimator
  const factorNames = [
    'CGPA_PERFORMANCE',
    'SGPA_TRAJECTORY',
    'ACTIVE_BACKLOGS',
    'CREDIT_PROGRESS',
    'PROGRESSION_STATUS',
    'PERFORMANCE_DETERIORATION'
  ];
  const assignedWeights = [25.0, 20.0, 20.0, 15.0, 10.0, 10.0];

  const firstOrderS = [];
  const totalOrderST = [];

  for (let f = 0; f < k; f++) {
    // Construct C_f (B with column f from A) and D_f (A with column f from B)
    let numSi = 0;
    let numSTi = 0;

    for (let i = 0; i < N; i++) {
      // C_f: from B, except column f from A
      const cfPoint = [...matrixB[i]];
      cfPoint[f] = matrixA[i][f];
      const yCf = evaluateStudentRiskScore(...cfPoint).score;

      numSi += yB[i] * (yCf - yA[i]);
      numSTi += (yA[i] - yCf) * (yA[i] - yCf);
    }

    const s_i = Math.max(0.0, (numSi / N) / varY);
    const s_ti = Math.max(s_i, (numSTi / (2 * N)) / varY);

    firstOrderS.push(parseFloat(s_i.toFixed(4)));
    totalOrderST.push(parseFloat(s_ti.toFixed(4)));
  }

  // Normalization of first-order indices for relative sensitivity contribution
  const sumS = firstOrderS.reduce((a, b) => a + b, 0);
  const normalizedS = firstOrderS.map(s => parseFloat(((s / sumS) * 100).toFixed(2)));

  // Trajectory Analysis: How often does deltaSGPA trigger tier shifts?
  let trajectoryTierFlips = 0;
  let criticalDeclineCount = 0;
  for (let i = 0; i < N; i++) {
    const basePoint = [...matrixA[i]];
    // Compare risk with observed trajectory vs counterfactual stable trajectory (deltaSGPA = 0.0)
    const observedRes = evaluateStudentRiskScore(...basePoint);
    const counterfactualPoint = [...basePoint];
    counterfactualPoint[1] = 0.0; // stable trajectory
    const counterfactualRes = evaluateStudentRiskScore(...counterfactualPoint);

    if (basePoint[1] <= -1.5) {
      criticalDeclineCount++;
      if (observedRes.tier !== counterfactualRes.tier) {
        trajectoryTierFlips++;
      }
    }
  }
  const trajectoryFlipRate = (trajectoryTierFlips / criticalDeclineCount) * 100;

  // Rank factors
  const ranking = factorNames.map((name, idx) => ({
    factor: name,
    assignedWeight: assignedWeights[idx],
    firstOrderSobol: firstOrderS[idx],
    totalOrderSobol: totalOrderST[idx],
    normalizedVarianceContribution: normalizedS[idx]
  })).sort((a, b) => b.totalOrderSobol - a.totalOrderSobol);

  const summary = {
    sampleSizeN: N,
    evaluatedCombinations: N * (k + 2),
    meanRiskScore: parseFloat(meanY.toFixed(2)),
    varianceRiskScore: parseFloat(varY.toFixed(2)),
    trajectorySevereDeclineSamples: criticalDeclineCount,
    trajectoryTierFlipCount: trajectoryTierFlips,
    trajectoryTierFlipRatePercent: parseFloat(trajectoryFlipRate.toFixed(2)),
    factorRanking: ranking
  };

  // Write outputs
  const rawPath = path.join(__dirname, '..', 'raw', 'exp2_sobol_samples.json');
  const procPath = path.join(__dirname, '..', 'processed', 'exp2_sobol_indices.json');
  const figPath = path.join(__dirname, '..', 'figures', 'figure1_sobol_sensitivity.json');
  const tablePath = path.join(__dirname, '..', 'tables', 'table2_risk_sobol_sensitivity.md');

  fs.writeFileSync(rawPath, JSON.stringify({ sampleSize: N, ranking }, null, 2));
  fs.writeFileSync(procPath, JSON.stringify(summary, null, 2));
  fs.writeFileSync(figPath, JSON.stringify({ labels: factorNames, firstOrder: firstOrderS, totalOrder: totalOrderST }, null, 2));

  let mdTable = `# Table 2: Global Variance Sensitivity & Sobol Decomposition of Academic Risk Engine\n\n`;
  mdTable += `| Rank | Risk Dimension Factor | Assigned Weight ($w_k$) | First-Order Sobol ($S_i$) | Total-Order Sobol ($S_{Ti}$) | Variance Share (%) | Sensitivity Category |\n`;
  mdTable += `| :---: | :--- | :---: | :---: | :---: | :---: | :---: |\n`;
  ranking.forEach((r, idx) => {
    const category = r.totalOrderSobol >= 0.20 ? '**PRIMARY DRIVER**' : (r.totalOrderSobol >= 0.10 ? '**SECONDARY DRIVER**' : 'MODERATE');
    mdTable += `| **${idx + 1}** | \`${r.factor}\` | ${r.assignedWeight.toFixed(1)}% | ${r.firstOrderSobol.toFixed(4)} | ${r.totalOrderSobol.toFixed(4)} | ${r.normalizedVarianceContribution.toFixed(2)}% | ${category} |\n`;
  });
  mdTable += `\n**Key Finding on Dynamic Trajectory ($\Delta\\text{SGPA}$):**\n`;
  mdTable += `- Critical semester decline ($\Delta\\text{SGPA} \\le -1.5$) exhibits total-order sensitivity $S_{T2} = ${totalOrderST[1].toFixed(4)}$, directly inducing risk-tier escalation in **${summary.trajectoryTierFlipRatePercent.toFixed(2)}%** of declining student cohorts who would otherwise remain classified in lower-risk tiers under static cumulative GPA alone.\n`;

  fs.writeFileSync(tablePath, mdTable);

  console.log('Experiment 2 completed successfully!');
  console.log('Summary:', summary);
}

runExp2().catch(err => {
  console.error('Experiment 2 execution error:', err);
  process.exit(1);
});
