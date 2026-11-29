const fs = require('fs');
const path = require('path');

const outDir = path.join(__dirname, 'visuals');
if (!fs.existsSync(outDir)) fs.mkdirSync(outDir);

function writeSvg(name, content) {
    fs.writeFileSync(path.join(outDir, name + '.svg'), content);
}

// 1. Dual-Plane Architecture
writeSvg('fig1_dual_plane', `
<svg width="800" height="400" xmlns="http://www.w3.org/2000/svg">
  <rect width="800" height="400" fill="#f8f9fa"/>
  <rect x="50" y="50" width="300" height="300" fill="#e3f2fd" stroke="#1e88e5" stroke-width="2"/>
  <text x="200" y="80" font-family="Times New Roman" font-size="16" font-weight="bold" text-anchor="middle">Deterministic Plane</text>
  <rect x="70" y="100" width="260" height="60" fill="#fff" stroke="#90caf9"/>
  <text x="200" y="135" font-family="Times New Roman" font-size="14" text-anchor="middle">Authoritative Ledger (ACID)</text>
  <rect x="70" y="180" width="260" height="60" fill="#fff" stroke="#90caf9"/>
  <text x="200" y="215" font-family="Times New Roman" font-size="14" text-anchor="middle">Mathematical Engines</text>
  <rect x="70" y="260" width="260" height="60" fill="#fff" stroke="#90caf9"/>
  <text x="200" y="295" font-family="Times New Roman" font-size="14" text-anchor="middle">Intervention State Machine</text>

  <rect x="450" y="50" width="300" height="300" fill="#f3e5f5" stroke="#8e24aa" stroke-width="2"/>
  <text x="600" y="80" font-family="Times New Roman" font-size="16" font-weight="bold" text-anchor="middle">Advisory Plane</text>
  <rect x="470" y="100" width="260" height="60" fill="#fff" stroke="#ce93d8"/>
  <text x="600" y="135" font-family="Times New Roman" font-size="14" text-anchor="middle">Conversational Interface</text>
  <rect x="470" y="180" width="260" height="60" fill="#fff" stroke="#ce93d8"/>
  <text x="600" y="215" font-family="Times New Roman" font-size="14" text-anchor="middle">Pre-Retrieval Scoping</text>
  <rect x="470" y="260" width="260" height="60" fill="#fff" stroke="#ce93d8"/>
  <text x="600" y="295" font-family="Times New Roman" font-size="14" text-anchor="middle">Vector Search and Generation</text>

  <line x1="350" y1="200" x2="450" y2="200" stroke="#333" stroke-width="2" stroke-dasharray="5,5"/>
  <text x="400" y="190" font-family="Times New Roman" font-size="12" text-anchor="middle">Read-Only</text>
</svg>
`);

// 2. Data Flow
writeSvg('fig2_data_flow', `
<svg width="800" height="300" xmlns="http://www.w3.org/2000/svg">
  <rect width="800" height="300" fill="#ffffff"/>
  <rect x="20" y="100" width="120" height="60" fill="#eeeeee" stroke="#333"/>
  <text x="80" y="135" font-family="Times New Roman" font-size="14" text-anchor="middle">Client Request</text>
  
  <line x1="140" y1="130" x2="220" y2="130" stroke="#333" stroke-width="2"/>
  <polygon points="210,125 220,130 210,135" fill="#333"/>

  <rect x="220" y="100" width="160" height="60" fill="#bbdefb" stroke="#1976d2"/>
  <text x="300" y="135" font-family="Times New Roman" font-size="14" text-anchor="middle">API Scoping Gateway</text>

  <line x1="380" y1="130" x2="460" y2="130" stroke="#333" stroke-width="2"/>
  <polygon points="450,125 460,130 450,135" fill="#333"/>

  <rect x="460" y="40" width="160" height="60" fill="#c8e6c9" stroke="#388e3c"/>
  <text x="540" y="75" font-family="Times New Roman" font-size="14" text-anchor="middle">Deterministic Logic</text>

  <rect x="460" y="160" width="160" height="60" fill="#e1bee7" stroke="#8e24aa"/>
  <text x="540" y="195" font-family="Times New Roman" font-size="14" text-anchor="middle">Advisory Generation</text>

  <line x1="620" y1="70" x2="680" y2="110" stroke="#333" stroke-width="2"/>
  <line x1="620" y1="190" x2="680" y2="150" stroke="#333" stroke-width="2"/>
  
  <rect x="680" y="100" width="100" height="60" fill="#ffcc80" stroke="#f57c00"/>
  <text x="730" y="135" font-family="Times New Roman" font-size="14" text-anchor="middle">Database</text>
</svg>
`);

