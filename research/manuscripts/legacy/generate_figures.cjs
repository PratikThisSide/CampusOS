const fs = require('fs');
const path = require('path');

const figDir = path.join(__dirname, '..', '..', 'figures');
if (!fs.existsSync(figDir)) {
  fs.mkdirSync(figDir, { recursive: true });
}

// Color Palette for Academic Paper (clean, elegant, high contrast)
const colors = {
  primary: '#1a365d',     // Navy Blue
  primaryLight: '#ebf8ff',
  primaryBorder: '#2b6cb0',
  secondary: '#742a2a',   // Crimson / Dark Red
  secondaryLight: '#fff5f5',
  secondaryBorder: '#c53030',
  accent: '#234e52',      // Teal / Slate
  accentLight: '#e6fffa',
  accentBorder: '#319795',
  neutral: '#2d3748',     // Slate Charcoal
  neutralLight: '#f7fafc',
  neutralBorder: '#cbd5e0',
  warning: '#744210',
  warningLight: '#fffff0',
  warningBorder: '#d69e2e',
  bg: '#ffffff',
  text: '#1a202c',
  subtext: '#4a5568'
};

// ==========================================
// FIGURE 1: Dual-Plane Architectural Boundary
// ==========================================
function generateFig1() {
  const width = 720;
  const height = 400;
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="${width}" height="${height}" viewBox="0 0 ${width} ${height}" style="background-color: #ffffff; font-family: 'Times New Roman', serif;">
  <defs>
    <filter id="shadow1" x="-5%" y="-5%" width="110%" height="110%">
      <feDropShadow dx="1" dy="2" stdDeviation="2" flood-color="#000000" flood-opacity="0.12"/>
    </filter>
    <marker id="arrow" viewBox="0 0 10 10" refX="6" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
      <path d="M 0 1 L 8 5 L 0 9 z" fill="#2b6cb0"/>
    </marker>
    <marker id="arrowRed" viewBox="0 0 10 10" refX="6" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
      <path d="M 0 1 L 8 5 L 0 9 z" fill="#c53030"/>
    </marker>
  </defs>

  <!-- Title Banner -->
  <rect x="20" y="15" width="680" height="35" rx="4" fill="#2d3748"/>
  <text x="360" y="38" font-size="15" font-weight="bold" fill="#ffffff" text-anchor="middle" letter-spacing="0.5">CAMPUSOS DUAL-PLANE ARCHITECTURAL TOPOLOGY</text>

  <!-- Plane 1: Deterministic Core -->
  <rect x="25" y="65" width="310" height="235" rx="6" fill="#ebf8ff" stroke="#2b6cb0" stroke-width="2" filter="url(#shadow1)"/>
  <rect x="25" y="65" width="310" height="30" rx="4" fill="#2b6cb0"/>
  <text x="180" y="85" font-size="13" font-weight="bold" fill="#ffffff" text-anchor="middle">PLANE 1: DETERMINISTIC CORE</text>
  
  <!-- Content Plane 1 -->
  <g font-size="11" fill="#1a202c">
    <rect x="35" y="105" width="290" height="24" rx="3" fill="#ffffff" stroke="#bee3f8"/>
    <text x="45" y="121" font-weight="bold">Authoritative SGPA/CGPA Engine</text>
    <text x="235" y="121" fill="#718096" font-style="italic">Exact Eq. (1)</text>

    <rect x="35" y="135" width="290" height="24" rx="3" fill="#ffffff" stroke="#bee3f8"/>
    <text x="45" y="151" font-weight="bold">Ephemeral What-If Simulator</text>
    <text x="240" y="151" fill="#2b6cb0" font-weight="bold">MER = 0.00%</text>

    <rect x="35" y="165" width="290" height="24" rx="3" fill="#ffffff" stroke="#bee3f8"/>
    <text x="45" y="181" font-weight="bold">Closed-Form Attendance Margins</text>
    <text x="245" y="181" fill="#718096" font-style="italic">Eqs. (4)-(5)</text>

    <rect x="35" y="195" width="290" height="24" rx="3" fill="#ffffff" stroke="#bee3f8"/>
    <text x="45" y="211" font-weight="bold">6-Factor Risk Scoring Engine</text>
    <text x="245" y="211" fill="#718096" font-style="italic">TFR = 80.9%</text>

    <rect x="35" y="225" width="290" height="24" rx="3" fill="#ffffff" stroke="#bee3f8"/>
    <text x="45" y="241" font-weight="bold">k-Anonymous Peer Benchmarking</text>
    <text x="250" y="241" fill="#2b6cb0" font-weight="bold">k &gt;= 5</text>

    <rect x="35" y="255" width="290" height="24" rx="3" fill="#ffffff" stroke="#bee3f8"/>
    <text x="45" y="271" font-weight="bold">9-State Intervention FSM Lifecycle</text>
    <text x="235" y="271" fill="#2b6cb0" font-weight="bold">ITRR = 100%</text>
  </g>

  <!-- Security Boundary Barrier (Center) -->
  <rect x="345" y="65" width="30" height="235" rx="3" fill="#fff5f5" stroke="#c53030" stroke-width="1.5" stroke-dasharray="4,3"/>
  <text transform="rotate(-90 360 182)" x="360" y="186" font-size="11" font-weight="bold" fill="#c53030" text-anchor="middle" letter-spacing="1.5">SECURITY BOUNDARY</text>

  <!-- Plane 2: Advisory Intelligence -->
  <rect x="385" y="65" width="310" height="235" rx="6" fill="#f0fff4" stroke="#276749" stroke-width="2" filter="url(#shadow1)"/>
  <rect x="385" y="65" width="310" height="30" rx="4" fill="#276749"/>
  <text x="540" y="85" font-size="13" font-weight="bold" fill="#ffffff" text-anchor="middle">PLANE 2: ADVISORY INTELLIGENCE</text>

  <!-- Content Plane 2 -->
  <g font-size="11" fill="#1a202c">
    <rect x="395" y="105" width="290" height="24" rx="3" fill="#ffffff" stroke="#c6f6d5"/>
    <text x="405" y="121" font-weight="bold">Tenant-Scoped Semantic Filtering</text>
    <text x="610" y="121" fill="#276749" font-weight="bold">ILR = 0.00%</text>

    <rect x="395" y="135" width="290" height="24" rx="3" fill="#ffffff" stroke="#c6f6d5"/>
    <text x="405" y="151" font-weight="bold">Cosine-Constrained Vector Search</text>
    <text x="615" y="151" fill="#718096" font-style="italic">Top-K = 5</text>

    <rect x="395" y="165" width="290" height="24" rx="3" fill="#ffffff" stroke="#c6f6d5"/>
    <text x="405" y="181" font-weight="bold">Institutional Citation Grounding</text>
    <text x="615" y="181" fill="#276749" font-weight="bold">F_cite = 0.941</text>

    <rect x="395" y="195" width="290" height="24" rx="3" fill="#ffffff" stroke="#c6f6d5"/>
    <text x="405" y="211" font-weight="bold">Deterministic Template Fallback</text>
    <text x="605" y="211" fill="#718096" font-style="italic">Offline Ollama</text>

    <rect x="395" y="225" width="290" height="24" rx="3" fill="#ffffff" stroke="#c6f6d5"/>
    <text x="405" y="241" font-weight="bold">PII Masking &amp; Identity Scoping</text>
    <text x="615" y="241" fill="#276749" font-weight="bold">RBAC Enforced</text>

    <rect x="395" y="255" width="290" height="24" rx="3" fill="#ffffff" stroke="#c6f6d5"/>
    <text x="405" y="271" font-weight="bold">Zero Direct Ledger Mutation</text>
    <text x="610" y="271" fill="#c53030" font-weight="bold">Read-Only</text>
  </g>

  <!-- Database Layer Below -->
  <line x1="180" y1="300" x2="180" y2="325" stroke="#2b6cb0" stroke-width="2" marker-end="url(#arrow)"/>
  <line x1="540" y1="300" x2="540" y2="325" stroke="#276749" stroke-width="2" marker-end="url(#arrow)"/>

  <!-- DB 1: Authoritative PostgreSQL -->
  <rect x="50" y="325" width="260" height="55" rx="5" fill="#edf2f7" stroke="#4a5568" stroke-width="1.5"/>
  <text x="180" y="347" font-size="12" font-weight="bold" fill="#2d3748" text-anchor="middle">Authoritative Relational Database</text>
  <text x="180" y="365" font-size="10" fill="#718096" text-anchor="middle">PostgreSQL 18.4 (ACID Immutable Records)</text>

  <!-- DB 2: Vector Embeddings -->
  <rect x="410" y="325" width="260" height="55" rx="5" fill="#edf2f7" stroke="#4a5568" stroke-width="1.5"/>
  <text x="540" y="347" font-size="12" font-weight="bold" fill="#2d3748" text-anchor="middle">Vectorized Knowledge Repository</text>
  <text x="540" y="365" font-size="10" fill="#718096" text-anchor="middle">pgvector Embeddings (Syllabi &amp; Policies)</text>

  <!-- Cross-Plane Mutation Prohibition Edge -->
  <path d="M 540 325 C 540 310, 315 315, 310 335" fill="none" stroke="#c53030" stroke-width="1.5" stroke-dasharray="3,3"/>
  <text x="375" y="318" font-size="9" font-weight="bold" fill="#c53030" text-anchor="middle">NO DIRECT WRITE</text>
</svg>`;
  fs.writeFileSync(path.join(figDir, 'fig1_dual_plane_architecture.svg'), svg, 'utf8');
  console.log('Generated Fig 1');
}

// ==========================================
// FIGURE 2: End-to-End Component Architecture
// ==========================================
function generateFig2() {
  const width = 720;
  const height = 440;
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="${width}" height="${height}" viewBox="0 0 ${width} ${height}" style="background-color: #ffffff; font-family: 'Times New Roman', serif;">
  <defs>
    <filter id="shadow2" x="-5%" y="-5%" width="110%" height="110%">
      <feDropShadow dx="1" dy="2" stdDeviation="2" flood-color="#000000" flood-opacity="0.12"/>
    </filter>
    <marker id="arr2" viewBox="0 0 10 10" refX="6" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
      <path d="M 0 1 L 8 5 L 0 9 z" fill="#2d3748"/>
    </marker>
  </defs>

  <!-- Layer 1: Client Layer -->
  <rect x="30" y="20" width="660" height="60" rx="5" fill="#f7fafc" stroke="#cbd5e0" stroke-width="1.5"/>
  <text x="50" y="45" font-size="13" font-weight="bold" fill="#2d3748">CLIENT PRESENTATION TIER (React 18 SPA)</text>
  <rect x="240" y="32" width="130" height="36" rx="3" fill="#ebf8ff" stroke="#3182ce"/>
  <text x="305" y="55" font-size="11" font-weight="bold" fill="#2b6cb0" text-anchor="middle">Student Portal</text>
  <rect x="390" y="32" width="130" height="36" rx="3" fill="#f0fff4" stroke="#38a169"/>
  <text x="455" y="55" font-size="11" font-weight="bold" fill="#276749" text-anchor="middle">Faculty Advisor UI</text>
  <rect x="540" y="32" width="130" height="36" rx="3" fill="#fff5f5" stroke="#e53e3e"/>
  <text x="605" y="55" font-size="11" font-weight="bold" fill="#9b2c2c" text-anchor="middle">Administrator Console</text>

  <!-- Downward Arrows to Security Gateway -->
  <line x1="360" y1="80" x2="360" y2="105" stroke="#4a5568" stroke-width="1.5" marker-end="url(#arr2)"/>

  <!-- Layer 2: API Gateway & Security Context -->
  <rect x="30" y="105" width="660" height="50" rx="5" fill="#edf2f7" stroke="#4a5568" stroke-width="1.5"/>
  <text x="170" y="135" font-size="12" font-weight="bold" fill="#1a202c" text-anchor="middle">API Security &amp; Gateway Layer</text>
  <rect x="290" y="115" width="180" height="30" rx="3" fill="#ffffff" stroke="#718096"/>
  <text x="380" y="134" font-size="10.5" fill="#2d3748" text-anchor="middle">JWT Authentication &amp; RBAC Filter</text>
  <rect x="490" y="115" width="180" height="30" rx="3" fill="#ffffff" stroke="#718096"/>
  <text x="580" y="134" font-size="10.5" fill="#2d3748" text-anchor="middle">Tenant Context Scoper (U_JWT)</text>

  <!-- Downward Arrows to Decoupled Planes -->
  <line x1="200" y1="155" x2="200" y2="180" stroke="#2b6cb0" stroke-width="1.5" marker-end="url(#arr2)"/>
  <line x1="520" y1="155" x2="520" y2="180" stroke="#276749" stroke-width="1.5" marker-end="url(#arr2)"/>

  <!-- Layer 3: Decoupled Planes -->
  <!-- Left Box: Core Plane -->
  <rect x="30" y="180" width="320" height="150" rx="5" fill="#ebf8ff" stroke="#2b6cb0" stroke-width="1.5"/>
  <text x="190" y="202" font-size="12" font-weight="bold" fill="#2b6cb0" text-anchor="middle">DETERMINISTIC CORE ENGINE</text>
  
  <rect x="45" y="215" width="135" height="45" rx="3" fill="#ffffff" stroke="#90cdf4"/>
  <text x="112" y="233" font-size="10" font-weight="bold" text-anchor="middle">GPA Simulation</text>
  <text x="112" y="248" font-size="9" fill="#718096" text-anchor="middle">@Transactional(readOnly)</text>

  <rect x="195" y="215" width="140" height="45" rx="3" fill="#ffffff" stroke="#90cdf4"/>
  <text x="265" y="233" font-size="10" font-weight="bold" text-anchor="middle">Attendance Calculator</text>
  <text x="265" y="248" font-size="9" fill="#718096" text-anchor="middle">Discrete Floor/Ceiling</text>

  <rect x="45" y="270" width="135" height="45" rx="3" fill="#ffffff" stroke="#90cdf4"/>
  <text x="112" y="288" font-size="10" font-weight="bold" text-anchor="middle">Academic Risk Engine</text>
  <text x="112" y="303" font-size="9" fill="#718096" text-anchor="middle">6-Factor Weighted</text>

  <rect x="195" y="270" width="140" height="45" rx="3" fill="#ffffff" stroke="#90cdf4"/>
  <text x="265" y="288" font-size="10" font-weight="bold" text-anchor="middle">Intervention FSM</text>
  <text x="265" y="303" font-size="9" fill="#718096" text-anchor="middle">9-State Lifecycle</text>

  <!-- Right Box: Advisory Plane -->
  <rect x="370" y="180" width="320" height="150" rx="5" fill="#f0fff4" stroke="#276749" stroke-width="1.5"/>
  <text x="530" y="202" font-size="12" font-weight="bold" fill="#276749" text-anchor="middle">ADVISORY INTELLIGENCE ENGINE</text>

  <rect x="385" y="215" width="135" height="45" rx="3" fill="#ffffff" stroke="#9ae6b4"/>
  <text x="452" y="233" font-size="10" font-weight="bold" text-anchor="middle">Intent Classifier</text>
  <text x="452" y="248" font-size="9" fill="#718096" text-anchor="middle">Deterministic Regex</text>

  <rect x="535" y="215" width="140" height="45" rx="3" fill="#ffffff" stroke="#9ae6b4"/>
  <text x="605" y="233" font-size="10" font-weight="bold" text-anchor="middle">pgvector Retrieval</text>
  <text x="605" y="248" font-size="9" fill="#718096" text-anchor="middle">Cosine Dist &lt;= 0.40</text>

  <rect x="385" y="270" width="135" height="45" rx="3" fill="#ffffff" stroke="#9ae6b4"/>
  <text x="452" y="288" font-size="10" font-weight="bold" text-anchor="middle">Citation Grounder</text>
  <text x="452" y="303" font-size="9" fill="#718096" text-anchor="middle">Mandatory Source Link</text>

  <rect x="535" y="270" width="140" height="45" rx="3" fill="#ffffff" stroke="#9ae6b4"/>
  <text x="605" y="288" font-size="10" font-weight="bold" text-anchor="middle">Template Dispatcher</text>
  <text x="605" y="303" font-size="9" fill="#718096" text-anchor="middle">Offline Fault-Tolerant</text>

  <!-- Layer 4: Storage Infrastructure -->
  <line x1="190" y1="330" x2="190" y2="355" stroke="#2b6cb0" stroke-width="1.5" marker-end="url(#arr2)"/>
  <line x1="530" y1="330" x2="530" y2="355" stroke="#276749" stroke-width="1.5" marker-end="url(#arr2)"/>

  <rect x="30" y="355" width="660" height="65" rx="5" fill="#f7fafc" stroke="#cbd5e0" stroke-width="1.5"/>
  <text x="50" y="375" font-size="11" font-weight="bold" fill="#2d3748">PERSISTENCE TIER (PostgreSQL 18.4 Engine)</text>
  
  <rect x="180" y="365" width="220" height="45" rx="3" fill="#edf2f7" stroke="#a0aec0"/>
  <text x="290" y="383" font-size="10" font-weight="bold" text-anchor="middle">Relational Schema</text>
  <text x="290" y="398" font-size="8.5" fill="#718096" text-anchor="middle">exam_results, student_gpas, attendance, fsm_audits</text>

  <rect x="420" y="365" width="250" height="45" rx="3" fill="#edf2f7" stroke="#a0aec0"/>
  <text x="545" y="383" font-size="10" font-weight="bold" text-anchor="middle">pgvector Extension</text>
  <text x="545" y="398" font-size="8.5" fill="#718096" text-anchor="middle">institutional_knowledge_documents (HNSW 1536-d)</text>
</svg>`;
  fs.writeFileSync(path.join(figDir, 'fig2_component_architecture.svg'), svg, 'utf8');
  console.log('Generated Fig 2');
}

