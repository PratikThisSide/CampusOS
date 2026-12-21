const fs = require('fs');
const { execSync } = require('child_process');

const htmlContent = `<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<title>Indian Railways Master Tender Intelligence Report</title>
<style>
  @import url('https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&family=Montserrat:wght@400;600;700;800;900&family=JetBrains+Mono:wght@400;600;700&display=swap');

  :root {
    --railway-red: #B71C1C;
    --railway-red-dark: #7F0000;
    --railway-red-light: #FFEBEE;
    --navy: #0A192F;
    --navy-light: #172A45;
    --navy-card: #0D233A;
    --steel-blue: #1D4ED8;
    --blue-accent: #2563EB;
    --light-blue: #EFF6FF;
    --blue-border: #BFDBFE;
    --charcoal: #1E293B;
    --slate: #475569;
    --light-grey: #F8FAFC;
    --border-grey: #E2E8F0;
    --white: #FFFFFF;
    --success-green: #15803D;
    --success-bg: #DCFCE7;
    --warning-amber: #D97706;
    --warning-bg: #FEF3C7;
    --critical-red: #DC2626;
    --critical-bg: #FEE2E2;
  }

  * {
    box-sizing: border-box;
    margin: 0;
    padding: 0;
  }

  body {
    font-family: 'Inter', -apple-system, BlinkMacSystemFont, sans-serif;
    color: var(--charcoal);
    background-color: #F1F5F9;
    font-size: 8.5pt;
    line-height: 1.35;
    -webkit-print-color-adjust: exact !important;
    print-color-adjust: exact !important;
  }

  @page {
    size: A4 portrait;
    margin: 8mm 10mm 8mm 10mm;
  }

  @media print {
    body { background-color: var(--white); }
    .page-break { page-break-before: always; }
    .no-break { page-break-inside: avoid; }
    .report-page { box-shadow: none; margin: 0; padding: 0; border: none; }
  }

  .report-page {
    background: var(--white);
    max-width: 210mm;
    margin: 0 auto;
    padding: 0;
    height: 280mm;
    position: relative;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
  }

  /* COVER PAGE */
  .cover-container {
    height: 278mm;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    background: linear-gradient(135deg, #0A192F 0%, #172A45 50%, #1E3A8A 100%);
    color: var(--white);
    border-radius: 8px;
    padding: 30px 25px;
    position: relative;
    overflow: hidden;
    border: 3px solid var(--railway-red);
  }

  .cover-pattern {
    position: absolute;
    top: 0;
    right: 0;
    width: 320px;
    height: 320px;
    background: radial-gradient(circle, rgba(183,28,28,0.35) 0%, rgba(10,25,47,0) 70%);
  }

  .cover-header {
    border-bottom: 2px solid rgba(255,255,255,0.2);
    padding-bottom: 12px;
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .emblem-title {
    font-family: 'Montserrat', sans-serif;
    font-size: 15pt;
    font-weight: 800;
    letter-spacing: 2px;
    color: #F87171;
    text-transform: uppercase;
  }

  .emblem-sub {
    font-size: 8pt;
    letter-spacing: 1px;
    color: #93C5FD;
    text-transform: uppercase;
  }

  .badge-confidential {
    background: var(--railway-red);
    color: var(--white);
    padding: 4px 10px;
    border-radius: 20px;
    font-size: 7pt;
    font-weight: 700;
    letter-spacing: 1px;
    text-transform: uppercase;
  }

  .cover-hero {
    margin: 20px 0;
  }

  .cover-tagline {
    display: inline-block;
    background: rgba(37, 99, 235, 0.4);
    border: 1px solid #60A5FA;
    color: #DBEAFE;
    padding: 4px 12px;
    border-radius: 4px;
    font-size: 7.5pt;
    font-weight: 600;
    letter-spacing: 1.5px;
    text-transform: uppercase;
    margin-bottom: 10px;
  }

  .cover-title {
    font-family: 'Montserrat', sans-serif;
    font-size: 22pt;
    font-weight: 900;
    line-height: 1.15;
    color: var(--white);
    margin-bottom: 8px;
    text-shadow: 0 2px 4px rgba(0,0,0,0.5);
  }

  .cover-work-title {
    font-size: 11pt;
    font-weight: 500;
    color: #FDE047;
    background: rgba(0,0,0,0.3);
    padding: 8px 12px;
    border-left: 4px solid var(--railway-red);
    border-radius: 0 6px 6px 0;
    margin-bottom: 15px;
    line-height: 1.35;
  }

  .cover-meta-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
    margin-top: 12px;
  }

  .cover-meta-card {
    background: rgba(255,255,255,0.07);
    border: 1px solid rgba(255,255,255,0.15);
    padding: 8px 12px;
    border-radius: 5px;
  }

  .cover-meta-label {
    font-size: 6.8pt;
    text-transform: uppercase;
    color: #94A3B8;
    letter-spacing: 0.5px;
  }

  .cover-meta-value {
    font-size: 9.5pt;
    font-weight: 700;
    color: #FFFFFF;
    margin-top: 2px;
  }

  .cover-footer {
    border-top: 1px solid rgba(255,255,255,0.2);
    padding-top: 12px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-size: 7pt;
    color: #94A3B8;
  }

  /* HEADINGS & SECTIONS */
  .section-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    background: linear-gradient(90deg, var(--navy) 0%, var(--navy-light) 100%);
    color: var(--white);
    padding: 5px 8px;
    border-radius: 4px;
    margin: 6px 0 6px 0;
    border-left: 4px solid var(--railway-red);
  }

  .section-title {
    font-family: 'Montserrat', sans-serif;
    font-size: 9.5pt;
    font-weight: 700;
    letter-spacing: 0.4px;
    text-transform: uppercase;
  }

  .section-number {
    background: var(--railway-red);
    color: var(--white);
    font-size: 7pt;
    font-weight: 800;
    padding: 1.5px 5px;
    border-radius: 3px;
    margin-right: 5px;
  }

  .section-subtitle {
    font-size: 6.5pt;
    color: #93C5FD;
    font-weight: 500;
  }

  /* KPI CARDS */
  .kpi-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 6px;
    margin-bottom: 8px;
  }

  .kpi-card {
    background: var(--white);
    border: 1px solid var(--border-grey);
    border-radius: 4px;
    padding: 6px 8px;
    box-shadow: 0 1px 2px rgba(0,0,0,0.04);
    border-top: 3px solid var(--steel-blue);
  }

  .kpi-card.red { border-top-color: var(--railway-red); }
  .kpi-card.green { border-top-color: var(--success-green); }
  .kpi-card.amber { border-top-color: var(--warning-amber); }
  .kpi-card.navy { border-top-color: var(--navy); }

  .kpi-title {
    font-size: 6.5pt;
    font-weight: 600;
    text-transform: uppercase;
    color: var(--slate);
    letter-spacing: 0.4px;
  }

  .kpi-value {
    font-family: 'Montserrat', sans-serif;
    font-size: 11.5pt;
    font-weight: 800;
    color: var(--navy);
    margin: 2px 0;
  }

  .kpi-card.red .kpi-value { color: var(--railway-red); }
  .kpi-card.green .kpi-value { color: var(--success-green); }

  .kpi-note {
    font-size: 6pt;
    color: var(--slate);
    line-height: 1.1;
  }

  /* CALLOUT BOXES */
  .callout {
    padding: 6px 9px;
    border-radius: 4px;
    margin-bottom: 6px;
    font-size: 7.5pt;
    line-height: 1.3;
    border-left: 3px solid;
  }

  .callout.info {
    background: var(--light-blue);
    border-color: var(--blue-accent);
    color: #1E3A8A;
  }

  .callout.danger {
    background: var(--critical-bg);
    border-color: var(--critical-red);
    color: #7F1D1D;
  }

  .callout.warning {
    background: var(--warning-bg);
    border-color: var(--warning-amber);
    color: #78350F;
  }

  .callout.success {
    background: var(--success-bg);
    border-color: var(--success-green);
    color: #14532D;
  }

  .callout-title {
    font-weight: 700;
    font-size: 8pt;
    margin-bottom: 2px;
    display: flex;
    align-items: center;
    gap: 4px;
  }

  /* TABLES */
  table.custom-table {
    width: 100%;
    border-collapse: collapse;
    margin-bottom: 6px;
    font-size: 6.8pt;
    background: var(--white);
    border-radius: 3px;
    overflow: hidden;
    border: 1px solid var(--border-grey);
  }

  table.custom-table th {
    background: var(--navy);
    color: var(--white);
    text-transform: uppercase;
    font-weight: 700;
    font-size: 6.5pt;
    letter-spacing: 0.3px;
    padding: 4px 5px;
    text-align: left;
    border: 1px solid #1E3A8A;
  }

  table.custom-table td {
    padding: 3.2px 4.5px;
    border: 1px solid var(--border-grey);
    vertical-align: middle;
    line-height: 1.2;
  }

  table.custom-table tr:nth-child(even) {
    background: var(--light-grey);
  }

  .text-center { text-align: center !important; }
  .text-right { text-align: right !important; }
  .font-mono { font-family: 'JetBrains Mono', monospace; font-size: 6.4pt; }
  .font-bold { font-weight: 700; }

  /* BADGES */
  .badge {
    display: inline-block;
    padding: 1px 4px;
    border-radius: 2px;
    font-size: 5.8pt;
    font-weight: 700;
    text-transform: uppercase;
    letter-spacing: 0.2px;
  }

  .badge-rdso { background: #E0E7FF; color: #3730A3; border: 1px solid #C7D2FE; }
  .badge-rites { background: #FEF3C7; color: #92400E; border: 1px solid #FDE68A; }
  .badge-consignee { background: #E0F2FE; color: #0369A1; border: 1px solid #BAE6FD; }
  .badge-danger { background: var(--critical-bg); color: var(--critical-red); font-weight: 800; }
  .badge-success { background: var(--success-bg); color: var(--success-green); }
  .badge-warning { background: var(--warning-bg); color: var(--warning-amber); }

  /* TECH CARDS */
  .tech-card-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 6px;
    margin-bottom: 6px;
  }

  .tech-card {
    background: var(--white);
    border: 1px solid var(--border-grey);
    border-radius: 4px;
    padding: 6px;
    box-shadow: 0 1px 2px rgba(0,0,0,0.03);
    page-break-inside: avoid;
  }

  .tech-card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    border-bottom: 1.5px solid var(--light-blue);
    padding-bottom: 2px;
    margin-bottom: 4px;
  }

  .tech-card-title {
    font-size: 7.5pt;
    font-weight: 700;
    color: var(--navy);
  }

  .tech-card-list {
    list-style: none;
    font-size: 6.4pt;
  }

  .tech-card-list li {
    margin-bottom: 1.5px;
    display: flex;
    justify-content: space-between;
    border-bottom: 1px dashed #F1F5F9;
    padding-bottom: 1px;
  }

  .tech-param {
    color: var(--slate);
    font-weight: 500;
    max-width: 48%;
  }

  .tech-val {
    font-weight: 600;
    color: var(--charcoal);
    text-align: right;
    max-width: 50%;
  }

  /* PROGRESS BARS / CHARTS */
  .chart-bar-container {
    margin-bottom: 4px;
  }

  .chart-bar-label {
    display: flex;
    justify-content: space-between;
    font-size: 6.8pt;
    font-weight: 600;
    margin-bottom: 1.5px;
  }

  .chart-bar-track {
    height: 6px;
    background: #E2E8F0;
    border-radius: 3px;
    overflow: hidden;
  }

  .chart-bar-fill {
    height: 100%;
    border-radius: 3px;
  }

  /* ARCHITECTURE / TOPOLOGY BOXES */
  .arch-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 4px;
    gap: 5px;
  }

  .arch-box {
    flex: 1;
    background: var(--light-grey);
    border: 1px solid var(--border-grey);
    border-radius: 4px;
    padding: 5px;
    text-align: center;
    font-size: 6.8pt;
  }

  .arch-box.core {
    background: var(--navy);
    color: var(--white);
    border-color: #1E3A8A;
  }

  .arch-box.field {
    background: var(--light-blue);
    border-color: var(--blue-border);
    color: #1E40AF;
  }

  .arch-box.power {
    background: var(--warning-bg);
    border-color: #FDE68A;
    color: #92400E;
  }

  /* PRINT FOOTER */
  .page-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    border-top: 1px solid var(--border-grey);
    padding-top: 4px;
    margin-top: auto;
    font-size: 6pt;
    color: var(--slate);
  }
</style>
</head>
<body>

<!-- PAGE 1: COVER PAGE -->
<div class="report-page">
  <div class="cover-container">
    <div class="cover-pattern"></div>
    
    <div class="cover-header">
      <div>
        <div class="emblem-title">INDIAN RAILWAYS</div>
        <div class="emblem-sub">East Central Railway • Sonpur Division • S&T Department</div>
      </div>
      <div class="badge-confidential">PREMIUM TENDER INTELLIGENCE</div>
    </div>

    <div class="cover-hero">
      <div class="cover-tagline">Comprehensive Technical, Commercial & Risk Report</div>
      <div class="cover-title">CONSOLIDATED MASTER<br>TENDER INTELLIGENCE REPORT</div>
      <div class="cover-work-title">
        Proposal for Installation of CCTV camera for security surveillance of 11 BN/RPSF /GHZ
      </div>

      <div class="cover-meta-grid">
        <div class="cover-meta-card">
          <div class="cover-meta-label">Tender Number</div>
          <div class="cover-meta-value font-mono">S&T/SEE/E-OT/26-27/32</div>
        </div>
        <div class="cover-meta-card">
          <div class="cover-meta-label">Total Advertised Tender Value</div>
          <div class="cover-meta-value">₹ 86,58,602.97</div>
        </div>
        <div class="cover-meta-card">
          <div class="cover-meta-label">Earnest Money Deposit (EMD)</div>
          <div class="cover-meta-value">₹ 1,73,200.00</div>
        </div>
        <div class="cover-meta-card">
          <div class="cover-meta-label">Contract Completion Period</div>
          <div class="cover-meta-value">06 (Six) Calendar Months</div>
        </div>
        <div class="cover-meta-card">
          <div class="cover-meta-label">Bid Closing Date & Time</div>
          <div class="cover-meta-value font-mono">22.09.2026 at 12:00 Hrs</div>
        </div>
        <div class="cover-meta-card">
          <div class="cover-meta-label">Location / Beneficiary</div>
          <div class="cover-meta-value">11 BN RPSF Campus, Garhara (GHZ)</div>
        </div>
      </div>
    </div>

    <div class="cover-footer">
      <div><strong>Tender Inviting Authority:</strong> Sr. DSTE / DSTE, East Central Railway, Sonpur</div>
      <div><strong>Source Authority:</strong> IREPS Official Release (GCC 2022 Framework)</div>
      <div><strong>Audit Standard:</strong> Zero-Hallucination Cross-Referenced Analysis</div>
    </div>
  </div>
</div>

<div class="page-break"></div>

<!-- PAGE 2: EXECUTIVE DASHBOARD & TENDER AT A GLANCE -->
<div class="report-page">
  <div>
    <div class="section-header">
      <div style="display: flex; align-items: center;">
        <span class="section-number">01</span>
        <span class="section-title">Executive KPI Dashboard</span>
      </div>
      <span class="section-subtitle">Key Commercial & Contractual Metrics</span>
    </div>

    <div class="kpi-grid">
      <div class="kpi-card green">
        <div class="kpi-title">Advertised Cost</div>
        <div class="kpi-value">₹ 86.58 L</div>
        <div class="kpi-note">Exact: ₹ 86,58,602.97</div>
      </div>
      <div class="kpi-card red">
        <div class="kpi-title">Earnest Money (EMD)</div>
        <div class="kpi-value">₹ 1.73 L</div>
        <div class="kpi-note">Exact: ₹ 1,73,200.00 (2.0%)</div>
      </div>
      <div class="kpi-card navy">
        <div class="kpi-title">Completion Time</div>
        <div class="kpi-value">6 Months</div>
        <div class="kpi-note">From date of LOA</div>
      </div>
      <div class="kpi-card amber">
        <div class="kpi-title">Bid Validity</div>
        <div class="kpi-value">60 Days</div>
        <div class="kpi-note">From tender opening</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-title">Total Cameras</div>
        <div class="kpi-value">125 Nos.</div>
        <div class="kpi-note">100 Bullet + 25 PTZ</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-title">Network Switches</div>
        <div class="kpi-value">60 Nos.</div>
        <div class="kpi-note">50 PoE + 10 Aggregation</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-title">OFC & Ducting</div>
        <div class="kpi-value">5.00 Km</div>
        <div class="kpi-note">12-Core Armoured OFC</div>
      </div>
      <div class="kpi-card green">
        <div class="kpi-title">Doc Cost / Pre-Bid</div>
        <div class="kpi-value">₹ 0 / NIL</div>
        <div class="kpi-note">Free download on IREPS</div>
      </div>
    </div>

    <div class="callout info">
      <div class="callout-title">⚡ The Opportunity in One Minute</div>
      East Central Railway (Sonpur Division) is tendering a comprehensive, carrier-grade turnkey CCTV surveillance and optical communication backbone network for the <strong>11th Battalion Railway Protection Special Force (11 BN/RPSF) campus at Garhara (GHZ)</strong>. The contract includes 100 outdoor 4MP IP bullet cameras, 25 Full HD PTZ tracking cameras, 5 enterprise 32-channel RAID 5/6 NVRs with 80TB storage, 5x 55" Large Format LED video displays, 2 multi-core monitoring workstations, 60 managed switches, 5 km 1.2m trenching with PLB HDPE ducts and blown OFC, SDH STM-1/4 MUX, 5KVA/2KVA online UPS systems, and chemical ring earthing.
    </div>

    <div class="section-header">
      <div style="display: flex; align-items: center;">
        <span class="section-number">02</span>
        <span class="section-title">Tender at a Glance</span>
      </div>
      <span class="section-subtitle">Administrative & Submission Profile</span>
    </div>

    <table class="custom-table">
      <tr>
        <th style="width: 25%;">Parameter</th>
        <th style="width: 25%;">Tender Detail</th>
        <th style="width: 25%;">Parameter</th>
        <th style="width: 25%;">Tender Detail</th>
      </tr>
      <tr>
        <td class="font-bold">Tender No.</td>
        <td class="font-mono font-bold">S&T/SEE/E-OT/26-27/32</td>
        <td class="font-bold">Bidding System</td>
        <td>Single Packet System (Open E-Tender)</td>
      </tr>
      <tr>
        <td class="font-bold">Tendering Section</td>
        <td>S AND T / Tender Section</td>
        <td class="font-bold">Bidding Style</td>
        <td>Single Rate Percentage (Above / Below / Par)</td>
      </tr>
      <tr>
        <td class="font-bold">Estimated Cost</td>
        <td class="font-bold" style="color: var(--success-green);">₹ 86,58,602.97</td>
        <td class="font-bold">Earnest Money (EMD)</td>
        <td class="font-bold" style="color: var(--railway-red);">₹ 1,73,200.00 (Through IREPS Gateway)</td>
      </tr>
      <tr>
        <td class="font-bold">Tender Doc Cost</td>
        <td>₹ 0.00 (NIL)</td>
        <td class="font-bold">Price Variation (PVC)</td>
        <td><span class="badge badge-danger">Not Applicable (&lt; ₹ 2.0 CR)</span></td>
      </tr>
      <tr>
        <td class="font-bold">Publishing Date</td>
        <td>28/08/2026</td>
        <td class="font-bold">Bidding Start Date</td>
        <td>08/09/2026</td>
      </tr>
      <tr>
        <td class="font-bold">Closing Date & Time</td>
        <td class="font-bold" style="color: var(--critical-red);">22/09/2026 at 12:00 PM</td>
        <td class="font-bold">Opening Date & Time</td>
        <td>22/09/2026 at 12:30 PM</td>
      </tr>
      <tr>
        <td class="font-bold">Joint Venture / Consortium</td>
        <td><span class="badge badge-danger">PROHIBITED (0 MEMBERS ALLOWED)</span></td>
        <td class="font-bold">Pre-Bid Conference</td>
        <td>No (Not Applicable)</td>
      </tr>
      <tr>
        <td class="font-bold">Consignee Depot</td>
        <td>SSE/Tele/Barauni (SSE/Tele/BJU)</td>
        <td class="font-bold">Contract Category</td>
        <td>Works - General / Capital (Works)</td>
      </tr>
      <tr>
        <td class="font-bold">Primary Inspection</td>
        <td colspan="3"><span class="badge badge-rdso">RDSO</span> (PTZ Cams, NVR, PoE Switches) | <span class="badge badge-rites">RITES</span> (Bullet Cams, HDD, Workstation, 55" Display, 24P Switch) | <span class="badge badge-consignee">Consignee</span> (OFC, UPS, Racks)</td>
      </tr>
    </table>
  </div>

  <div class="page-footer">
    <span>Indian Railways | East Central Railway — Sonpur Division (S&T)</span>
    <span>Tender No: S&T/SEE/E-OT/26-27/32</span>
    <span>Page 2</span>
  </div>
</div>

<div class="page-break"></div>

<!-- PAGE 3: SCOPE OF WORK & SYSTEM ARCHITECTURE -->
<div class="report-page">
  <div>
    <div class="section-header">
      <div style="display: flex; align-items: center;">
        <span class="section-number">03</span>
        <span class="section-title">End-to-End System Architecture</span>
      </div>
      <span class="section-subtitle">Surveillance, Transmission, Power & Control Topology</span>
    </div>

    <div style="background: var(--white); border: 1px solid var(--border-grey); border-radius: 6px; padding: 8px; margin-bottom: 8px;">
      <div class="arch-row">
        <div class="arch-box field" style="flex: 1.2;">
          <strong>100x 4MP Outdoor Bullet Cameras</strong><br>
          <span style="font-size: 6pt;">Item 01 | RITES Insp | 100m IR | IP67 / IK10</span>
        </div>
        <div class="arch-box field" style="flex: 1.2;">
          <strong>25x Full HD IP PTZ Cameras</strong><br>
          <span style="font-size: 6pt;">Item 02 | RDSO Insp | 128GB SD | 360° Pan</span>
        </div>
        <div class="arch-box field" style="flex: 1;">
          <strong>25x 15-Ft GI Camera Poles</strong><br>
          <span style="font-size: 6pt;">Item 35 | Concrete Base (1:3:4)</span>
        </div>
      </div>

      <div style="text-align: center; color: var(--slate); font-weight: bold; font-size: 6.5pt; margin: 2px 0;">▼ [Structured CAT-6 STP/UTP Cable in Fire-Retardant PVC Casing Capping — Item 40] ▼</div>

      <div class="arch-row">
        <div class="arch-box field" style="flex: 1;">
          <strong>50x Layer-2 Managed PoE Field Switches</strong><br>
          <span style="font-size: 6pt;">Item 08 | RDSO Insp | 8x 10/100 PoE (&ge;120W) + 2x 1G SFP Uplink | 2kV Surge Protected</span>
        </div>
        <div class="arch-box field" style="flex: 1;">
          <strong>40x 24-Fiber FDMS / LIU Splicing Units</strong><br>
          <span style="font-size: 6pt;">Items 14 & 15 | Consignee Insp | Single Mode OS2 LC/SC Trays</span>
        </div>
      </div>

      <div style="text-align: center; color: var(--slate); font-weight: bold; font-size: 6.5pt; margin: 2px 0;">▼ [5.0 Km 12-Core Armoured Single-Mode OFC Blown in 40mm HDPE PLB Duct @ 1.2m Depth — Items 09, 10, 11, 12, 13] ▼</div>

      <div class="arch-row">
        <div class="arch-box core" style="flex: 1;">
          <strong>10x 24-Port Non-PoE Core Aggregation Switches</strong><br>
          <span style="font-size: 6pt; color: #93C5FD;">Item 07 | RITES Insp | 24x GE + 4x 1G SFP+ | &ge;56 Gbps Fabric | Redundant AC PSU</span>
        </div>
        <div class="arch-box core" style="flex: 1;">
          <strong>2x Industrial Layer-3 8-Port Routers & SDH MUX</strong><br>
          <span style="font-size: 6pt; color: #93C5FD;">Items 19, 20, 24 | MPLS / BGP / STM-1/4 Add-Drop MUX</span>
        </div>
      </div>

      <div style="text-align: center; color: var(--slate); font-weight: bold; font-size: 6.5pt; margin: 2px 0;">▼ [High-Speed Gigabit LAN & Video Feeds Ingestion] ▼</div>

      <div class="arch-row">
        <div class="arch-box core" style="flex: 1.2;">
          <strong>5x 32-Channel RAID 5/6 NVR Recorders</strong><br>
          <span style="font-size: 6pt; color: #FDE047;">Item 03 | RDSO Insp | 20x 4TB Surveillance HDDs (Item 04) | 160-Channel Total Capacity</span>
        </div>
        <div class="arch-box core" style="flex: 1.2;">
          <strong>2x Dual-Head Monitoring Workstations</strong><br>
          <span style="font-size: 6pt; color: #93C5FD;">Item 05 | RITES Insp | Multi-Core x86 | 4K GPU | VMS Software</span>
        </div>
        <div class="arch-box core" style="flex: 1.2;">
          <strong>5x 55" Professional Full HD Video Displays</strong><br>
          <span style="font-size: 6pt; color: #93C5FD;">Item 06 | RITES Insp | 24x7 Rated | 5x 4K Splitters</span>
        </div>
      </div>

      <div style="text-align: center; color: var(--warning-amber); font-weight: bold; font-size: 6.5pt; margin: 2px 0;">▲ [Protected Power & Low-Resistance Earthing Grid] ▲</div>

      <div class="arch-row">
        <div class="arch-box power" style="flex: 1;">
          <strong>2x 5 KVA Online UPS (4-Hr Full Load Backup)</strong><br>
          <span style="font-size: 6pt;">Item 17 | 19,200 VAH Bank (16x 12V 100AH) + MS Battery Trolley</span>
        </div>
        <div class="arch-box power" style="flex: 1;">
          <strong>2x 2 KVA Online UPS (90-Min Backup)</strong><br>
          <span style="font-size: 6pt;">Item 25 | 4x 12V 100AH SMF-VRLA Battery</span>
        </div>
        <div class="arch-box power" style="flex: 1;">
          <strong>2x Maintenance-Free Ring Earth Pits</strong><br>
          <span style="font-size: 6pt;">Item 18 | 3m Cu Electrode + Chemical Compound (&le;1.0 &Omega;)</span>
        </div>
      </div>
    </div>

    <div class="section-header">
      <div style="display: flex; align-items: center;">
        <span class="section-number">04</span>
        <span class="section-title">BOQ Cost Driver Analysis</span>
      </div>
      <span class="section-subtitle">Financial Exposure by Technical Discipline</span>
    </div>

    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 8px;">
      <div>
        <div class="chart-bar-container">
          <div class="chart-bar-label"><span>1. CCTV Surveillance Core (Items 1-6, 26, 35)</span><span>35.48% (₹ 30.72 L)</span></div>
          <div class="chart-bar-track"><div class="chart-bar-fill" style="width: 35.48%; background: var(--railway-red);"></div></div>
        </div>
        <div class="chart-bar-container">
          <div class="chart-bar-label"><span>2. Active Networking & MUX (Items 7-8, 19-24)</span><span>23.12% (₹ 20.02 L)</span></div>
          <div class="chart-bar-track"><div class="chart-bar-fill" style="width: 23.12%; background: var(--steel-blue);"></div></div>
        </div>
        <div class="chart-bar-container">
          <div class="chart-bar-label"><span>3. Passive OFC & Civil Works (Items 9-16)</span><span>22.34% (₹ 19.34 L)</span></div>
          <div class="chart-bar-track"><div class="chart-bar-fill" style="width: 22.34%; background: #0D9488;"></div></div>
        </div>
        <div class="chart-bar-container">
          <div class="chart-bar-label"><span>4. Power, Chargers & Earth (Items 17-18, 25, 27, 28, 33)</span><span>7.40% (₹ 6.41 L)</span></div>
          <div class="chart-bar-track"><div class="chart-bar-fill" style="width: 7.4%; background: var(--warning-amber);"></div></div>
        </div>
      </div>
      <div>
        <div class="chart-bar-container">
          <div class="chart-bar-label"><span>5. Structured Cabling (Annexure-A Breakup)</span><span>6.89% (₹ 5.97 L)</span></div>
          <div class="chart-bar-track"><div class="chart-bar-fill" style="width: 6.89%; background: #7C3AED;"></div></div>
        </div>
        <div class="chart-bar-container">
          <div class="chart-bar-label"><span>6. Server & Wall Racks (Items 36-39)</span><span>3.22% (₹ 2.79 L)</span></div>
          <div class="chart-bar-track"><div class="chart-bar-fill" style="width: 3.22%; background: #64748B;"></div></div>
        </div>
        <div class="chart-bar-container">
          <div class="chart-bar-label"><span>7. Tools, Test Equipment & Safe (Items 29-32, 34)</span><span>1.56% (₹ 1.35 L)</span></div>
          <div class="chart-bar-track"><div class="chart-bar-fill" style="width: 1.56%; background: #EC4899;"></div></div>
        </div>
        <div class="callout warning" style="margin-top: 3px; padding: 4px 6px; font-size: 6.5pt;">
          <strong>Cost Concentration:</strong> The top 3 categories account for <strong>80.94%</strong> of the total tender budget.
        </div>
      </div>
    </div>
  </div>

  <div class="page-footer">
    <span>Indian Railways | East Central Railway — Sonpur Division (S&T)</span>
    <span>Tender No: S&T/SEE/E-OT/26-27/32</span>
    <span>Page 3</span>
  </div>
</div>

<div class="page-break"></div>

<!-- PAGE 4: COMPLETE BILL OF QUANTITIES (ITEMS 1 TO 20) -->
<div class="report-page">
  <div>
    <div class="section-header">
      <div style="display: flex; align-items: center;">
        <span class="section-number">05</span>
        <span class="section-title">Schedule of Works / BOQ (Items 01 to 20)</span>
      </div>
      <span class="section-subtitle">Complete Unabridged Tender Schedule</span>
    </div>

    <table class="custom-table">
      <thead>
        <tr>
          <th style="width: 4%;">#</th>
          <th style="width: 6%;">Code</th>
          <th style="width: 52%;">Item Description & Technical Scope</th>
          <th style="width: 7%;">Qty</th>
          <th style="width: 7%;">Unit</th>
          <th style="width: 11%;">Rate (₹)</th>
          <th style="width: 13%;">Amount (₹)</th>
        </tr>
      </thead>
      <tbody>
        <tr>
          <td class="text-center font-bold">01</td>
          <td class="font-mono text-center">1001</td>
          <td>Supply of IP based 4 mega pixel color bullet camera with IR Range of 100Mtrs, IP67, IK10, PoE, 25fps or higher. Low Light, AntiFog Coating. Make: Dahua/CPPlus/Hikvision or Similar. <span class="badge badge-rites">RITES</span></td>
          <td class="text-center font-bold">100.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">5,620.09</td>
          <td class="text-right font-mono font-bold">5,62,009.41</td>
        </tr>
        <tr>
          <td class="text-center font-bold">02</td>
          <td class="font-mono text-center">1002</td>
          <td>Supply, installation, Testing & Commissioning of Full HD PTZ Type IP Colour Camera with 128 GB SD Card, housing & mount as per RDSO Spec \`RDSO/SPN/TC/65/2021 Ver 6.0\`. <span class="badge badge-rdso">RDSO</span></td>
          <td class="text-center font-bold">25.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">54,188.21</td>
          <td class="text-right font-mono font-bold" style="color: var(--railway-red);">13,54,705.25</td>
        </tr>
        <tr>
          <td class="text-center font-bold">03</td>
          <td class="font-mono text-center">1003</td>
          <td>Supply & Installation of 32-Ch NVR with min 8 SATA ports (&ge;10TB each), RAID 5/6, VMS software, 32 camera recording licenses per RDSO Spec \`RDSO/SPN/TC/65/2021 Ver 6.0 Amdt 1\`. <span class="badge badge-rdso">RDSO</span></td>
          <td class="text-center font-bold">5.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">37,666.00</td>
          <td class="text-right font-mono font-bold">1,88,330.00</td>
        </tr>
        <tr>
          <td class="text-center font-bold">04</td>
          <td class="font-mono text-center">1004</td>
          <td>Supply & Installation of 4 TB Surveillance HDD for 32 channel NVR. Make: SEAGATE/WD/Better. <span class="badge badge-rites">RITES</span></td>
          <td class="text-center font-bold">20.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">11,125.40</td>
          <td class="text-right font-mono font-bold">2,22,508.09</td>
        </tr>
        <tr>
          <td class="text-center font-bold">05</td>
          <td class="font-mono text-center">1005</td>
          <td>Supply of PC workstation with latest Intel Gen processor, digital keyboard, GUI client software per cl 11.0 RDSO Spec \`RDSO/SPN/TC/65/2021 Ver 6.0 Amdt 1\`. <span class="badge badge-rites">RITES</span></td>
          <td class="text-center font-bold">2.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">1,92,169.30</td>
          <td class="text-right font-mono font-bold">3,84,338.60</td>
        </tr>
        <tr>
          <td class="text-center font-bold">06</td>
          <td class="font-mono text-center">1006</td>
          <td>Supply, installation, testing & commissioning of 55" Large Format LED Video Display Unit, Full HD 1920x1080, 350cd/m², contrast 1100:1, HDMI & DVI, wall mount kit. <span class="badge badge-rites">RITES</span></td>
          <td class="text-center font-bold">5.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">53,590.31</td>
          <td class="text-right font-mono font-bold">2,67,951.57</td>
        </tr>
        <tr>
          <td class="text-center font-bold">07</td>
          <td class="font-mono text-center">1007</td>
          <td>Supply, SITC of 24 Port manageable Layer-2 Switch (Non-PoE) with 4x 1000Base-X SFP + 24 GE ports per RDSO Spec \`RDSO/SPN/TC/65/2021 Ver 6.0\`. Cisco/Juniper/Nokia/Allied Telesis. <span class="badge badge-rites">RITES</span></td>
          <td class="text-center font-bold">10.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">25,539.94</td>
          <td class="text-right font-mono font-bold">2,55,399.40</td>
        </tr>
        <tr>
          <td class="text-center font-bold">08</td>
          <td class="font-mono text-center">1008</td>
          <td>Supply, SITC of Layer-2 Switch (min 8+2 manageable) with 8x PoE ports + 2x 1000BaseX SFP ports per RDSO Spec \`RDSO/SPN/TC/65/2021 Ver 6.0\`. Cisco/HP/Aruba/Juniper. <span class="badge badge-rdso">RDSO</span></td>
          <td class="text-center font-bold">50.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">13,508.57</td>
          <td class="text-right font-mono font-bold" style="color: var(--railway-red);">6,75,428.25</td>
        </tr>
        <tr>
          <td class="text-center font-bold">09</td>
          <td class="font-mono text-center">1009</td>
          <td>Excavation of Trench in all kinds of soil & refilling (1.2m Depth, 300mm Width) - without bricks. Pro-rata payment for depth variations. <span class="badge badge-consignee">Site Eng</span></td>
          <td class="text-center font-bold">5000.00</td>
          <td class="text-center">Metre</td>
          <td class="text-right font-mono">146.37</td>
          <td class="text-right font-mono font-bold" style="color: var(--railway-red);">7,31,850.00</td>
        </tr>
        <tr>
          <td class="text-center font-bold">10</td>
          <td class="font-mono text-center">1010</td>
          <td>Supply of 12 core Armoured Mono mode OFC cable as per latest TEC Specification (\`GR/OFC-06/03.JAN-2018\`). <span class="badge badge-consignee">Consignee</span></td>
          <td class="text-center font-bold">5.00</td>
          <td class="text-center">KM</td>
          <td class="text-right font-mono">33,134.00</td>
          <td class="text-right font-mono font-bold">1,65,670.00</td>
        </tr>
        <tr>
          <td class="text-center font-bold">11</td>
          <td class="font-mono text-center">1011</td>
          <td>Supply of HDPE pipe/telecom duct (outer dia 40mm) per TEC \`G/CDS-08/01 Dec 99\` at 1.2m depth. (a) Supply. <span class="badge badge-consignee">Consignee</span></td>
          <td class="text-center font-bold">5.00</td>
          <td class="text-center">KM</td>
          <td class="text-right font-mono">1,06,251.17</td>
          <td class="text-right font-mono font-bold">5,31,255.85</td>
        </tr>
        <tr>
          <td class="text-center font-bold">12</td>
          <td class="font-mono text-center">1012</td>
          <td>Supply & laying of HDPE pipe/telecom duct (outer dia 40mm) at 1.2m depth. (b) Execution. <span class="badge badge-consignee">Consignee</span></td>
          <td class="text-center font-bold">5.00</td>
          <td class="text-center">KM</td>
          <td class="text-right font-mono">10,022.70</td>
          <td class="text-right font-mono font-bold">50,113.50</td>
        </tr>
        <tr>
          <td class="text-center font-bold">13</td>
          <td class="font-mono text-center">1013</td>
          <td>Laying of Optical Fibre cable through HDPE/Telecom duct for OFC by blowing method per technical supplement. <span class="badge badge-consignee">Consignee</span></td>
          <td class="text-center font-bold">5.00</td>
          <td class="text-center">KM</td>
          <td class="text-right font-mono">18,197.80</td>
          <td class="text-right font-mono font-bold">90,989.00</td>
        </tr>
        <tr>
          <td class="text-center font-bold">14</td>
          <td class="font-mono text-center">1014</td>
          <td>Supply of Fibre Distribution Management system (FDMS)/LIU for 24 Fiber with patch cords & pigtails per TEC \`GR/FDM/01/02\`. <span class="badge badge-consignee">Consignee</span></td>
          <td class="text-center font-bold">40.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">3,649.00</td>
          <td class="text-right font-mono font-bold">1,45,960.00</td>
        </tr>
        <tr>
          <td class="text-center font-bold">15</td>
          <td class="font-mono text-center">1015</td>
          <td>Installation, splicing and commissioning of FDMS for 24 Fiber complete with accessories & sundry materials. <span class="badge badge-consignee">Consignee</span></td>
          <td class="text-center font-bold">40.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">4,021.00</td>
          <td class="text-right font-mono font-bold">1,60,840.00</td>
        </tr>
        <tr>
          <td class="text-center font-bold">16</td>
          <td class="font-mono text-center">1016</td>
          <td>Supply of 10m long OFC patch cord single mode simplex (SC-FC/LC-LC/LC-FC/LC-SC/SC-SC/FC-FC). <span class="badge badge-consignee">Consignee</span></td>
          <td class="text-center font-bold">50.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">1,156.00</td>
          <td class="text-right font-mono font-bold">57,800.00</td>
        </tr>
        <tr>
          <td class="text-center font-bold">17</td>
          <td class="font-mono text-center">1017</td>
          <td>Supply, SITC of Online UPS 5 KVA, with battery backup of min 4 hours at 4KW full load, with battery trolley. APC/Uniline. <span class="badge badge-consignee">Consignee</span></td>
          <td class="text-center font-bold">2.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">1,55,876.00</td>
          <td class="text-right font-mono font-bold">3,11,752.00</td>
        </tr>
        <tr>
          <td class="text-center font-bold">18</td>
          <td class="font-mono text-center">1018</td>
          <td>Supply of basic material for Maintenance Free Ring Earth per RDSO \`RDSO/SPN/197/2016 Ver 1.0\` & Drg \`SDO/RDSO/E&B/002\`. <span class="badge badge-consignee">Consignee</span></td>
          <td class="text-center font-bold">2.00</td>
          <td class="text-center">Set</td>
          <td class="text-right font-mono">12,628.00</td>
          <td class="text-right font-mono font-bold">25,256.00</td>
        </tr>
        <tr>
          <td class="text-center font-bold">19</td>
          <td class="font-mono text-center">1019</td>
          <td>Supply, Installation & Commissioning of industrial grade 8 Port Router per RDSO Spec \`RDSO/SPN/TC/84/2008\`. <span class="badge badge-consignee">Consignee</span></td>
          <td class="text-center font-bold">2.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">96,168.00</td>
          <td class="text-right font-mono font-bold">1,92,336.00</td>
        </tr>
        <tr>
          <td class="text-center font-bold">20</td>
          <td class="font-mono text-center">1020</td>
          <td>Supply of managed SDH (STM-1 Add/Drop MUX upgradeable to STM-4), 2x 63 MB, 21 E1s, VC-12, per TEC \`GR SDH 04/02\`. <span class="badge badge-consignee">Consignee</span></td>
          <td class="text-center font-bold">2.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">2,45,269.00</td>
          <td class="text-right font-mono font-bold">4,90,538.00</td>
        </tr>
      </tbody>
    </table>
  </div>

  <div class="page-footer">
    <span>Indian Railways | East Central Railway — Sonpur Division (S&T)</span>
    <span>Tender No: S&T/SEE/E-OT/26-27/32</span>
    <span>Page 4</span>
  </div>
</div>

<div class="page-break"></div>

<!-- PAGE 5: COMPLETE BILL OF QUANTITIES (ITEMS 21 TO 40 & ANNEXURE-A) -->
<div class="report-page">
  <div>
    <div class="section-header">
      <div style="display: flex; align-items: center;">
        <span class="section-number">06</span>
        <span class="section-title">Schedule of Works / BOQ (Items 21 to 40)</span>
      </div>
      <span class="section-subtitle">Complete Unabridged Tender Schedule Continued</span>
    </div>

    <table class="custom-table" style="margin-bottom: 4px;">
      <thead>
        <tr>
          <th style="width: 4%;">#</th>
          <th style="width: 6%;">Code</th>
          <th style="width: 52%;">Item Description & Technical Scope</th>
          <th style="width: 7%;">Qty</th>
          <th style="width: 7%;">Unit</th>
          <th style="width: 11%;">Rate (₹)</th>
          <th style="width: 13%;">Amount (₹)</th>
        </tr>
      </thead>
      <tbody>
        <tr>
          <td class="text-center font-bold">21</td>
          <td class="font-mono text-center">1021</td>
          <td>Installation, wiring, testing & commissioning of managed SDH (STM-1/4 Add/Drop MUX) per TEC \`GR SDH 04/02\`.</td>
          <td class="text-center font-bold">2.00</td>
          <td class="text-center">Set</td>
          <td class="text-right font-mono">31,545.00</td>
          <td class="text-right font-mono font-bold">63,090.00</td>
        </tr>
        <tr>
          <td class="text-center font-bold">22</td>
          <td class="font-mono text-center">1022</td>
          <td>Supply of 10/100/1000Mbps managed Media Converter (Single Mode 20km) per RDSO \`RDSO/SPN/TC/103/2013 Rev.3\`.</td>
          <td class="text-center font-bold">10.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">3,576.00</td>
          <td class="text-right font-mono font-bold">35,760.00</td>
        </tr>
        <tr>
          <td class="text-center font-bold">23</td>
          <td class="font-mono text-center">1023</td>
          <td>Supply of 4-Port Wireless ADSL Modem (802.11b/g/n, SPI/NAT Firewall, WPA2, 300 Mbps).</td>
          <td class="text-center font-bold">15.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">1,622.00</td>
          <td class="text-right font-mono font-bold">24,330.00</td>
        </tr>
        <tr>
          <td class="text-center font-bold">24</td>
          <td class="font-mono text-center">1024</td>
          <td>Supply of programmable primary digital drop-insert MUX with conference bridge (30 Channels) per \`IRS:TC:68/2012\`.</td>
          <td class="text-center font-bold">2.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">1,32,407.80</td>
          <td class="text-right font-mono font-bold">2,64,815.60</td>
        </tr>
        <tr>
          <td class="text-center font-bold">25</td>
          <td class="font-mono text-center">1025</td>
          <td>Supply of 2 KVA Online UPS with 4x 12V 100AH SMF-VRLA batteries (90-min backup) per \`IS:9000 (Q3)\` IP21.</td>
          <td class="text-center font-bold">2.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">48,380.00</td>
          <td class="text-right font-mono font-bold">96,760.00</td>
        </tr>
        <tr>
          <td class="text-center font-bold">26</td>
          <td class="font-mono text-center">1026</td>
          <td>Supply of 1X8 (1 Input, 8 Outputs) 4K HDMI Distribution Splitter (HDMI 2.0 / HDCP 2.2).</td>
          <td class="text-center font-bold">5.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">2,409.00</td>
          <td class="text-right font-mono font-bold">12,045.00</td>
        </tr>
        <tr>
          <td class="text-center font-bold">27</td>
          <td class="font-mono text-center">1027</td>
          <td>12V 10A Battery Charger (Model BM-100 / RD 101 12V 10A SMPS) for 25 Watt VHF Set.</td>
          <td class="text-center font-bold">15.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">1,652.00</td>
          <td class="text-right font-mono font-bold">24,780.00</td>
        </tr>
        <tr>
          <td class="text-center font-bold">28</td>
          <td class="font-mono text-center">1028</td>
          <td>Supply of Battery 12V 65Ah SMF-VRLA (EP 65-12 Exide PowerSafe Plus) for 2/3 KVA UPS.</td>
          <td class="text-center font-bold">15.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">5,647.67</td>
          <td class="text-right font-mono font-bold">84,715.05</td>
        </tr>
        <tr>
          <td class="text-center font-bold">29</td>
          <td class="font-mono text-center">1029</td>
          <td>IBELL Cordless Drill Driver CD12-74 (12V, 1 Battery + BMC Box + 32 Accessories).</td>
          <td class="text-center font-bold">2.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">3,861.00</td>
          <td class="text-right font-mono font-bold">7,722.00</td>
        </tr>
        <tr>
          <td class="text-center font-bold">30</td>
          <td class="font-mono text-center">1030</td>
          <td>Digimatic Micrometer Digital Screw Gauge (0-25mm, 0.001mm res) of MITUTOYO 293-821-30.</td>
          <td class="text-center font-bold">2.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">11,757.20</td>
          <td class="text-right font-mono font-bold">23,514.40</td>
        </tr>
        <tr>
          <td class="text-center font-bold">31</td>
          <td class="font-mono text-center">1031</td>
          <td>Supply of Dot Matrix Printer Epson LQ-300 / LX-300 (80 col, 9-pin serial/parallel).</td>
          <td class="text-center font-bold">5.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">11,700.00</td>
          <td class="text-right font-mono font-bold">58,500.00</td>
        </tr>
        <tr>
          <td class="text-center font-bold">32</td>
          <td class="font-mono text-center">1032</td>
          <td>Supply of Office Table 4x2 ft (18mm ply, 3 drawers) with heavy duty 'S' type chair (Godrej).</td>
          <td class="text-center font-bold">2.00</td>
          <td class="text-center">Set</td>
          <td class="text-right font-mono">9,145.50</td>
          <td class="text-right font-mono font-bold">18,291.00</td>
        </tr>
        <tr>
          <td class="text-center font-bold">33</td>
          <td class="font-mono text-center">1033</td>
          <td>Supply of Battery Charger 230V AC / 110V DC 30A per RDSO Spec \`IRS.S.86-2000 Amdt 1\`.</td>
          <td class="text-center font-bold">1.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">97,384.30</td>
          <td class="text-right font-mono font-bold">97,384.30</td>
        </tr>
        <tr>
          <td class="text-center font-bold">34</td>
          <td class="font-mono text-center">1034</td>
          <td>Supply of Godrej T-104 model Burglary Resistant Safe / Locker (IS:550 Class B).</td>
          <td class="text-center font-bold">1.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">26,739.70</td>
          <td class="text-right font-mono font-bold">26,739.70</td>
        </tr>
        <tr>
          <td class="text-center font-bold">35</td>
          <td class="font-mono text-center">1035</td>
          <td>Supply & erection of 15ft 4" GI pipe pole (\`IS:1230\`) with base plate (30x30x1cm) & 1:3:4 concrete base.</td>
          <td class="text-center font-bold">25.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">3,192.00</td>
          <td class="text-right font-mono font-bold">79,800.00</td>
        </tr>
        <tr>
          <td class="text-center font-bold">36</td>
          <td class="font-mono text-center">1036</td>
          <td>Supply of 9U Rack 19" Wall Mount with glass door, lock, power strip, cable organizer.</td>
          <td class="text-center font-bold">15.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">6,161.00</td>
          <td class="text-right font-mono font-bold">92,415.00</td>
        </tr>
        <tr>
          <td class="text-center font-bold">37</td>
          <td class="font-mono text-center">1037</td>
          <td>Supply of 6U Rack 19" Wall Mount with glass door, lock, power strip, cable organizer.</td>
          <td class="text-center font-bold">30.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">4,166.00</td>
          <td class="text-right font-mono font-bold">1,24,980.00</td>
        </tr>
        <tr>
          <td class="text-center font-bold">38</td>
          <td class="font-mono text-center">1038</td>
          <td>Supply of 42U Covered 19" Floor Standing Server/SDH Rack with PDU, DDF, ladder, DC panel.</td>
          <td class="text-center font-bold">1.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">40,466.00</td>
          <td class="text-right font-mono font-bold">40,466.00</td>
        </tr>
        <tr>
          <td class="text-center font-bold">39</td>
          <td class="font-mono text-center">1039</td>
          <td>Installation, testing & commissioning of 2U/3U/4U/6U/9U/12U 19" racks including accessories.</td>
          <td class="text-center font-bold">41.00</td>
          <td class="text-center">Nos.</td>
          <td class="text-right font-mono">504.00</td>
          <td class="text-right font-mono font-bold">20,664.00</td>
        </tr>
        <tr>
          <td class="text-center font-bold">40</td>
          <td class="font-mono text-center">1040</td>
          <td>Misc. Wiring Materials as per Annexure-"A" (Lump Sum Package - Detailed below).</td>
          <td class="text-center font-bold">1.00</td>
          <td class="text-center">LS</td>
          <td class="text-right font-mono">5,96,800.00</td>
          <td class="text-right font-mono font-bold">5,96,800.00</td>
        </tr>
        <tr style="background: var(--light-blue);">
          <td colspan="6" class="font-bold text-right" style="font-size: 7.2pt;">TOTAL ADVERTISED TENDER VALUE (SCHEDULE 1)</td>
          <td class="font-mono font-bold text-right" style="color: var(--navy); font-size: 7.6pt;">₹ 86,58,602.97</td>
        </tr>
      </tbody>
    </table>

    <!-- COMPLETE ANNEXURE A BREAKUP (ALL 6 ITEMS) -->
    <div style="font-size: 7.2pt; font-weight: 700; color: var(--navy); margin: 3px 0 2px 0;">Item 40 Breakup: Annexure-"A" (Misc. Wiring Materials)</div>
    <table class="custom-table" style="margin-bottom: 0;">
      <thead>
        <tr>
          <th style="width: 5%;">Sub #</th>
          <th style="width: 7%;">Code</th>
          <th style="width: 55%;">Sub-Item Description</th>
          <th style="width: 6%;">Qty</th>
          <th style="width: 7%;">Unit</th>
          <th style="width: 10%;">Rate (₹)</th>
          <th style="width: 10%;">Amount (₹)</th>
        </tr>
      </thead>
      <tbody>
        <tr>
          <td class="text-center">40.1</td><td class="font-mono text-center">1401</td>
          <td>Supply of 5m SC to SC Single Mode OFC Patch Cable</td>
          <td class="text-center">100</td><td class="text-center">Nos.</td><td class="text-right font-mono">203.00</td><td class="text-right font-mono">20,300.00</td>
        </tr>
        <tr>
          <td class="text-center">40.2</td><td class="font-mono text-center">1402</td>
          <td>Supply of 5m LC to SC Single Mode OFC Patch Cable</td>
          <td class="text-center">100</td><td class="text-center">Nos.</td><td class="text-right font-mono">205.00</td><td class="text-right font-mono">20,500.00</td>
        </tr>
        <tr>
          <td class="text-center">40.3</td><td class="font-mono text-center">1403</td>
          <td>Supply of STP CAT-6 Cable (\`TIA/EIA-568-B2-1\`)</td>
          <td class="text-center">2000</td><td class="text-center">Metre</td><td class="text-right font-mono">40.00</td><td class="text-right font-mono">80,000.00</td>
        </tr>
        <tr>
          <td class="text-center">40.4</td><td class="font-mono text-center">1404</td>
          <td>Supply of 3-Core 2.5 sq mm Multi-Strand Power Cable (\`IS 694:1990\`)</td>
          <td class="text-center">3000</td><td class="text-center">Metre</td><td class="text-right font-mono">64.00</td><td class="text-right font-mono">1,92,000.00</td>
        </tr>
        <tr>
          <td class="text-center">40.5</td><td class="font-mono text-center">1405</td>
          <td>Laying of UTP/STP CAT-6 & Power Cable in PVC Casing Capping with RJ-45</td>
          <td class="text-center">4000</td><td class="text-center">Metre</td><td class="text-right font-mono">50.00</td><td class="text-right font-mono">2,00,000.00</td>
        </tr>
        <tr>
          <td class="text-center">40.6</td><td class="font-mono text-center">1406</td>
          <td>Supply of UTP CAT-6 Cable 0.5mm Copper Conductor (TEC \`G/WIR 06/02\`)</td>
          <td class="text-center">4000</td><td class="text-center">Metre</td><td class="text-right font-mono">21.00</td><td class="text-right font-mono">84,000.00</td>
        </tr>
      </tbody>
    </table>
  </div>

  <div class="page-footer">
    <span>Indian Railways | East Central Railway — Sonpur Division (S&T)</span>
    <span>Tender No: S&T/SEE/E-OT/26-27/32</span>
    <span>Page 5</span>
  </div>
</div>

<div class="page-break"></div>

<!-- PAGE 6: TECHNICAL SPECIFICATION DEEP DIVE (CORE CARDS) -->
<div class="report-page">
  <div>
    <div class="section-header">
      <div style="display: flex; align-items: center;">
        <span class="section-number">07</span>
        <span class="section-title">Technical Deep Dive: Equipment Data Cards</span>
      </div>
      <span class="section-subtitle">Parameters, Certifications & Standards</span>
    </div>

    <div class="tech-card-grid">
      <!-- BULLET CAMERA -->
      <div class="tech-card">
        <div class="tech-card-header">
          <span class="tech-card-title">4MP IP Bullet Camera (Item 01)</span>
          <span class="badge badge-rites">RITES | Qty: 100</span>
        </div>
        <ul class="tech-card-list">
          <li><span class="tech-param">Sensor & Resolution</span><span class="tech-val">1/3" CMOS, 2560x1440 @ 25fps</span></li>
          <li><span class="tech-param">Optical & Low Light</span><span class="tech-val">4/6mm Fixed, 0.001 Lux @ F1.6</span></li>
          <li><span class="tech-param">Infra-Red Range</span><span class="tech-val">&ge;80m Built-in / 100m IR</span></li>
          <li><span class="tech-param">Weather / Impact</span><span class="tech-val">IP67 Enclosure / IK10 Vandal</span></li>
          <li><span class="tech-param">Lens Treatment</span><span class="tech-val">Anti-Fog Coating on Inside</span></li>
          <li><span class="tech-param">Compliance & Cert.</span><span class="tech-val">STQC, ONVIF, BIS-IS-13252, CE</span></li>
          <li><span class="tech-param">Approved Makes</span><span class="tech-val">Dahua / CP Plus / Hikvision</span></li>
        </ul>
      </div>

      <!-- PTZ CAMERA -->
      <div class="tech-card">
        <div class="tech-card-header">
          <span class="tech-card-title">Full HD PTZ Camera (Item 02)</span>
          <span class="badge badge-rdso">RDSO | Qty: 25</span>
        </div>
        <ul class="tech-card-list">
          <li><span class="tech-param">Standard / Clause</span><span class="tech-val">RDSO Spec 65/2021 Ver 6.0 Cl 7.0</span></li>
          <li><span class="tech-param">Resolution / FPS</span><span class="tech-val">Full HD 1920x1080 @ 25fps</span></li>
          <li><span class="tech-param">Edge Storage</span><span class="tech-val">128 GB or Higher MicroSD Card</span></li>
          <li><span class="tech-param">Pan / Tilt / Zoom</span><span class="tech-val">360° Endless Pan, Motorized Zoom</span></li>
          <li><span class="tech-param">Accessories</span><span class="tech-val">Outdoor Housing & Mounts incl.</span></li>
          <li><span class="tech-param">Approved Makes</span><span class="tech-val">OBSBOT Tiny / CP Plus / Hikvision</span></li>
        </ul>
      </div>

      <!-- 32-CH NVR -->
      <div class="tech-card">
        <div class="tech-card-header">
          <span class="tech-card-title">32-Channel NVR (Item 03)</span>
          <span class="badge badge-rdso">RDSO | Qty: 05</span>
        </div>
        <ul class="tech-card-list">
          <li><span class="tech-param">Standard / Clause</span><span class="tech-val">RDSO Spec 65/2021 Ver 6.0 Cl 10.2</span></li>
          <li><span class="tech-param">SATA Interfaces</span><span class="tech-val">&ge;8 SATA ports (&ge;10TB each)</span></li>
          <li><span class="tech-param">RAID Support</span><span class="tech-val">Hardware RAID 5 / RAID 6</span></li>
          <li><span class="tech-param">Licenses Included</span><span class="tech-val">32 Recording + Client VMS Lic.</span></li>
          <li><span class="tech-param">Brand Rule</span><span class="tech-val" style="color: var(--critical-red);">MANDATORY SAME MAKE AS CAMERAS</span></li>
          <li><span class="tech-param">Approved Makes</span><span class="tech-val">Prama Hikvision / CP Plus / Dahua</span></li>
        </ul>
      </div>

      <!-- SURVEILLANCE HDD -->
      <div class="tech-card">
        <div class="tech-card-header">
          <span class="tech-card-title">4TB Surveillance HDD (Item 04)</span>
          <span class="badge badge-rites">RITES | Qty: 20</span>
        </div>
        <ul class="tech-card-list">
          <li><span class="tech-param">Form Factor / Capacity</span><span class="tech-val">3.5" SATA-III 6Gb/s, 4TB</span></li>
          <li><span class="tech-param">Workload Rating</span><span class="tech-val">&ge;180 TB/Year Continuous</span></li>
          <li><span class="tech-param">Buffer / MTBF</span><span class="tech-val">&ge;128 MB Cache, &ge;1,000,000 Hrs</span></li>
          <li><span class="tech-param">Duty Cycle</span><span class="tech-val">24x7 Continuous Surveillance</span></li>
          <li><span class="tech-param">Warranty</span><span class="tech-val">3 Years Onsite OEM Warranty</span></li>
          <li><span class="tech-param">Approved Makes</span><span class="tech-val">Seagate Surveillance / WD Purple</span></li>
        </ul>
      </div>

      <!-- PC WORKSTATION -->
      <div class="tech-card">
        <div class="tech-card-header">
          <span class="tech-card-title">PC Workstation (Item 05)</span>
          <span class="badge badge-rites">RITES | Qty: 02</span>
        </div>
        <ul class="tech-card-list">
          <li><span class="tech-param">Standard / Clause</span><span class="tech-val">RDSO Spec 65/2021 Ver 6.0 Cl 11.0</span></li>
          <li><span class="tech-param">CPU Architecture</span><span class="tech-val">x86 Intel/AMD &ge;4C/8T &ge;3.0 GHz</span></li>
          <li><span class="tech-param">RAM & Storage</span><span class="tech-val">16GB DDR4, 2x 500GB RAID 0/1</span></li>
          <li><span class="tech-param">Graphics Card</span><span class="tech-val">4GB NVIDIA Quadro / Radeon Pro</span></li>
          <li><span class="tech-param">Monitor</span><span class="tech-val">24" / 28" 4K UHD LED Display</span></li>
          <li><span class="tech-param">Approved Makes</span><span class="tech-val">HP Z2 / Dell Precision / ThinkStation</span></li>
        </ul>
      </div>

      <!-- 55" LED DISPLAY -->
      <div class="tech-card">
        <div class="tech-card-header">
          <span class="tech-card-title">55" Commercial LED Display (Item 06)</span>
          <span class="badge badge-rites">RITES | Qty: 05</span>
        </div>
        <ul class="tech-card-list">
          <li><span class="tech-param">Screen / Resolution</span><span class="tech-val">55" Direct LED Backlit, 1080p FHD</span></li>
          <li><span class="tech-param">Brightness / Contrast</span><span class="tech-val">350 cd/m², 1100:1 Contrast</span></li>
          <li><span class="tech-param">Operating Hours / Life</span><span class="tech-val">24x7 Rated, &ge;50,000 Hours</span></li>
          <li><span class="tech-param">Video Inputs</span><span class="tech-val">2x HDMI 2.0, 1x DVI-D, 1x DP, VGA</span></li>
          <li><span class="tech-param">Warranty</span><span class="tech-val">3 Years Onsite OEM Warranty</span></li>
          <li><span class="tech-param">Approved Makes</span><span class="tech-val">LG / Samsung / Sony Commercial</span></li>
        </ul>
      </div>

      <!-- 24-PORT SWITCH -->
      <div class="tech-card">
        <div class="tech-card-header">
          <span class="tech-card-title">24-Port L2 Core Switch (Item 07)</span>
          <span class="badge badge-rites">RITES | Qty: 10</span>
        </div>
        <ul class="tech-card-list">
          <li><span class="tech-param">Standard / Clause</span><span class="tech-val">RDSO Spec 65/2021 Ver 6.0 Cl 14.0(II)</span></li>
          <li><span class="tech-param">Port Density</span><span class="tech-val">24x 10/100/1000T + 4x 1G SFP+</span></li>
          <li><span class="tech-param">Switching Capacity</span><span class="tech-val">&ge;56 Gbps, &ge;41.7 Mpps Forwarding</span></li>
          <li><span class="tech-param">Power Supply</span><span class="tech-val">Dual Redundant 100-240V AC PSU</span></li>
          <li><span class="tech-param">Mandatory TTP</span><span class="tech-val" style="color: var(--critical-red);">TTP Portal Registered by Bid Closing</span></li>
          <li><span class="tech-param">Approved Makes</span><span class="tech-val">Cisco / Juniper / Nokia / Allied Telesis</span></li>
        </ul>
      </div>

      <!-- 8+2 POE SWITCH -->
      <div class="tech-card">
        <div class="tech-card-header">
          <span class="tech-card-title">8+2 Port PoE Field Switch (Item 08)</span>
          <span class="badge badge-rdso">RDSO | Qty: 50</span>
        </div>
        <ul class="tech-card-list">
          <li><span class="tech-param">Standard / Clause</span><span class="tech-val">RDSO Spec 65/2021 Ver 6.0 Cl 14.0(III)</span></li>
          <li><span class="tech-param">Port Density</span><span class="tech-val">8x 10/100 PoE + 2x 1000Base-X SFP</span></li>
          <li><span class="tech-param">PoE Power Budget</span><span class="tech-val">&ge;120W (IEEE 802.3af/at)</span></li>
          <li><span class="tech-param">Surge Protection</span><span class="tech-val">2kV per IEC/EN 61000-4-5</span></li>
          <li><span class="tech-param">Switching Fabric</span><span class="tech-val">&ge;20 Gbps, 14.88 Mpps Forwarding</span></li>
          <li><span class="tech-param">Approved Makes</span><span class="tech-val">Cisco / HP / Aruba / Juniper / Extreme</span></li>
        </ul>
      </div>
    </div>
  </div>

  <div class="page-footer">
    <span>Indian Railways | East Central Railway — Sonpur Division (S&T)</span>
    <span>Tender No: S&T/SEE/E-OT/26-27/32</span>
    <span>Page 6</span>
  </div>
</div>

<div class="page-break"></div>

<!-- PAGE 7: ELIGIBILITY CRITERIA & FINANCIAL UDIN COMPLIANCE -->
<div class="report-page">
  <div>
    <div class="section-header">
      <div style="display: flex; align-items: center;">
        <span class="section-number">08</span>
        <span class="section-title">Eligibility Criteria Analysis</span>
      </div>
      <span class="section-subtitle">Technical, Financial & Mandatory UDIN Mandates</span>
    </div>

    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 8px; margin-bottom: 6px;">
      <!-- TECHNICAL ELIGIBILITY -->
      <div style="background: var(--white); border: 1px solid var(--border-grey); border-radius: 5px; padding: 6px; border-top: 3px solid var(--steel-blue);">
        <div style="font-weight: 700; color: var(--navy); font-size: 7.5pt; margin-bottom: 3px;">1. TECHNICAL ELIGIBILITY (Clause 10.1)</div>
        <p style="font-size: 6.4pt; color: var(--slate); margin-bottom: 3px;">Must have completed in last 7 years ending 31.07.2026 any one of the following:</p>
        
        <table class="custom-table" style="margin-bottom: 3px;">
          <tr>
            <th>Option</th>
            <th>Required Completed Works</th>
            <th>Min Value Each (₹)</th>
          </tr>
          <tr>
            <td class="font-bold text-center">A</td>
            <td>Three Similar Works (30% each)</td>
            <td class="font-mono font-bold">₹ 25,97,580.89</td>
          </tr>
          <tr>
            <td class="font-bold text-center">B</td>
            <td>Two Similar Works (40% each)</td>
            <td class="font-mono font-bold">₹ 34,63,441.19</td>
          </tr>
          <tr>
            <td class="font-bold text-center">C</td>
            <td>One Similar Work (60%)</td>
            <td class="font-mono font-bold" style="color: var(--railway-red);">₹ 51,95,161.78</td>
          </tr>
        </table>

        <div style="background: var(--light-blue); padding: 3px 5px; border-radius: 3px; font-size: 6.2pt; color: #1E3A8A;">
          <strong>Definition of Similar Work:</strong> "Any work involving networking system using switches/ routers//Wi-fi/IP based CCTV in any government organization/PSU."
        </div>
      </div>

      <!-- FINANCIAL ELIGIBILITY -->
      <div style="background: var(--white); border: 1px solid var(--border-grey); border-radius: 5px; padding: 6px; border-top: 3px solid var(--success-green);">
        <div style="font-weight: 700; color: var(--navy); font-size: 7.5pt; margin-bottom: 3px;">2. FINANCIAL TURNOVER (Clause 10.2)</div>
        <p style="font-size: 6.4pt; color: var(--slate); margin-bottom: 3px;">Minimum average annual contractual turnover formula:</p>

        <div style="background: var(--light-grey); padding: 4px; border-radius: 3px; font-size: 6.2pt; font-family: 'JetBrains Mono', monospace; margin-bottom: 3px;">
          Required Turnover = min(V/N, V)<br>
          V = ₹ 86,58,602.97 (₹ 0.86586 Cr)<br>
          N = 0.5 Years (6 Months)<br>
          V/N = ₹ 1.73172 Cr | V = ₹ 0.86586 Cr<br>
          <strong>Mandatory Threshold = ₹ 86,58,602.97</strong>
        </div>

        <p style="font-size: 6.2pt; color: var(--slate);">
          Calculated as average of total contractual payments in previous 3 financial years (2023-24, 2024-25, 2025-26) as per audited balance sheets.
        </p>
      </div>
    </div>

    <div class="callout danger">
      <div class="callout-title">🚨 ZERO TOLERANCE: MANDATORY ICAI UDIN REQUIREMENT</div>
      All Balance Sheets, CA Certificates (Annexure-VIB), and financial credential documents attested by Chartered Accountants <strong>MUST BEAR A VALID UNIQUE DOCUMENT IDENTIFICATION NUMBER (UDIN)</strong>. 
      <br><strong>Tender Clause 10.2 Explicit Warning:</strong> <em>"Falling which the offer shall be considered as incomplete and will be Summarily rejected without any further reference."</em>
    </div>

    <div class="section-header">
      <div style="display: flex; align-items: center;">
        <span class="section-number">09</span>
        <span class="section-title">Can My Company Bid? Self-Assessment</span>
      </div>
      <span class="section-subtitle">Bidder Pre-Qualification Verification Matrix</span>
    </div>

    <table class="custom-table">
      <thead>
        <tr>
          <th style="width: 25%;">Evaluation Parameter</th>
          <th style="width: 30%;">Tender Specification</th>
          <th style="width: 30%;">Mandatory Evidence Document</th>
          <th style="width: 15%;" class="text-center">Status</th>
        </tr>
      </thead>
      <tbody>
        <tr>
          <td class="font-bold">Similar Technical Work</td>
          <td>Govt/PSU Work: 1x ₹51.95L / 2x ₹34.63L / 3x ₹25.98L</td>
          <td>LOA + Agreement + Final Paid Bill Copy</td>
          <td class="text-center"><span class="badge badge-success">✓ MANDATORY</span></td>
        </tr>
        <tr>
          <td class="font-bold">Average Annual Turnover</td>
          <td>Average &ge; ₹ 86,58,602.97 in last 3 FYs</td>
          <td>Audited Balance Sheets + Annexure-VIB (<strong>WITH UDIN</strong>)</td>
          <td class="text-center"><span class="badge badge-success">✓ MANDATORY</span></td>
        </tr>
        <tr>
          <td class="font-bold">Tender-Specific OEM MAF</td>
          <td>Items 1 to 8 Authorizations from OEMs</td>
          <td>MAF letters on OEM letterhead for this tender</td>
          <td class="text-center"><span class="badge badge-success">✓ MANDATORY</span></td>
        </tr>
        <tr>
          <td class="font-bold">Single-Make Camera & NVR</td>
          <td>Items 1, 2 (Cameras) & Item 3 (NVR) identical brand</td>
          <td>Datasheets confirming same OEM brand</td>
          <td class="text-center"><span class="badge badge-success">✓ MANDATORY</span></td>
        </tr>
        <tr>
          <td class="font-bold">Switch TTP Registration</td>
          <td>Registered on National TTP Portal</td>
          <td>Certificate of registration on TTP portal</td>
          <td class="text-center"><span class="badge badge-success">✓ MANDATORY</span></td>
        </tr>
        <tr>
          <td class="font-bold">Earnest Money (EMD)</td>
          <td>₹ 1,73,200.00 online via IREPS</td>
          <td>IREPS Payment Gateway transaction receipt</td>
          <td class="text-center"><span class="badge badge-success">✓ MANDATORY</span></td>
        </tr>
      </tbody>
    </table>
  </div>

  <div class="page-footer">
    <span>Indian Railways | East Central Railway — Sonpur Division (S&T)</span>
    <span>Tender No: S&T/SEE/E-OT/26-27/32</span>
    <span>Page 7</span>
  </div>
</div>

<div class="page-break"></div>

<!-- PAGE 8: CONTRACTOR RISK ZONE & CABLE DAMAGE PENALTIES -->
<div class="report-page">
  <div>
    <div class="section-header">
      <div style="display: flex; align-items: center;">
        <span class="section-number">10</span>
        <span class="section-title">⚠ Contractor Risk Zone & Mitigations</span>
      </div>
      <span class="section-subtitle">Comprehensive Project Risk Matrix</span>
    </div>

    <table class="custom-table">
      <thead>
        <tr>
          <th style="width: 22%;">Risk Event</th>
          <th style="width: 14%;">Clause Ref</th>
          <th style="width: 28%;">Operational / Financial Impact</th>
          <th style="width: 10%;" class="text-center">Severity</th>
          <th style="width: 26%;">Mitigation Action</th>
        </tr>
      </thead>
      <tbody>
        <tr>
          <td class="font-bold">Railway Cable Damage during Trenching</td>
          <td>ECR JPO 2024 (Pages 72-74)</td>
          <td>Heavy financial penalties (up to ₹1.50 Lakh per cut) + potential RPF criminal FIR under Railways Act.</td>
          <td class="text-center"><span class="badge badge-danger">🔴 HIGH</span></td>
          <td>Mandatory "Call Before U Dig" (CBuD) usage, joint survey with SSE/Tele, and manual digging near tracks.</td>
        </tr>
        <tr>
          <td class="font-bold">Missing UDIN on CA Certificates</td>
          <td>Clause 10.2 (Page 6 & 9)</td>
          <td>Summary rejection of tender offer without any correspondence or opportunity to rectify.</td>
          <td class="text-center"><span class="badge badge-danger">🔴 HIGH</span></td>
          <td>Verify all CA documents have active, verifiable ICAI UDINs prior to uploading to IREPS.</td>
        </tr>
        <tr>
          <td class="font-bold">Missing OEM Authorization (Items 1-8)</td>
          <td>Special Cl 2.1 (Page 21 & 99)</td>
          <td>Instant technical disqualification for non-compliance with MAF requirements.</td>
          <td class="text-center"><span class="badge badge-danger">🔴 HIGH</span></td>
          <td>Secure tender-specific MAFs from CP Plus / Hikvision / Cisco / Tejas / APC before bidding.</td>
        </tr>
        <tr>
          <td class="font-bold">Fixed Price Exposure (No PVC)</td>
          <td>Clause 9 & 25 (Page 23 & 43)</td>
          <td>Contractor absorbs 100% of material price surges and currency fluctuations during 6-month term.</td>
          <td class="text-center"><span class="badge badge-warning">🟠 MED</span></td>
          <td>Obtain back-to-back 6-month price freeze agreements from primary equipment distributors.</td>
        </tr>
        <tr>
          <td class="font-bold">Warranty MTTR Failure Penalties</td>
          <td>Tech Scope Cl 19 (Page 96)</td>
          <td>4-Hour MTTR for major breakdowns; failure risks forfeiture of 5% Security Deposit.</td>
          <td class="text-center"><span class="badge badge-warning">🟠 MED</span></td>
          <td>Station local resident engineer at Barauni/Sonpur with critical spares depot in India.</td>
        </tr>
      </tbody>
    </table>

    <div class="section-header">
      <div style="display: flex; align-items: center;">
        <span class="section-number">11</span>
        <span class="section-title">ECR Joint Procedure Order (JPO) Cable Cut Penalties</span>
      </div>
      <span class="section-subtitle">Authority: PCSTE/ECR/HJP JPO No. 09/2024 (Pages 72–74)</span>
    </div>

    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 8px;">
      <div>
        <table class="custom-table">
          <thead>
            <tr>
              <th>Type of Cable Damaged</th>
              <th class="text-right">Penalty per Location (₹)</th>
            </tr>
          </thead>
          <tbody>
            <tr>
              <td class="font-bold">Both OFC & Quad Cable Damaged</td>
              <td class="text-right font-mono font-bold" style="color: var(--critical-red);">₹ 1,50,000.00</td>
            </tr>
            <tr>
              <td class="font-bold">Only Optical Fibre Cable (OFC)</td>
              <td class="text-right font-mono font-bold" style="color: var(--critical-red);">₹ 1,25,000.00</td>
            </tr>
            <tr>
              <td class="font-bold">Only Quad Cable or Signalling Cable</td>
              <td class="text-right font-mono font-bold" style="color: var(--warning-amber);">₹ 1,00,000.00</td>
            </tr>
            <tr>
              <td class="font-bold">Electrical Power Cable</td>
              <td class="text-right font-mono font-bold" style="color: var(--warning-amber);">₹ 1,00,000.00</td>
            </tr>
            <tr>
              <td class="font-bold">Telecom PIJF Cable</td>
              <td class="text-right font-mono font-bold">₹ 50,000.00</td>
            </tr>
          </tbody>
        </table>
      </div>
      <div>
        <div class="callout warning" style="font-size: 6.5pt;">
          <div class="callout-title" style="font-size: 7.2pt;">Mandatory JPO Safeguards:</div>
          1. <strong>Joint Survey & Sketch Plan:</strong> Trenching must NOT begin without a signed joint sketch plan between S&T, Electrical, and Executing agencies.<br>
          2. <strong>Lime Marking:</strong> Exact cable alignment must be marked with lime powder.<br>
          3. <strong>Track Clearance:</strong> Vehicles must maintain 6.0m clearance from track center (minimum 3.5m strictly in presence of Railway Trackman flagman).<br>
          4. <strong>RPF Action:</strong> Careless cuts without permission lead to RPF FIRs under Railway Act.
        </div>
      </div>
    </div>
  </div>

  <div class="page-footer">
    <span>Indian Railways | East Central Railway — Sonpur Division (S&T)</span>
    <span>Tender No: S&T/SEE/E-OT/26-27/32</span>
    <span>Page 8</span>
  </div>
</div>

<div class="page-break"></div>

<!-- PAGE 9: COMMERCIAL, PAYMENT TERMS & TOP 20 DIRECTIVES -->
<div class="report-page">
  <div>
    <div class="section-header">
      <div style="display: flex; align-items: center;">
        <span class="section-number">12</span>
        <span class="section-title">Commercial Framework & Payment Terms</span>
      </div>
      <span class="section-subtitle">S&T 90-5-5 Staged Milestone Disbursement (Clause 3)</span>
    </div>

    <table class="custom-table" style="margin-bottom: 6px;">
      <thead>
        <tr>
          <th style="width: 25%;">Execution Stage</th>
          <th style="width: 25%;" class="text-center">Pure Supply Items</th>
          <th style="width: 25%;" class="text-center">Supply & Installation Items</th>
          <th style="width: 25%;" class="text-center">Pure Execution / Civil Items</th>
        </tr>
      </thead>
      <tbody>
        <tr>
          <td class="font-bold">Stage 1: After Supply of Items at Depot</td>
          <td class="text-center font-bold" style="color: var(--success-green);">90%</td>
          <td class="text-center">--</td>
          <td class="text-center">--</td>
        </tr>
        <tr>
          <td class="font-bold">Stage 2: After Installation & Testing</td>
          <td class="text-center">--</td>
          <td class="text-center font-bold" style="color: var(--success-green);">90%</td>
          <td class="text-center font-bold" style="color: var(--success-green);">90%</td>
        </tr>
        <tr>
          <td class="font-bold">Stage 3: Station Commissioning (PAC)</td>
          <td class="text-center font-bold">5%</td>
          <td class="text-center font-bold">5%</td>
          <td class="text-center font-bold">5%</td>
        </tr>
        <tr>
          <td class="font-bold">Stage 4: Final Bill & Contract Completion</td>
          <td class="text-center font-bold">5%</td>
          <td class="text-center font-bold">5%</td>
          <td class="text-center font-bold">5%</td>
        </tr>
      </tbody>
    </table>

    <div class="section-header">
      <div style="display: flex; align-items: center;">
        <span class="section-number">13</span>
        <span class="section-title">Top 20 Critical Directives for Bidder</span>
      </div>
      <span class="section-subtitle">Executive Compliance Checklist</span>
    </div>

    <div style="display: grid; grid-template-columns: repeat(2, 1fr); gap: 4.5px; font-size: 6.5pt;">
      <div style="background: var(--white); border: 1px solid var(--border-grey); padding: 3.5px 6px; border-radius: 3px;">
        <strong>01. Closing Deadline:</strong> 22/09/2026 @ 12:00 PM on IREPS portal.
      </div>
      <div style="background: var(--white); border: 1px solid var(--border-grey); padding: 3.5px 6px; border-radius: 3px;">
        <strong>02. EMD Submission:</strong> ₹ 1,73,200.00 strictly via IREPS gateway.
      </div>
      <div style="background: var(--white); border: 1px solid var(--border-grey); padding: 3.5px 6px; border-radius: 3px;">
        <strong>03. Mandatory UDIN:</strong> CA turnover sheets must carry valid ICAI UDIN.
      </div>
      <div style="background: var(--white); border: 1px solid var(--border-grey); padding: 3.5px 6px; border-radius: 3px;">
        <strong>04. Similar Work:</strong> Networking / IP-CCTV in Govt/PSU in last 7 yrs.
      </div>
      <div style="background: var(--white); border: 1px solid var(--border-grey); padding: 3.5px 6px; border-radius: 3px;">
        <strong>05. Turnover Value:</strong> Average &ge; ₹ 86,58,602.97 in last 3 FYs.
      </div>
      <div style="background: var(--white); border: 1px solid var(--border-grey); padding: 3.5px 6px; border-radius: 3px;">
        <strong>06. OEM MAFs:</strong> Tender-specific MAF required for Items 1 to 8.
      </div>
      <div style="background: var(--white); border: 1px solid var(--border-grey); padding: 3.5px 6px; border-radius: 3px;">
        <strong>07. Single Make Camera-NVR:</strong> Cameras and NVR MUST be same make.
      </div>
      <div style="background: var(--white); border: 1px solid var(--border-grey); padding: 3.5px 6px; border-radius: 3px;">
        <strong>08. Single Make Switches:</strong> Switches & SFPs must be from same OEM.
      </div>
      <div style="background: var(--white); border: 1px solid var(--border-grey); padding: 3.5px 6px; border-radius: 3px;">
        <strong>09. TTP Registration:</strong> Switches must be registered on TTP portal.
      </div>
      <div style="background: var(--white); border: 1px solid var(--border-grey); padding: 3.5px 6px; border-radius: 3px;">
        <strong>10. Camera Certs:</strong> STQC compliant & ONVIF Profile S/G certified.
      </div>
      <div style="background: var(--white); border: 1px solid var(--border-grey); padding: 3.5px 6px; border-radius: 3px;">
        <strong>11. No PVC Clause:</strong> Firm price contract; no cost escalation allowed.
      </div>
      <div style="background: var(--white); border: 1px solid var(--border-grey); padding: 3.5px 6px; border-radius: 3px;">
        <strong>12. 6-Month Period:</strong> Reckoned strictly from date of LOA.
      </div>
      <div style="background: var(--white); border: 1px solid var(--border-grey); padding: 3.5px 6px; border-radius: 3px;">
        <strong>13. Cable Damage JPO:</strong> Penalties up to ₹ 1.5L per cable damage.
      </div>
      <div style="background: var(--white); border: 1px solid var(--border-grey); padding: 3.5px 6px; border-radius: 3px;">
        <strong>14. RDSO / RITES:</strong> Factory inspection mandatory before site delivery.
      </div>
      <div style="background: var(--white); border: 1px solid var(--border-grey); padding: 3.5px 6px; border-radius: 3px;">
        <strong>15. RITES Charges:</strong> Contractor pays 1% RITES fee on inspected items.
      </div>
      <div style="background: var(--white); border: 1px solid var(--border-grey); padding: 3.5px 6px; border-radius: 3px;">
        <strong>16. 4-Hr UPS Backup:</strong> 5 KVA UPS requires 19,200 VAH battery bank.
      </div>
      <div style="background: var(--white); border: 1px solid var(--border-grey); padding: 3.5px 6px; border-radius: 3px;">
        <strong>17. Ring Earth:</strong> Earth resistance must be &le; 1.0 Ohm.
      </div>
      <div style="background: var(--white); border: 1px solid var(--border-grey); padding: 3.5px 6px; border-radius: 3px;">
        <strong>18. No JV / Consortium:</strong> 100% single entity bidding required.
      </div>
      <div style="background: var(--white); border: 1px solid var(--border-grey); padding: 3.5px 6px; border-radius: 3px;">
        <strong>19. 24x7 SLA:</strong> 4-hr MTTR for major faults, 24-hr for minor faults.
      </div>
      <div style="background: var(--white); border: 1px solid var(--border-grey); padding: 3.5px 6px; border-radius: 3px;">
        <strong>20. 5% PG Timeline:</strong> Submit within 21 days of LOA (max 60 days).
      </div>
    </div>
  </div>

  <div class="page-footer">
    <span>Indian Railways | East Central Railway — Sonpur Division (S&T)</span>
    <span>Tender No: S&T/SEE/E-OT/26-27/32</span>
    <span>Page 9</span>
  </div>
</div>

<div class="page-break"></div>

<!-- PAGE 10: DOCUMENT CROSS-CHECK & SOURCE MAP -->
<div class="report-page">
  <div>
    <div class="section-header">
      <div style="display: flex; align-items: center;">
        <span class="section-number">14</span>
        <span class="section-title">Document Cross-Check & Variations</span>
      </div>
      <span class="section-subtitle">Comparative Audit Across 3 Source PDFs</span>
    </div>

    <table class="custom-table" style="margin-bottom: 5px;">
      <thead>
        <tr>
          <th style="width: 18%;">Parameter</th>
          <th style="width: 18%;">Doc 1 (IREPS Summary)</th>
          <th style="width: 22%;">Doc 2 (Full Tender Doc)</th>
          <th style="width: 18%;">Doc 3 (Tender Notice)</th>
          <th style="width: 24%;">Audit Status & Guidance</th>
        </tr>
      </thead>
      <tbody>
        <tr>
          <td class="font-bold">Tender No.</td>
          <td class="font-mono">SandT-SEE-E-OT-26-27-32</td>
          <td class="font-mono">S&T/SEE/E-OT/26-27/32</td>
          <td class="font-mono">S&T/SEE/E-OT/26-27/32</td>
          <td><span class="badge badge-success">CONFIRMED</span> Portal vs manual slash notation.</td>
        </tr>
        <tr>
          <td class="font-bold">Advertised Cost</td>
          <td class="font-mono">₹ 86,58,602.97</td>
          <td class="font-mono">₹ 86,58,602.97</td>
          <td class="font-mono">₹ 86,58,602.97</td>
          <td><span class="badge badge-success">IDENTICAL</span> 100% verified across all docs.</td>
        </tr>
        <tr>
          <td class="font-bold">EMD Amount</td>
          <td class="font-mono">₹ 1,73,200.00</td>
          <td class="font-mono">₹ 1,73,200.00</td>
          <td class="font-mono">₹ 1,73,200.00</td>
          <td><span class="badge badge-success">IDENTICAL</span> 2.0% rounded per GCC.</td>
        </tr>
        <tr>
          <td class="font-bold">Completion Period</td>
          <td>6 Months</td>
          <td>Six (06) Months</td>
          <td>06 (Six) Month from LOA</td>
          <td><span class="badge badge-success">CONFIRMED</span> 6 Months from LOA date.</td>
        </tr>
        <tr>
          <td class="font-bold">Closing Date & Time</td>
          <td>22/09/2026 @ 12:00</td>
          <td>22.09.2026 up to 12.00 Hrs</td>
          <td>22.09.2026 upto 12.00 hrs</td>
          <td><span class="badge badge-success">CONFIRMED</span> Closing 12:00, Opening 12:30.</td>
        </tr>
        <tr>
          <td class="font-bold">Item 33 Inspection</td>
          <td>Consignee (Page 4)</td>
          <td>Consignee (p.133) vs RDSO (p.119)</td>
          <td>Not specified</td>
          <td><span class="badge badge-warning">REQUIRES CLARIFICATION</span> Source from RDSO-approved firm.</td>
        </tr>
      </tbody>
    </table>

    <div class="section-header">
      <div style="display: flex; align-items: center;">
        <span class="section-number">15</span>
        <span class="section-title">Traceability Source Map</span>
      </div>
      <span class="section-subtitle">Section-by-Section Verification Audit</span>
    </div>

    <table class="custom-table" style="margin-bottom: 0;">
      <thead>
        <tr>
          <th style="width: 25%;">Report Section</th>
          <th style="width: 35%;">Source Document Reference</th>
          <th style="width: 15%;" class="text-center">Page Reference</th>
          <th style="width: 25%;">Audit Verification</th>
        </tr>
      </thead>
      <tbody>
        <tr>
          <td class="font-bold">Tender Metadata & NIT</td>
          <td>Doc 1 (Header), Doc 2 (Cover & Top Sheet), Doc 3</td>
          <td class="text-center font-mono">Doc 2: p.1,3,4</td>
          <td>Fully verified against IREPS system.</td>
        </tr>
        <tr>
          <td class="font-bold">Complete BOQ & Rates</td>
          <td>Doc 1 (Schedule 1), Doc 2 (Schedule of Works)</td>
          <td class="text-center font-mono">Doc 2: p.130–135</td>
          <td>40 line items + Annexure-A verified.</td>
        </tr>
        <tr>
          <td class="font-bold">Technical Specifications</td>
          <td>Doc 2 (Telecom Technical Specifications)</td>
          <td class="text-center font-mono">Doc 2: p.100–129</td>
          <td>All equipment cards cross-verified.</td>
        </tr>
        <tr>
          <td class="font-bold">Eligibility & UDIN Rule</td>
          <td>Doc 1 (Clause 4), Doc 2 (Clause 10 & ITT)</td>
          <td class="text-center font-mono">Doc 2: p.8–10, 21</td>
          <td>30/40/60% & UDIN rules confirmed.</td>
        </tr>
        <tr>
          <td class="font-bold">Cable Damage JPO Penalties</td>
          <td>Doc 2 (ECR JPO No. ECR/HQ/JPO/efile 261966)</td>
          <td class="text-center font-mono">Doc 2: p.72–74</td>
          <td>Penalty structure verified verbatim.</td>
        </tr>
        <tr>
          <td class="font-bold">Payment Terms (90-5-5)</td>
          <td>Doc 2 (Special Conditions of Contract)</td>
          <td class="text-center font-mono">Doc 2: p.21–23</td>
          <td>Staged disbursement rules verified.</td>
        </tr>
      </tbody>
    </table>

    <div style="text-align: center; margin-top: 10px; font-weight: 700; color: var(--navy); font-size: 7.5pt;">
      *** END OF MASTER TENDER INTELLIGENCE REPORT ***
    </div>
  </div>

  <div class="page-footer">
    <span>Indian Railways | East Central Railway — Sonpur Division (S&T)</span>
    <span>Tender No: S&T/SEE/E-OT/26-27/32</span>
    <span>Page 10</span>
  </div>
</div>

</body>
</html>`;

const htmlFilePath = 'C:/Users/prati/Desktop/Indian_Railways_Tender_Intelligence_Report_GHZ.html';
const pdfFilePath = 'C:/Users/prati/Desktop/Indian_Railways_Tender_Intelligence_Report_GHZ.pdf';

fs.writeFileSync(htmlFilePath, htmlContent, 'utf8');

try {
  const chromePath = 'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe';
  const command = `"${chromePath}" --headless=new --disable-gpu --no-pdf-header-footer --print-to-pdf="${pdfFilePath}" "${htmlFilePath}"`;
  execSync(command);
  console.log('PDF Compiled Successfully! Target Path: ' + pdfFilePath);
  console.log('File size: ' + fs.statSync(pdfFilePath).size + ' bytes');
} catch (err) {
  console.error('Error generating PDF:', err);
}