// 3. Risk Engine
writeSvg('fig3_risk_engine', `
<svg width="800" height="400" xmlns="http://www.w3.org/2000/svg">
  <rect width="800" height="400" fill="#ffffff"/>
  <text x="400" y="30" font-family="Times New Roman" font-size="16" font-weight="bold" text-anchor="middle">Academic Risk Factor Weights</text>
  
  <rect x="100" y="60" width="150" height="30" fill="#1976d2"/>
  <text x="260" y="80" font-family="Times New Roman" font-size="14">Cumulative Performance (25 percent)</text>
  
  <rect x="100" y="110" width="120" height="30" fill="#1976d2"/>
  <text x="230" y="130" font-family="Times New Roman" font-size="14">Trajectory Drop (20 percent)</text>

  <rect x="100" y="160" width="120" height="30" fill="#1976d2"/>
  <text x="230" y="180" font-family="Times New Roman" font-size="14">Active Backlogs (20 percent)</text>

  <rect x="100" y="210" width="90" height="30" fill="#1976d2"/>
  <text x="200" y="230" font-family="Times New Roman" font-size="14">Credit Progress (15 percent)</text>

  <rect x="100" y="260" width="60" height="30" fill="#1976d2"/>
  <text x="170" y="280" font-family="Times New Roman" font-size="14">Long Term Deterioration (10 percent)</text>

  <rect x="100" y="310" width="60" height="30" fill="#1976d2"/>
  <text x="170" y="330" font-family="Times New Roman" font-size="14">Progression Status (10 percent)</text>
  
  <rect x="450" y="60" width="330" height="280" fill="#f5f5f5" stroke="#ccc"/>
  <text x="615" y="90" font-family="Times New Roman" font-size="14" font-weight="bold" text-anchor="middle">Worked Example: Test Record</text>
  <text x="470" y="130" font-family="Times New Roman" font-size="12">Cumulative: 7.2 out of 10.0 (Score: 10)</text>
  <text x="470" y="160" font-family="Times New Roman" font-size="12">Trajectory: Dropped by 2.1 (Score: 80)</text>
  <text x="470" y="190" font-family="Times New Roman" font-size="12">Backlogs: 1 active (Score: 40)</text>
  <text x="470" y="220" font-family="Times New Roman" font-size="12">Credits: On track (Score: 0)</text>
  <text x="470" y="250" font-family="Times New Roman" font-size="12">Deterioration: Single term drop (Score: 0)</text>
  <text x="470" y="280" font-family="Times New Roman" font-size="12">Progression: Eligible (Score: 0)</text>
  <text x="470" y="320" font-family="Times New Roman" font-size="14" font-weight="bold">Total Weighted Risk: 26.5 (Moderate Risk)</text>
</svg>
`);