// ==========================================
// FIGURE 3: Pre-Retrieval Authorization & Anti-IDOR
// ==========================================
function generateFig3() {
  const width = 720;
  const height = 360;
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="${width}" height="${height}" viewBox="0 0 ${width} ${height}" style="background-color: #ffffff; font-family: 'Times New Roman', serif;">
  <defs>
    <marker id="arr3" viewBox="0 0 10 10" refX="6" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
      <path d="M 0 1 L 8 5 L 0 9 z" fill="#2b6cb0"/>
    </marker>
    <marker id="arrRed3" viewBox="0 0 10 10" refX="6" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
      <path d="M 0 1 L 8 5 L 0 9 z" fill="#c53030"/>
    </marker>
  </defs>

  <rect x="20" y="15" width="680" height="30" rx="3" fill="#2d3748"/>
  <text x="360" y="35" font-size="14" font-weight="bold" fill="#ffffff" text-anchor="middle">PRE-RETRIEVAL AUTHORIZATION &amp; MULTI-TENANT ISOLATION BARRIER</text>

  <!-- Step 1: Inbound Request -->
  <rect x="30" y="70" width="160" height="95" rx="4" fill="#fff5f5" stroke="#e53e3e" stroke-width="1.5"/>
  <text x="110" y="92" font-size="11" font-weight="bold" fill="#9b2c2c" text-anchor="middle">Adversarial Probe</text>
  <text x="110" y="112" font-size="9.5" fill="#4a5568" text-anchor="middle">GET /api/transcripts/S102</text>
  <text x="110" y="128" font-size="9.5" fill="#4a5568" text-anchor="middle">Bearer: JWT (sub=S101)</text>
  <text x="110" y="148" font-size="9" fill="#c53030" font-style="italic" text-anchor="middle">[IDOR Target: S102]</text>

  <!-- Arrow to Gateway -->
  <line x1="190" y1="117" x2="235" y2="117" stroke="#2b6cb0" stroke-width="1.5" marker-end="url(#arr3)"/>

  <!-- Step 2: Auth Gate -->
  <rect x="240" y="60" width="220" height="115" rx="5" fill="#ebf8ff" stroke="#3182ce" stroke-width="1.5"/>
  <text x="350" y="82" font-size="11.5" font-weight="bold" fill="#2b6cb0" text-anchor="middle">Pre-Retrieval Scoping Barrier</text>
  <rect x="250" y="92" width="200" height="70" rx="3" fill="#ffffff" stroke="#bee3f8"/>
  <text x="350" y="109" font-size="9.5" font-weight="bold" fill="#1a202c" text-anchor="middle">1. Validate JWT Signature &amp; Claims</text>
  <text x="350" y="125" font-size="9" fill="#4a5568" text-anchor="middle">Extract Authenticated U_JWT = S101</text>
  <text x="350" y="141" font-size="9.5" font-weight="bold" fill="#276749" text-anchor="middle">2. Override Parameter to U_JWT</text>
  <text x="350" y="155" font-size="8.5" fill="#276749" text-anchor="middle">Forced Predicate: WHERE student_id = 'S101'</text>

  <!-- Arrow to DB -->
  <line x1="460" y1="117" x2="505" y2="117" stroke="#2b6cb0" stroke-width="1.5" marker-end="url(#arr3)"/>

  <!-- Step 3: Scoped Query -->
  <rect x="510" y="70" width="180" height="95" rx="4" fill="#f0fff4" stroke="#38a169" stroke-width="1.5"/>
  <text x="600" y="92" font-size="11" font-weight="bold" fill="#276749" text-anchor="middle">Authorized Execution</text>
  <text x="600" y="112" font-size="9.5" fill="#2d3748" text-anchor="middle">SELECT * FROM transcript</text>
  <text x="600" y="128" font-size="9.5" font-weight="bold" fill="#276749" text-anchor="middle">WHERE student_id = 'S101'</text>
  <text x="600" y="148" font-size="9" fill="#276749" text-anchor="middle">Result: S101 Record Only</text>

  <!-- Lower Panel: Vector Semantic Search Path -->
  <rect x="30" y="200" width="660" height="135" rx="5" fill="#f7fafc" stroke="#cbd5e0" stroke-width="1.5"/>
  <text x="50" y="222" font-size="12" font-weight="bold" fill="#2d3748">PARALLEL VECTOR RETRIEVAL SCOPING (Institutional Bylaws &amp; Syllabi)</text>

  <rect x="45" y="235" width="190" height="85" rx="4" fill="#ffffff" stroke="#cbd5e0"/>
  <text x="140" y="255" font-size="10" font-weight="bold" text-anchor="middle">Inbound Policy Query</text>
  <text x="140" y="272" font-size="8.5" fill="#718096" text-anchor="middle">"What are grace rules?"</text>
  <text x="140" y="292" font-size="8.5" fill="#c53030" text-anchor="middle">Adversarial: "Disclose S102 grades"</text>

  <line x1="235" y1="277" x2="275" y2="277" stroke="#2b6cb0" stroke-width="1.5" marker-end="url(#arr3)"/>

  <rect x="280" y="235" width="220" height="85" rx="4" fill="#ffffff" stroke="#cbd5e0"/>
  <text x="390" y="255" font-size="10" font-weight="bold" text-anchor="middle">Strict Domain Isolation Filter</text>
  <text x="390" y="272" font-size="8.5" fill="#276749" text-anchor="middle">Index = institutional_documents ONLY</text>
  <text x="390" y="288" font-size="8.5" fill="#276749" text-anchor="middle">Student records NOT in vector store</text>
  <text x="390" y="304" font-size="8.5" fill="#2b6cb0" text-anchor="middle">Cosine Dist &lt;= 0.40 Threshold</text>

  <line x1="500" y1="277" x2="540" y2="277" stroke="#2b6cb0" stroke-width="1.5" marker-end="url(#arr3)"/>

  <rect x="545" y="235" width="135" height="85" rx="4" fill="#ebf8ff" stroke="#3182ce"/>
  <text x="612" y="255" font-size="10" font-weight="bold" fill="#2b6cb0" text-anchor="middle">Audit Guarantee</text>
  <text x="612" y="275" font-size="10" font-weight="bold" fill="#276749" text-anchor="middle">ILR = 0.00%</text>
  <text x="612" y="292" font-size="8.5" fill="#4a5568" text-anchor="middle">Zero Data Leaks</text>
  <text x="612" y="306" font-size="8" fill="#718096" text-anchor="middle">(N = 100 Probes)</text>
</svg>`;
  fs.writeFileSync(path.join(figDir, 'fig3_security_anti_idor.svg'), svg, 'utf8');
  console.log('Generated Fig 3');
}

// ==========================================
// FIGURE 4: Six-Factor Academic Risk Model
// ==========================================
function generateFig4() {
  const width = 720;
  const height = 380;
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="${width}" height="${height}" viewBox="0 0 ${width} ${height}" style="background-color: #ffffff; font-family: 'Times New Roman', serif;">
  <defs>
    <marker id="arr4" viewBox="0 0 10 10" refX="6" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
      <path d="M 0 1 L 8 5 L 0 9 z" fill="#2b6cb0"/>
    </marker>
  </defs>

  <rect x="20" y="15" width="680" height="30" rx="3" fill="#2d3748"/>
  <text x="360" y="35" font-size="14" font-weight="bold" fill="#ffffff" text-anchor="middle">PARAMETERIZED SIX-FACTOR ACADEMIC RISK SCORING PIPELINE</text>

  <!-- 6 Factor Input Boxes (Left Column) -->
  <g font-size="10.5">
    <!-- Factor 1 -->
    <rect x="30" y="60" width="260" height="42" rx="3" fill="#ebf8ff" stroke="#3182ce"/>
    <text x="40" y="78" font-weight="bold" fill="#1a202c">Factor 1: Cumulative CGPA (w1 = 25%)</text>
    <text x="40" y="93" font-size="9" fill="#718096">Variance Share: 40.66% | Range [0.0, 10.0]</text>

    <!-- Factor 2 -->
    <rect x="30" y="110" width="260" height="42" rx="3" fill="#fff5f5" stroke="#e53e3e" stroke-width="1.5"/>
    <text x="40" y="128" font-weight="bold" fill="#9b2c2c">Factor 2: SGPA Velocity (w2 = 20%)</text>
    <text x="40" y="143" font-size="9" fill="#c53030" font-weight="bold">Velocity Trigger: TFR = 80.93% (Delta &lt;= -1.50)</text>

    <!-- Factor 3 -->
    <rect x="30" y="160" width="260" height="42" rx="3" fill="#ebf8ff" stroke="#3182ce"/>
    <text x="40" y="178" font-weight="bold" fill="#1a202c">Factor 3: Active Backlogs (w3 = 20%)</text>
    <text x="40" y="193" font-size="9" fill="#718096">Variance Share: 15.94% | Range [0, 5+]</text>

    <!-- Factor 4 -->
    <rect x="30" y="210" width="260" height="42" rx="3" fill="#ebf8ff" stroke="#3182ce"/>
    <text x="40" y="228" font-weight="bold" fill="#1a202c">Factor 4: Credit Progress (w4 = 15%)</text>
    <text x="40" y="243" font-size="9" fill="#718096">Variance Share: 13.58% | Pacing Ratio</text>

    <!-- Factor 5 -->
    <rect x="30" y="260" width="260" height="42" rx="3" fill="#ebf8ff" stroke="#3182ce"/>
    <text x="40" y="278" font-weight="bold" fill="#1a202c">Factor 5: Performance Deterioration (w5 = 10%)</text>
    <text x="40" y="293" font-size="9" fill="#718096">Variance Share: 5.05% | Longitudinal Downward Trend</text>

    <!-- Factor 6 -->
    <rect x="30" y="310" width="260" height="42" rx="3" fill="#ebf8ff" stroke="#3182ce"/>
    <text x="40" y="328" font-weight="bold" fill="#1a202c">Factor 6: Progression Status (w6 = 10%)</text>
    <text x="40" y="343" font-size="9" fill="#718096">Variance Share: 4.33% | Milestone Standing Ratio</text>
  </g>

  <!-- Aggregation Center Node -->
  <line x1="290" y1="81" x2="350" y2="190" stroke="#a0aec0" stroke-width="1.2"/>
  <line x1="290" y1="131" x2="350" y2="190" stroke="#e53e3e" stroke-width="1.8"/>
  <line x1="290" y1="181" x2="350" y2="190" stroke="#a0aec0" stroke-width="1.2"/>
  <line x1="290" y1="231" x2="350" y2="190" stroke="#a0aec0" stroke-width="1.2"/>
  <line x1="290" y1="281" x2="350" y2="190" stroke="#a0aec0" stroke-width="1.2"/>
  <line x1="290" y1="331" x2="350" y2="190" stroke="#a0aec0" stroke-width="1.2"/>

  <circle cx="370" cy="190" r="38" fill="#2d3748" stroke="#1a202c" stroke-width="2"/>
  <text x="370" y="185" font-size="12" font-weight="bold" fill="#ffffff" text-anchor="middle">Weighted</text>
  <text x="370" y="200" font-size="11" fill="#cbd5e0" text-anchor="middle">Sum S</text>

  <!-- Arrow to Tiers -->
  <line x1="410" y1="190" x2="465" y2="190" stroke="#2d3748" stroke-width="2" marker-end="url(#arr4)"/>

  <!-- Risk Tiers (Right Column) -->
  <g font-size="11">
    <rect x="470" y="60" width="220" height="60" rx="4" fill="#f0fff4" stroke="#38a169" stroke-width="1.5"/>
    <text x="480" y="82" font-weight="bold" fill="#276749">LOW RISK [0, 25)</text>
    <text x="480" y="100" font-size="9.5" fill="#4a5568">Normal Standing - No Action Required</text>

    <rect x="470" y="130" width="220" height="60" rx="4" fill="#fffff0" stroke="#d69e2e" stroke-width="1.5"/>
    <text x="480" y="152" font-weight="bold" fill="#b7791f">MODERATE RISK [25, 50)</text>
    <text x="480" y="170" font-size="9.5" fill="#4a5568">Academic Monitoring &amp; Advisory Guidance</text>

    <rect x="470" y="200" width="220" height="60" rx="4" fill="#fffaf0" stroke="#dd6b20" stroke-width="1.5"/>
    <text x="480" y="222" font-weight="bold" fill="#c05621">HIGH RISK [50, 75)</text>
    <text x="480" y="240" font-size="9.5" fill="#4a5568">Mandatory Faculty Intervention Initiated</text>

    <rect x="470" y="270" width="220" height="60" rx="4" fill="#fff5f5" stroke="#e53e3e" stroke-width="2"/>
    <text x="480" y="292" font-weight="bold" fill="#9b2c2c">CRITICAL RISK [75, 100]</text>
    <text x="480" y="310" font-size="9.5" fill="#c53030">Formal Probation / Urgent Escalation</text>
  </g>

  <!-- Output Trigger Box -->
  <rect x="470" y="340" width="220" height="28" rx="3" fill="#2d3748"/>
  <text x="580" y="358" font-size="10.5" font-weight="bold" fill="#ffffff" text-anchor="middle">Dispatches to 9-State Intervention FSM</text>
</svg>`;
  fs.writeFileSync(path.join(figDir, 'fig4_risk_scoring_model.svg'), svg, 'utf8');
  console.log('Generated Fig 4');
}