// 4. FSM Diagram
writeSvg('fig4_fsm', `
<svg width="800" height="400" xmlns="http://www.w3.org/2000/svg">
  <rect width="800" height="400" fill="#ffffff"/>
  <!-- Nodes -->
  <circle cx="100" cy="200" r="40" fill="#e3f2fd" stroke="#1976d2"/>
  <text x="100" y="205" font-family="Times New Roman" font-size="10" text-anchor="middle">Recommended</text>

  <circle cx="250" cy="100" r="40" fill="#e3f2fd" stroke="#1976d2"/>
  <text x="250" y="105" font-family="Times New Roman" font-size="10" text-anchor="middle">Assigned</text>

  <circle cx="400" cy="100" r="40" fill="#e3f2fd" stroke="#1976d2"/>
  <text x="400" y="105" font-family="Times New Roman" font-size="10" text-anchor="middle">Acknowledged</text>

  <circle cx="550" cy="100" r="40" fill="#e3f2fd" stroke="#1976d2"/>
  <text x="550" y="105" font-family="Times New Roman" font-size="10" text-anchor="middle">In Progress</text>

  <circle cx="700" cy="100" r="40" fill="#e3f2fd" stroke="#1976d2"/>
  <text x="700" y="105" font-family="Times New Roman" font-size="10" text-anchor="middle">Completed</text>

  <circle cx="250" cy="300" r="40" fill="#ffebee" stroke="#d32f2f"/>
  <text x="250" y="305" font-family="Times New Roman" font-size="10" text-anchor="middle">Cancelled</text>

  <circle cx="550" cy="300" r="40" fill="#fff3e0" stroke="#f57c00"/>
  <text x="550" y="305" font-family="Times New Roman" font-size="10" text-anchor="middle">Escalated</text>

  <circle cx="700" cy="300" r="40" fill="#e8f5e9" stroke="#388e3c"/>
  <text x="700" y="305" font-family="Times New Roman" font-size="10" text-anchor="middle">Resolved</text>

  <circle cx="850" cy="200" r="40" fill="#e3f2fd" stroke="#1976d2"/>
  <text x="850" y="205" font-family="Times New Roman" font-size="10" text-anchor="middle">Reassessed</text>

  <!-- Lines -->
  <line x1="140" y1="170" x2="215" y2="120" stroke="#333" stroke-width="2"/>
  <line x1="140" y1="230" x2="215" y2="280" stroke="#333" stroke-width="2"/>
  <line x1="290" y1="100" x2="360" y2="100" stroke="#333" stroke-width="2"/>
  <line x1="440" y1="100" x2="510" y2="100" stroke="#333" stroke-width="2"/>
  <line x1="590" y1="100" x2="660" y2="100" stroke="#333" stroke-width="2"/>
  <line x1="550" y1="140" x2="550" y2="260" stroke="#333" stroke-width="2"/>
  <line x1="700" y1="140" x2="700" y2="260" stroke="#333" stroke-width="2"/>
</svg>
`);

// 5. Retrieval Pipeline
writeSvg('fig5_retrieval', `
<svg width="800" height="250" xmlns="http://www.w3.org/2000/svg">
  <rect width="800" height="250" fill="#ffffff"/>
  <rect x="50" y="100" width="120" height="50" fill="#eee" stroke="#333"/>
  <text x="110" y="130" font-family="Times New Roman" font-size="12" text-anchor="middle">User Query</text>

  <rect x="230" y="100" width="150" height="50" fill="#bbdefb" stroke="#1976d2"/>
  <text x="305" y="130" font-family="Times New Roman" font-size="12" text-anchor="middle">Pre-Retrieval Scoping</text>
  <text x="305" y="145" font-family="Times New Roman" font-size="10" text-anchor="middle">(Filter by User ID)</text>

  <rect x="440" y="100" width="150" height="50" fill="#c8e6c9" stroke="#388e3c"/>
  <text x="515" y="130" font-family="Times New Roman" font-size="12" text-anchor="middle">Vector Similarity Search</text>

  <rect x="630" y="100" width="120" height="50" fill="#e1bee7" stroke="#8e24aa"/>
  <text x="690" y="130" font-family="Times New Roman" font-size="12" text-anchor="middle">Response Generation</text>

  <line x1="170" y1="125" x2="230" y2="125" stroke="#333" stroke-width="2"/>
  <line x1="380" y1="125" x2="440" y2="125" stroke="#333" stroke-width="2"/>
  <line x1="590" y1="125" x2="630" y2="125" stroke="#333" stroke-width="2"/>
</svg>
`);

// 6. K-Anonymity
writeSvg('fig6_kanonymity', `
<svg width="800" height="250" xmlns="http://www.w3.org/2000/svg">
  <rect width="800" height="250" fill="#ffffff"/>
  <text x="400" y="40" font-family="Times New Roman" font-size="16" font-weight="bold" text-anchor="middle">Cohort Query Suppression Logic</text>

  <rect x="100" y="100" width="150" height="50" fill="#eee" stroke="#333"/>
  <text x="175" y="130" font-family="Times New Roman" font-size="12" text-anchor="middle">Admin Cohort Query</text>

  <rect x="320" y="100" width="150" height="50" fill="#fff9c4" stroke="#fbc02d"/>
  <text x="395" y="130" font-family="Times New Roman" font-size="12" text-anchor="middle">Count Matching Users</text>

  <rect x="540" y="50" width="150" height="50" fill="#c8e6c9" stroke="#388e3c"/>
  <text x="615" y="80" font-family="Times New Roman" font-size="12" text-anchor="middle">If Count is Five or More</text>
  <text x="615" y="95" font-family="Times New Roman" font-size="10" text-anchor="middle">Return Aggregated Data</text>

  <rect x="540" y="150" width="150" height="50" fill="#ffcdd2" stroke="#d32f2f"/>
  <text x="615" y="180" font-family="Times New Roman" font-size="12" text-anchor="middle">If Count is Under Five</text>
  <text x="615" y="195" font-family="Times New Roman" font-size="10" text-anchor="middle">Suppress and Deny Result</text>

  <line x1="250" y1="125" x2="320" y2="125" stroke="#333" stroke-width="2"/>
  <line x1="470" y1="125" x2="540" y2="75" stroke="#333" stroke-width="2"/>
  <line x1="470" y1="125" x2="540" y2="175" stroke="#333" stroke-width="2"/>
</svg>
`);

// 7. Simulation Sandbox
writeSvg('fig7_simulation', `
<svg width="800" height="300" xmlns="http://www.w3.org/2000/svg">
  <rect width="800" height="300" fill="#ffffff"/>
  
  <rect x="100" y="80" width="200" height="140" fill="#e3f2fd" stroke="#1976d2" stroke-width="2" stroke-dasharray="10,5"/>
  <text x="200" y="110" font-family="Times New Roman" font-size="14" font-weight="bold" text-anchor="middle">In-Memory Sandbox</text>
  <text x="200" y="140" font-family="Times New Roman" font-size="12" text-anchor="middle">Ephemeral Memory State</text>
  <text x="200" y="170" font-family="Times New Roman" font-size="12" text-anchor="middle">What-If Calculation Logic</text>

  <rect x="500" y="80" width="200" height="140" fill="#f5f5f5" stroke="#333" stroke-width="2"/>
  <text x="600" y="110" font-family="Times New Roman" font-size="14" font-weight="bold" text-anchor="middle">Authoritative Database</text>
  <text x="600" y="140" font-family="Times New Roman" font-size="12" text-anchor="middle">Permanent Storage</text>
  <text x="600" y="170" font-family="Times New Roman" font-size="12" text-anchor="middle">True Transaction Records</text>

  <line x1="300" y1="120" x2="500" y2="120" stroke="#388e3c" stroke-width="3"/>
  <text x="400" y="110" font-family="Times New Roman" font-size="12" text-anchor="middle">Read Baseline State</text>

  <line x1="300" y1="180" x2="500" y2="180" stroke="#d32f2f" stroke-width="3" stroke-dasharray="5,5"/>
  <text x="400" y="170" font-family="Times New Roman" font-size="12" text-anchor="middle" fill="#d32f2f">Strict No-Write Policy</text>
</svg>
`);