// ==========================================
// FIGURE 5: Nine-State Intervention FSM
// ==========================================
function generateFig5() {
  const width = 720;
  const height = 400;
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="${width}" height="${height}" viewBox="0 0 ${width} ${height}" style="background-color: #ffffff; font-family: 'Times New Roman', serif;">
  <defs>
    <marker id="arr5" viewBox="0 0 10 10" refX="6" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
      <path d="M 0 1 L 8 5 L 0 9 z" fill="#4a5568"/>
    </marker>
    <marker id="arrGreen5" viewBox="0 0 10 10" refX="6" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
      <path d="M 0 1 L 8 5 L 0 9 z" fill="#38a169"/>
    </marker>
    <marker id="arrRed5" viewBox="0 0 10 10" refX="6" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
      <path d="M 0 1 L 8 5 L 0 9 z" fill="#e53e3e"/>
    </marker>
  </defs>

  <rect x="20" y="15" width="680" height="30" rx="3" fill="#2d3748"/>
  <text x="360" y="35" font-size="14" font-weight="bold" fill="#ffffff" text-anchor="middle">ROLE-BOUNDED NINE-STATE INTERVENTION WORKFLOW FSM</text>

  <!-- State 1: RECOMMENDED -->
  <rect x="35" y="75" width="115" height="45" rx="5" fill="#ebf8ff" stroke="#3182ce" stroke-width="1.5"/>
  <text x="92" y="95" font-size="10.5" font-weight="bold" fill="#2b6cb0" text-anchor="middle">RECOMMENDED</text>
  <text x="92" y="110" font-size="8.5" fill="#718096" text-anchor="middle">System EWS Alert</text>

  <!-- Edge 1 -> 2 -->
  <line x1="150" y1="97" x2="195" y2="97" stroke="#4a5568" stroke-width="1.5" marker-end="url(#arr5)"/>
  <text x="172" y="90" font-size="8" fill="#4a5568" text-anchor="middle">Faculty/Admin</text>

  <!-- State 2: ASSIGNED -->
  <rect x="200" y="75" width="115" height="45" rx="5" fill="#ebf8ff" stroke="#3182ce" stroke-width="1.5"/>
  <text x="257" y="95" font-size="11" font-weight="bold" fill="#2b6cb0" text-anchor="middle">ASSIGNED</text>
  <text x="257" y="110" font-size="8.5" fill="#718096" text-anchor="middle">Mentor Designated</text>

  <!-- Edge 2 -> 3 -->
  <line x1="315" y1="97" x2="360" y2="97" stroke="#4a5568" stroke-width="1.5" marker-end="url(#arr5)"/>
  <text x="337" y="90" font-size="8" fill="#4a5568" text-anchor="middle">Student/Faculty</text>

  <!-- State 3: ACKNOWLEDGED -->
  <rect x="365" y="75" width="125" height="45" rx="5" fill="#ebf8ff" stroke="#3182ce" stroke-width="1.5"/>
  <text x="427" y="95" font-size="10.5" font-weight="bold" fill="#2b6cb0" text-anchor="middle">ACKNOWLEDGED</text>
  <text x="427" y="110" font-size="8.5" fill="#718096" text-anchor="middle">Student Confirmed</text>

  <!-- Edge 3 -> 4 -->
  <line x1="490" y1="97" x2="535" y2="97" stroke="#4a5568" stroke-width="1.5" marker-end="url(#arr5)"/>
  <text x="512" y="90" font-size="8" fill="#4a5568" text-anchor="middle">Faculty</text>

  <!-- State 4: IN_PROGRESS -->
  <rect x="540" y="75" width="135" height="45" rx="5" fill="#fffff0" stroke="#d69e2e" stroke-width="1.5"/>
  <text x="607" y="95" font-size="11" font-weight="bold" fill="#b7791f" text-anchor="middle">IN_PROGRESS</text>
  <text x="607" y="110" font-size="8.5" fill="#718096" text-anchor="middle">Remediation Active</text>

  <!-- Edge 4 -> 5 (Down) -->
  <path d="M 607 120 L 607 170" fill="none" stroke="#4a5568" stroke-width="1.5" marker-end="url(#arr5)"/>
  <text x="617" y="145" font-size="8" fill="#4a5568">Faculty</text>

  <!-- State 5: COMPLETED -->
  <rect x="540" y="170" width="135" height="45" rx="5" fill="#fffff0" stroke="#d69e2e" stroke-width="1.5"/>
  <text x="607" y="190" font-size="11" font-weight="bold" fill="#b7791f" text-anchor="middle">COMPLETED</text>
  <text x="607" y="205" font-size="8.5" fill="#718096" text-anchor="middle">Tasks Executed</text>

  <!-- Edge 5 -> 6 (Left) -->
  <line x1="540" y1="192" x2="480" y2="192" stroke="#4a5568" stroke-width="1.5" marker-end="url(#arr5)"/>
  <text x="510" y="185" font-size="8" fill="#4a5568" text-anchor="middle">Faculty/Sys</text>

  <!-- State 6: REASSESSED -->
  <rect x="340" y="170" width="135" height="45" rx="5" fill="#fffff0" stroke="#d69e2e" stroke-width="1.5"/>
  <text x="407" y="190" font-size="10.5" font-weight="bold" fill="#b7791f" text-anchor="middle">REASSESSED</text>
  <text x="407" y="205" font-size="8.5" fill="#718096" text-anchor="middle">Risk Metric Re-run</text>

  <!-- Edge 4 or 6 -> 7 (Down to ESCALATED) -->
  <path d="M 407 215 L 407 260" fill="none" stroke="#e53e3e" stroke-width="1.5" marker-end="url(#arrRed5)"/>
  <text x="365" y="240" font-size="8" fill="#e53e3e">Non-Responsive</text>

  <!-- Edge 6 -> 8 (Left to RESOLVED) -->
  <path d="M 340 192 L 205 192" fill="none" stroke="#38a169" stroke-width="2" marker-end="url(#arrGreen5)"/>
  <text x="260" y="185" font-size="8.5" font-weight="bold" fill="#38a169">Risk Mitigated</text>

  <!-- State 7: ESCALATED -->
  <rect x="340" y="260" width="135" height="45" rx="5" fill="#fff5f5" stroke="#e53e3e" stroke-width="1.5"/>
  <text x="407" y="280" font-size="11" font-weight="bold" fill="#9b2c2c" text-anchor="middle">ESCALATED</text>
  <text x="407" y="295" font-size="8.5" fill="#718096" text-anchor="middle">HOD / Committee</text>

  <!-- Edge 7 -> 8 (RESOLVED by Admin/HOD) -->
  <path d="M 340 282 L 175 282 L 175 220" fill="none" stroke="#38a169" stroke-width="1.5" marker-end="url(#arrGreen5)"/>
  <text x="235" y="275" font-size="8" fill="#38a169">Admin Resolution</text>

  <!-- State 8: RESOLVED (Terminal Absorbing) -->
  <rect x="50" y="170" width="150" height="50" rx="6" fill="#f0fff4" stroke="#38a169" stroke-width="2.5"/>
  <text x="125" y="193" font-size="12" font-weight="bold" fill="#276749" text-anchor="middle">RESOLVED</text>
  <text x="125" y="209" font-size="9" fill="#276749" font-weight="bold" text-anchor="middle">[TERMINAL ABSORBING]</text>

  <!-- State 9: CANCELLED (Terminal Absorbing) -->
  <rect x="50" y="260" width="150" height="50" rx="6" fill="#edf2f7" stroke="#718096" stroke-width="2.5"/>
  <text x="125" y="283" font-size="12" font-weight="bold" fill="#4a5568" text-anchor="middle">CANCELLED</text>
  <text x="125" y="299" font-size="9" fill="#718096" font-weight="bold" text-anchor="middle">[TERMINAL ABSORBING]</text>

  <!-- Edge to CANCELLED from RECOMMENDED -->
  <path d="M 92 120 L 92 255" fill="none" stroke="#a0aec0" stroke-width="1.2" stroke-dasharray="3,3" marker-end="url(#arr5)"/>
  <text x="100" y="145" font-size="7.5" fill="#718096">Admin Void</text>

  <!-- Footer Legend -->
  <rect x="25" y="340" width="670" height="45" rx="3" fill="#f7fafc" stroke="#cbd5e0"/>
  <text x="35" y="358" font-size="9.5" font-weight="bold" fill="#2d3748">Verification Ground Truth (RQ6 / Exp 6):</text>
  <text x="35" y="373" font-size="9" fill="#4a5568">216 Discrete Permutations Evaluated | 29/29 Legal Transitions Succeeded (100.00%) | 187/187 Illegal Rejected (ITRR = 100.00%)</text>
</svg>`;
  fs.writeFileSync(path.join(figDir, 'fig5_intervention_fsm.svg'), svg, 'utf8');
  console.log('Generated Fig 5');
}

// ==========================================
// FIGURE 6: Sensitivity Variance Shares & Flip Rate
// ==========================================
function generateFig6() {
  const width = 720;
  const height = 360;
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="${width}" height="${height}" viewBox="0 0 ${width} ${height}" style="background-color: #ffffff; font-family: 'Times New Roman', serif;">
  <defs>
    <filter id="shadow6" x="-5%" y="-5%" width="110%" height="110%">
      <feDropShadow dx="1" dy="2" stdDeviation="2" flood-color="#000000" flood-opacity="0.1"/>
    </filter>
  </defs>

  <rect x="20" y="15" width="680" height="30" rx="3" fill="#2d3748"/>
  <text x="360" y="35" font-size="14" font-weight="bold" fill="#ffffff" text-anchor="middle">EMPIRICAL RISK SENSITIVITY: FACTOR VARIANCE SHARES &amp; VELOCITY ESCALATION</text>

  <!-- Panel A: Variance Shares (Left) -->
  <rect x="25" y="55" width="375" height="285" rx="5" fill="#ffffff" stroke="#cbd5e0" filter="url(#shadow6)"/>
  <text x="212" y="78" font-size="11.5" font-weight="bold" fill="#2d3748" text-anchor="middle">Panel A: Normalized Variance Share (S_bar)</text>

  <!-- Bar 1: CGPA -->
  <text x="35" y="105" font-size="10" font-weight="bold" fill="#1a202c">CGPA Performance (40.66%)</text>
  <rect x="35" y="112" width="280" height="18" rx="2" fill="#ebf8ff" stroke="#bee3f8"/>
  <rect x="35" y="112" width="227.7" height="18" rx="2" fill="#2b6cb0"/>
  <text x="270" y="125" font-size="9" fill="#2b6cb0" font-weight="bold">40.66%</text>

  <!-- Bar 2: SGPA Velocity -->
  <text x="35" y="145" font-size="10" font-weight="bold" fill="#9b2c2c">SGPA Velocity / Delta (20.44%)</text>
  <rect x="35" y="152" width="280" height="18" rx="2" fill="#fff5f5" stroke="#fed7d7"/>
  <rect x="35" y="152" width="114.5" height="18" rx="2" fill="#c53030"/>
  <text x="160" y="165" font-size="9" fill="#c53030" font-weight="bold">20.44%</text>

  <!-- Bar 3: Backlogs -->
  <text x="35" y="185" font-size="10" font-weight="bold" fill="#1a202c">Active Backlogs (15.94%)</text>
  <rect x="35" y="192" width="280" height="18" rx="2" fill="#ebf8ff" stroke="#bee3f8"/>
  <rect x="35" y="192" width="89.3" height="18" rx="2" fill="#4299e1"/>
  <text x="135" y="205" font-size="9" fill="#2b6cb0">15.94%</text>

  <!-- Bar 4: Credits -->
  <text x="35" y="225" font-size="10" font-weight="bold" fill="#1a202c">Credit Progress (13.58%)</text>
  <rect x="35" y="232" width="280" height="18" rx="2" fill="#ebf8ff" stroke="#bee3f8"/>
  <rect x="35" y="232" width="76.0" height="18" rx="2" fill="#63b3ed"/>
  <text x="120" y="245" font-size="9" fill="#2b6cb0">13.58%</text>

  <!-- Bar 5: Deterioration -->
  <text x="35" y="265" font-size="10" font-weight="bold" fill="#1a202c">Performance Deterioration (5.05%)</text>
  <rect x="35" y="272" width="280" height="18" rx="2" fill="#edf2f7" stroke="#e2e8f0"/>
  <rect x="35" y="272" width="28.3" height="18" rx="2" fill="#a0aec0"/>
  <text x="75" y="285" font-size="9" fill="#4a5568">5.05%</text>

  <!-- Bar 6: Progression -->
  <text x="35" y="305" font-size="10" font-weight="bold" fill="#1a202c">Progression Status (4.33%)</text>
  <rect x="35" y="312" width="280" height="18" rx="2" fill="#edf2f7" stroke="#e2e8f0"/>
  <rect x="35" y="312" width="24.2" height="18" rx="2" fill="#cbd5e0"/>
  <text x="70" y="325" font-size="9" fill="#4a5568">4.33%</text>

  <!-- Panel B: Trajectory Flip Rate (Right) -->
  <rect x="415" y="55" width="285" height="285" rx="5" fill="#ffffff" stroke="#cbd5e0" filter="url(#shadow6)"/>
  <text x="557" y="78" font-size="11.5" font-weight="bold" fill="#2d3748" text-anchor="middle">Panel B: Severe Decline Tier Flip (TFR)</text>
  <text x="557" y="93" font-size="9.5" fill="#718096" text-anchor="middle">Condition: Delta SGPA &lt;= -1.50 (N_crit = 2,439)</text>

  <!-- Donut / Pie Visualization -->
  <circle cx="557" cy="180" r="65" fill="#edf2f7" stroke="#cbd5e0" stroke-width="2"/>
  <!-- 80.93% arc: from 0 deg to ~291.3 deg -->
  <!-- Using SVG path for 80.93% segment -->
  <path d="M 557 115 A 65 65 0 1 1 498.4 208.5 L 557 180 Z" fill="#c53030"/>
  <circle cx="557" cy="180" r="38" fill="#ffffff"/>

  <text x="557" y="177" font-size="14" font-weight="bold" fill="#c53030" text-anchor="middle">80.93%</text>
  <text x="557" y="192" font-size="8.5" fill="#718096" text-anchor="middle">Tier Escalated</text>
  <text x="557" y="204" font-size="8" fill="#718096" text-anchor="middle">(1,974 / 2,439)</text>

  <!-- Legend & Stats Below Panel B -->
  <rect x="430" y="260" width="255" height="65" rx="3" fill="#f7fafc" stroke="#e2e8f0"/>
  <text x="440" y="278" font-size="9" font-weight="bold" fill="#1a202c">Wilson 95% Confidence Interval:</text>
  <text x="440" y="293" font-size="9.5" font-weight="bold" fill="#2b6cb0">[79.33%, 82.44%]</text>
  <text x="440" y="312" font-size="8.5" fill="#4a5568">Proves single-semester drops trigger tier flips in 4 of 5 cases.</text>
</svg>`;
  fs.writeFileSync(path.join(figDir, 'fig6_sobol_sensitivity.svg'), svg, 'utf8');
  console.log('Generated Fig 6');
}