// 8. ER Diagram
writeSvg('fig8_erd', `
<svg width="800" height="400" xmlns="http://www.w3.org/2000/svg">
  <rect width="800" height="400" fill="#ffffff"/>
  
  <rect x="100" y="50" width="150" height="80" fill="#e1bee7" stroke="#8e24aa"/>
  <text x="175" y="75" font-family="Times New Roman" font-size="14" font-weight="bold" text-anchor="middle">Students</text>
  <text x="175" y="95" font-family="Times New Roman" font-size="10" text-anchor="middle">ID, Status, Cohort</text>

  <rect x="100" y="250" width="150" height="80" fill="#bbdefb" stroke="#1976d2"/>
  <text x="175" y="275" font-family="Times New Roman" font-size="14" font-weight="bold" text-anchor="middle">Grades and GPA</text>
  <text x="175" y="295" font-family="Times New Roman" font-size="10" text-anchor="middle">Course Records</text>

  <rect x="350" y="150" width="150" height="80" fill="#fff9c4" stroke="#fbc02d"/>
  <text x="425" y="175" font-family="Times New Roman" font-size="14" font-weight="bold" text-anchor="middle">Risk Engine Data</text>
  <text x="425" y="195" font-family="Times New Roman" font-size="10" text-anchor="middle">Six Factor Histories</text>

  <rect x="600" y="150" width="150" height="80" fill="#c8e6c9" stroke="#388e3c"/>
  <text x="675" y="175" font-family="Times New Roman" font-size="14" font-weight="bold" text-anchor="middle">Interventions</text>
  <text x="675" y="195" font-family="Times New Roman" font-size="10" text-anchor="middle">State Machine Tracking</text>

  <line x1="175" y1="130" x2="175" y2="250" stroke="#333" stroke-width="2"/>
  <line x1="250" y1="90" x2="350" y2="190" stroke="#333" stroke-width="2"/>
  <line x1="500" y1="190" x2="600" y2="190" stroke="#333" stroke-width="2"/>
</svg>
`);

// 9. Benchmark Charts
writeSvg('fig9_charts', `
<svg width="800" height="400" xmlns="http://www.w3.org/2000/svg">
  <rect width="800" height="400" fill="#ffffff"/>
  <text x="400" y="30" font-family="Times New Roman" font-size="16" font-weight="bold" text-anchor="middle">System Response Latency Percentiles (Milliseconds)</text>
  
  <line x1="100" y1="350" x2="700" y2="350" stroke="#333" stroke-width="2"/>
  <line x1="100" y1="50" x2="100" y2="350" stroke="#333" stroke-width="2"/>
  
  <!-- Y axis labels -->
  <text x="80" y="350" font-family="Times New Roman" font-size="12" text-anchor="end">0</text>
  <text x="80" y="275" font-family="Times New Roman" font-size="12" text-anchor="end">10</text>
  <text x="80" y="200" font-family="Times New Roman" font-size="12" text-anchor="end">20</text>
  <text x="80" y="125" font-family="Times New Roman" font-size="12" text-anchor="end">30</text>
  <text x="80" y="50" font-family="Times New Roman" font-size="12" text-anchor="end">40</text>

  <!-- Bars -->
  <!-- Results P50: 15.43 -->
  <rect x="150" y="234" width="80" height="116" fill="#1976d2"/>
  <text x="190" y="370" font-family="Times New Roman" font-size="12" text-anchor="middle">Grades P50</text>

  <!-- Advisory P50: 15.44 -->
  <rect x="300" y="234" width="80" height="116" fill="#1976d2"/>
  <text x="340" y="370" font-family="Times New Roman" font-size="12" text-anchor="middle">Advisor P50</text>

  <!-- Margins P50: 15.70 -->
  <rect x="450" y="232" width="80" height="118" fill="#1976d2"/>
  <text x="490" y="370" font-family="Times New Roman" font-size="12" text-anchor="middle">Attendance P50</text>

  <!-- Dashboard P50: 30.76 -->
  <rect x="600" y="119" width="80" height="231" fill="#f57c00"/>
  <text x="640" y="370" font-family="Times New Roman" font-size="12" text-anchor="middle">Dashboard P50</text>
</svg>
`);

console.log('Successfully generated all SVGs in visuals directory.');