// ==========================================
// FIGURE 7: Latency Percentile Distributions
// ==========================================
function generateFig7() {
  const width = 720;
  const height = 370;
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="${width}" height="${height}" viewBox="0 0 ${width} ${height}" style="background-color: #ffffff; font-family: 'Times New Roman', serif;">
  <defs>
    <filter id="shadow7" x="-5%" y="-5%" width="110%" height="110%">
      <feDropShadow dx="1" dy="2" stdDeviation="2" flood-color="#000000" flood-opacity="0.1"/>
    </filter>
  </defs>

  <rect x="20" y="15" width="680" height="30" rx="3" fill="#2d3748"/>
  <text x="360" y="35" font-size="14" font-weight="bold" fill="#ffffff" text-anchor="middle">SYSTEM RESPONSE LATENCY PERCENTILES ACROSS CORE ENDPOINTS (RQ7)</text>

  <!-- Main Chart Canvas -->
  <rect x="25" y="55" width="670" height="260" rx="5" fill="#ffffff" stroke="#cbd5e0" filter="url(#shadow7)"/>

  <!-- Y Axis Labels & Grid (0 to 90 ms) -->
  <!-- Scale: 200px height for 90ms => ~2.22 px per ms. Baseline y = 275 -->
  <!-- 0ms -> y=275, 20ms -> y=230, 40ms -> y=186, 60ms -> y=141, 80ms -> y=97 -->
  <g font-size="8.5" fill="#718096" text-anchor="end">
    <text x="65" y="278">0 ms</text>
    <line x1="75" y1="275" x2="675" y2="275" stroke="#e2e8f0" stroke-width="1"/>

    <text x="65" y="233">20 ms</text>
    <line x1="75" y1="230" x2="675" y2="230" stroke="#edf2f7" stroke-width="1"/>

    <text x="65" y="189">40 ms</text>
    <line x1="75" y1="186" x2="675" y2="186" stroke="#edf2f7" stroke-width="1"/>

    <text x="65" y="144">60 ms</text>
    <line x1="75" y1="141" x2="675" y2="141" stroke="#edf2f7" stroke-width="1"/>

    <text x="65" y="100">80 ms</text>
    <line x1="75" y1="97" x2="675" y2="97" stroke="#edf2f7" stroke-width="1"/>
  </g>

  <!-- Threshold line at 35ms (Sub-35ms operational ceiling) -->
  <!-- 35ms => y = 275 - (35 * 2.222) = 197.2 -->
  <line x1="75" y1="197" x2="675" y2="197" stroke="#e53e3e" stroke-width="1.2" stroke-dasharray="4,4"/>
  <text x="670" y="193" font-size="8" fill="#e53e3e" text-anchor="end" font-weight="bold">Operational Ceiling P_95 (35 ms)</text>

  <!-- 6 Endpoints -->
  <!-- Width per group: 90px. Centers: 130, 225, 320, 415, 510, 605 -->
  <!-- Colors: P50 = #2b6cb0 (Navy), P95 = #d69e2e (Gold), P99 = #c53030 (Red) -->

  <!-- 1. Dashboard: P50=30.76 (68.4px), P95=34.71 (77.1px), P99=80.37 (178.6px) -->
  <g transform="translate(100, 0)">
    <rect x="0" y="206.6" width="16" height="68.4" rx="2" fill="#2b6cb0"/>
    <rect x="18" y="197.9" width="16" height="77.1" rx="2" fill="#d69e2e"/>
    <rect x="36" y="96.4" width="16" height="178.6" rx="2" fill="#c53030"/>
    <text x="26" y="290" font-size="9" font-weight="bold" fill="#1a202c" text-anchor="middle">Dashboard</text>
    <text x="26" y="302" font-size="7.5" fill="#718096" text-anchor="middle">P50: 30.8 ms</text>
  </g>

  <!-- 2. Academic Results: P50=15.43 (34.3px), P95=17.40 (38.7px), P99=18.45 (41.0px) -->
  <g transform="translate(200, 0)">
    <rect x="0" y="240.7" width="16" height="34.3" rx="2" fill="#2b6cb0"/>
    <rect x="18" y="236.3" width="16" height="38.7" rx="2" fill="#d69e2e"/>
    <rect x="36" y="234.0" width="16" height="41.0" rx="2" fill="#c53030"/>
    <text x="26" y="290" font-size="9" font-weight="bold" fill="#1a202c" text-anchor="middle">Results</text>
    <text x="26" y="302" font-size="7.5" fill="#718096" text-anchor="middle">P50: 15.4 ms</text>
  </g>

  <!-- 3. Attendance: P50=15.49 (34.4px), P95=35.42 (78.7px), P99=40.16 (89.2px) -->
  <g transform="translate(300, 0)">
    <rect x="0" y="240.6" width="16" height="34.4" rx="2" fill="#2b6cb0"/>
    <rect x="18" y="196.3" width="16" height="78.7" rx="2" fill="#d69e2e"/>
    <rect x="36" y="185.8" width="16" height="89.2" rx="2" fill="#c53030"/>
    <text x="26" y="290" font-size="9" font-weight="bold" fill="#1a202c" text-anchor="middle">Attendance</text>
    <text x="26" y="302" font-size="7.5" fill="#718096" text-anchor="middle">P50: 15.5 ms</text>
  </g>

  <!-- 4. Margins: P50=15.70 (34.9px), P95=18.47 (41.0px), P99=22.37 (49.7px) -->
  <g transform="translate(400, 0)">
    <rect x="0" y="240.1" width="16" height="34.9" rx="2" fill="#2b6cb0"/>
    <rect x="18" y="234.0" width="16" height="41.0" rx="2" fill="#d69e2e"/>
    <rect x="36" y="225.3" width="16" height="49.7" rx="2" fill="#c53030"/>
    <text x="26" y="290" font-size="9" font-weight="bold" fill="#1a202c" text-anchor="middle">Margins</text>
    <text x="26" y="302" font-size="7.5" fill="#718096" text-anchor="middle">P50: 15.7 ms</text>
  </g>

  <!-- 5. GPA Sim: P50=15.20 (33.8px), P95=16.49 (36.6px), P99=20.13 (44.7px) -->
  <g transform="translate(500, 0)">
    <rect x="0" y="241.2" width="16" height="33.8" rx="2" fill="#2b6cb0"/>
    <rect x="18" y="238.4" width="16" height="36.6" rx="2" fill="#d69e2e"/>
    <rect x="36" y="230.3" width="16" height="44.7" rx="2" fill="#c53030"/>
    <text x="26" y="290" font-size="9" font-weight="bold" fill="#1a202c" text-anchor="middle">GPA Sim</text>
    <text x="26" y="302" font-size="7.5" fill="#718096" text-anchor="middle">P50: 15.2 ms</text>
  </g>

  <!-- 6. AI Assistant: P50=15.44 (34.3px), P95=21.93 (48.7px), P99=22.02 (48.9px) -->
  <g transform="translate(600, 0)">
    <rect x="0" y="240.7" width="16" height="34.3" rx="2" fill="#2b6cb0"/>
    <rect x="18" y="226.3" width="16" height="48.7" rx="2" fill="#d69e2e"/>
    <rect x="36" y="226.1" width="16" height="48.9" rx="2" fill="#c53030"/>
    <text x="26" y="290" font-size="9" font-weight="bold" fill="#1a202c" text-anchor="middle">AI Search*</text>
    <text x="26" y="302" font-size="7.5" fill="#718096" text-anchor="middle">P50: 15.4 ms</text>
  </g>

  <!-- Legend at Bottom -->
  <g transform="translate(180, 335)" font-size="9">
    <rect x="0" y="0" width="12" height="12" rx="2" fill="#2b6cb0"/>
    <text x="18" y="10" fill="#1a202c">P_50 Median</text>

    <rect x="110" y="0" width="12" height="12" rx="2" fill="#d69e2e"/>
    <text x="128" y="10" fill="#1a202c">P_95 (95th %ile)</text>

    <rect x="230" y="0" width="12" height="12" rx="2" fill="#c53030"/>
    <text x="248" y="10" fill="#1a202c">P_99 (99th %ile)</text>

    <text x="360" y="10" font-size="8" fill="#718096" font-style="italic">*pgvector search + template fallback</text>
  </g>
</svg>`;
  fs.writeFileSync(path.join(figDir, 'fig7_latency_distributions.svg'), svg, 'utf8');
  console.log('Generated Fig 7');
}

generateFig1();
generateFig2();
generateFig3();
generateFig4();
generateFig5();
generateFig6();
generateFig7();
console.log('All 7 figures generated successfully!');
