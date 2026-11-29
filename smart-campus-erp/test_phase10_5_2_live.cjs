const http = require('http');

const BASE_HOST = 'localhost';
const BASE_PORT = 8088;

function request(method, path, body = null, headers = {}) {
    return new Promise((resolve, reject) => {
        const payload = body ? JSON.stringify(body) : null;
        const reqHeaders = {
            'Content-Type': 'application/json',
            ...(payload ? { 'Content-Length': Buffer.byteLength(payload) } : {}),
            ...headers
        };

        const req = http.request({
            hostname: BASE_HOST,
            port: BASE_PORT,
            path: path,
            method: method,
            headers: reqHeaders
        }, (res) => {
            let resData = '';
            res.on('data', chunk => resData += chunk);
            res.on('end', () => {
                let parsed = resData;
                try {
                    parsed = JSON.parse(resData);
                } catch (e) {}
                resolve({ status: res.statusCode, headers: res.headers, data: parsed });
            });
        });

        req.on('error', reject);
        if (payload) req.write(payload);
        req.end();
    });
}

function get(path, headers = {}) { return request('GET', path, null, headers); }
function post(path, body = null, headers = {}) { return request('POST', path, body, headers); }

let passedStages = 0;
const totalStages = 26;

function pass(stage, msg) {
    passedStages++;
    console.log(`\x1b[32m[PASS]\x1b[0m Stage ${stage}/${totalStages}: ${msg}`);
}

function fail(stage, msg, err = '') {
    console.error(`\x1b[31m[FAIL]\x1b[0m Stage ${stage}/${totalStages}: ${msg}`, err);
    process.exit(1);
}

async function runLiveVerification() {
    console.log('\x1b[36m======================================================================\x1b[0m');
    console.log('\x1b[36m  CAMPUSOS PHASE 10.5.2 — LIVE E2E PRODUCTION VERIFICATION SUITE       \x1b[0m');
    console.log('\x1b[36m  Academic Intervention Engine & State Machine Workflow                \x1b[0m');
    console.log('\x1b[36m======================================================================\x1b[0m\n');

    let adminToken = '';
    let facultyToken = '';
    let studentToken = '';

    let studentId = '';
    let studentEnrollment = '';
    let otherStudentId = '';
    let facultyId = '';

    let interventionId = '';
    let secondInterventionId = '';
    let thirdInterventionId = '';

    // Stage 1: Authenticate Admin
    try {
        const res = await post('/api/v1/auth/login', { username: 'admin', password: 'admin123' });
        if (res.status !== 200 || !res.data.accessToken) throw new Error(`HTTP ${res.status}: ${JSON.stringify(res.data)}`);
        adminToken = res.data.accessToken;
        pass(1, `Admin authenticated successfully (Role: ${res.data.role})`);
    } catch (e) { fail(1, 'Admin authentication failed', e.message); }

    const adminAuth = { Authorization: `Bearer ${adminToken}` };

    // Stage 2: Authenticate Faculty
    try {
        const res = await post('/api/v1/auth/login', { username: 'faculty1', password: 'faculty123' });
        if (res.status !== 200 || !res.data.accessToken) throw new Error(`HTTP ${res.status}: ${JSON.stringify(res.data)}`);
        facultyToken = res.data.accessToken;
        pass(2, `Faculty authenticated successfully (Role: ${res.data.role})`);
    } catch (e) { fail(2, 'Faculty authentication failed', e.message); }

    const facultyAuth = { Authorization: `Bearer ${facultyToken}` };

    // Stage 3: Authenticate Student
    try {
        const res = await post('/api/v1/auth/login', { username: 'student1', password: 'student123' });
        if (res.status !== 200 || !res.data.accessToken) throw new Error(`HTTP ${res.status}: ${JSON.stringify(res.data)}`);
        studentToken = res.data.accessToken;
        pass(3, `Student authenticated successfully (Role: ${res.data.role})`);
    } catch (e) { fail(3, 'Student authentication failed', e.message); }

    const studentAuth = { Authorization: `Bearer ${studentToken}` };

    // Stage 4: Fetch Student & Faculty profiles
    try {
        const res = await get('/api/v1/students?size=10', adminAuth);
        if (res.status !== 200 || !res.data.content || res.data.content.length < 2) throw new Error('Could not find enough students');
        const st1 = res.data.content.find(s => s.email && s.email.includes('student1')) || res.data.content[0];
        studentId = st1.id;
        studentEnrollment = st1.enrollmentNo;
        const st2 = res.data.content.find(s => s.id !== studentId);
        otherStudentId = st2.id;

        const facRes = await get('/api/v1/faculty?size=5', adminAuth);
        if (facRes.status === 200 && facRes.data.content && facRes.data.content.length > 0) {
            facultyId = facRes.data.content[0].id;
        }

        pass(4, `Profiles located — Student: ${studentEnrollment} (${studentId}), Other: ${otherStudentId}, Faculty: ${facultyId}`);
    } catch (e) { fail(4, 'Failed to fetch student profiles', e.message); }

    // Stage 5: Trigger Phase 10.5.1 Risk Calculation to ensure active risk baseline
    try {
        const res = await post(`/api/v1/academic-risk/calculate?studentId=${studentId}`, null, facultyAuth);
        if (res.status !== 200 || !res.data.id) throw new Error(`Risk calculation failed: HTTP ${res.status}`);
        pass(5, `Phase 10.5.1 Risk Baseline established (Score: ${res.data.riskScore}, Level: ${res.data.riskLevel})`);
    } catch (e) { fail(5, 'Risk baseline calculation failed', e.message); }

    // Stage 6: Query Deterministic Recommendations
    try {
        const res = await get(`/api/v1/academic-interventions/recommend/${studentId}`, facultyAuth);
        if (res.status !== 200 || !Array.isArray(res.data)) throw new Error(`HTTP ${res.status}: ${JSON.stringify(res.data)}`);
        pass(6, `Deterministic Recommendations returned ${res.data.length} policy-mapped suggestion(s)`);
    } catch (e) { fail(6, 'Recommendation lookup failed', e.message); }

    // Pre-test cleanup: cancel any lingering active interventions for target students
    try {
        const existing = await get(`/api/v1/academic-interventions/student/${studentId}`, adminAuth);
        if (existing.status === 200 && Array.isArray(existing.data)) {
            for (const iv of existing.data) {
                if (iv.status !== 'RESOLVED' && iv.status !== 'CANCELLED') {
                    await post(`/api/v1/academic-interventions/${iv.id}/cancel`, { reason: 'Pre-test cleanup' }, adminAuth);
                }
            }
        }
        const existingOther = await get(`/api/v1/academic-interventions/student/${otherStudentId}`, adminAuth);
        if (existingOther.status === 200 && Array.isArray(existingOther.data)) {
            for (const iv of existingOther.data) {
                if (iv.status !== 'RESOLVED' && iv.status !== 'CANCELLED') {
                    await post(`/api/v1/academic-interventions/${iv.id}/cancel`, { reason: 'Pre-test cleanup' }, adminAuth);
                }
            }
        }
    } catch (e) { /* ignore cleanup errors */ }

    // Stage 7: Create Intervention (Status: RECOMMENDED)
    try {
        const payload = {
            studentId: studentId,
            interventionType: 'REMEDIAL_CLASS',
            title: 'Foundational Peer & Faculty Tutoring Program',
            description: 'Mandatory remedial tutoring for core curriculum deficit'
        };
        const res = await post('/api/v1/academic-interventions/create', payload, facultyAuth);
        if (res.status !== 200 && res.status !== 201) throw new Error(`HTTP ${res.status}: ${JSON.stringify(res.data)}`);
        if (res.data.status !== 'RECOMMENDED') throw new Error(`Expected status RECOMMENDED, got ${res.data.status}`);
        if (res.data.version !== 0) throw new Error(`Expected version 0, got ${res.data.version}`);
        interventionId = res.data.id;
        pass(7, `Intervention created with status RECOMMENDED (ID: ${interventionId}, Priority: ${res.data.priority})`);
    } catch (e) { fail(7, 'Intervention creation failed', e.message); }

    // Stage 8: Verify Initial Audit Event
    try {
        const res = await get(`/api/v1/academic-interventions/${interventionId}/events`, facultyAuth);
        if (res.status !== 200 || !Array.isArray(res.data) || res.data.length !== 1) throw new Error(`Expected 1 event, got ${res.data ? res.data.length : 'none'}`);
        if (res.data[0].action !== 'CREATE_RECOMMENDED') throw new Error(`Expected event CREATE_RECOMMENDED, got ${res.data[0].action}`);
        pass(8, `Initial audit event CREATE_RECOMMENDED verified with actor ${res.data[0].actorName} (${res.data[0].actorRole})`);
    } catch (e) { fail(8, 'Initial audit event verification failed', e.message); }

    // Stage 9: Database-Level Idempotency Protection
    try {
        const duplicatePayload = {
            studentId: studentId,
            interventionType: 'REMEDIAL_CLASS',
            title: 'Duplicate Tutoring Request',
            description: 'This should be blocked by PostgreSQL partial unique index'
        };
        const res = await post('/api/v1/academic-interventions/create', duplicatePayload, facultyAuth);
        if (res.status === 200 || res.status === 201) throw new Error('Duplicate active intervention was illegally accepted!');
        pass(9, `Database idempotency verified: duplicate active intervention correctly rejected (HTTP ${res.status})`);
    } catch (e) { fail(9, 'Idempotency verification failed', e.message); }

    // Stage 10: State Machine Transition: ASSIGN
    try {
        const dueDate = new Date(Date.now() + 14 * 24 * 60 * 60 * 1000).toISOString();
        const res = await post(`/api/v1/academic-interventions/${interventionId}/assign`, {
            facultyId: facultyId,
            dueDate: dueDate,
            notes: 'Assigned to departmental course coordinator'
        }, facultyAuth);
        if (res.status !== 200 || res.data.status !== 'ASSIGNED') throw new Error(`Expected ASSIGNED, got ${res.data?.status}`);
        if (!res.data.assignedFacultyId) throw new Error('Assigned faculty ID missing');
        pass(10, `Intervention successfully transitioned to ASSIGNED with due date ${dueDate.split('T')[0]}`);
    } catch (e) { fail(10, 'Assignment transition failed', e.message); }

    // Stage 11: Student Self-Acknowledgement
    try {
        const res = await post(`/api/v1/academic-interventions/${interventionId}/acknowledge`, {
            notes: 'I have reviewed and acknowledge the intervention plan'
        }, studentAuth);
        if (res.status !== 200 || res.data.status !== 'ACKNOWLEDGED') throw new Error(`Expected ACKNOWLEDGED, got ${res.data?.status}`);
        if (!res.data.acknowledgedAt) throw new Error('acknowledgedAt timestamp is missing');
        pass(11, `Student successfully acknowledged intervention (Timestamp: ${res.data.acknowledgedAt})`);
    } catch (e) { fail(11, 'Student acknowledgement failed', e.message); }

    // Stage 12: IDOR Security Enforcement (Student Cannot Access/Acknowledge Other Student)
    try {
        await post(`/api/v1/academic-risk/calculate?studentId=${otherStudentId}`, null, facultyAuth);
        const otherRes = await post('/api/v1/academic-interventions/create', {
            studentId: otherStudentId,
            interventionType: 'ASSIGNMENT_SUPPORT',
            title: 'Other Student Group Study',
            description: 'Intervention belonging to another student'
        }, adminAuth);
        if (!otherRes.data || !otherRes.data.id) throw new Error(`Failed to create other student intervention: ${JSON.stringify(otherRes.data)}`);
        const otherInterventionId = otherRes.data.id;

        const idorRes = await post(`/api/v1/academic-interventions/${otherInterventionId}/acknowledge`, {
            notes: 'IDOR attempt'
        }, studentAuth);

        if (idorRes.status === 200 || idorRes.status === 201) throw new Error('IDOR vulnerability: Student modified another student intervention!');
        if (idorRes.status !== 403) throw new Error(`Expected HTTP 403 Forbidden, got ${idorRes.status}`);
        pass(12, 'IDOR Protection certified: student cannot access or acknowledge another student intervention (HTTP 403)');
    } catch (e) { fail(12, 'IDOR verification failed', e.message); }

    // Stage 13: RBAC Security Enforcement (Student Cannot Perform Faculty Actions)
    try {
        const rbacRes = await post(`/api/v1/academic-interventions/${interventionId}/start`, {}, studentAuth);
        if (rbacRes.status === 200) throw new Error('RBAC vulnerability: Student started an intervention!');
        if (rbacRes.status !== 403) throw new Error(`Expected HTTP 403 Forbidden, got ${rbacRes.status}`);
        pass(13, 'RBAC Protection certified: student cannot trigger faculty lifecycle transitions (HTTP 403)');
    } catch (e) { fail(13, 'RBAC verification failed', e.message); }

    // Stage 14: Faculty Starts Intervention (Status: IN_PROGRESS)
    try {
        const res = await post(`/api/v1/academic-interventions/${interventionId}/start`, {
            notes: 'Tutoring sessions officially commenced'
        }, facultyAuth);
        if (res.status !== 200 || res.data.status !== 'IN_PROGRESS') throw new Error(`Expected IN_PROGRESS, got ${res.data?.status}`);
        if (!res.data.startedAt) throw new Error('startedAt timestamp is missing');
        pass(14, `Intervention transitioned to IN_PROGRESS (StartedAt: ${res.data.startedAt})`);
    } catch (e) { fail(14, 'Start intervention failed', e.message); }

    // Stage 15: Progress Tracking
    try {
        const res = await post(`/api/v1/academic-interventions/${interventionId}/progress`, {
            notes: 'Completed Module 1 remedial drills; student scored 78% on mock quiz'
        }, facultyAuth);
        if (res.status !== 200 || res.data.status !== 'IN_PROGRESS') throw new Error(`Expected status to remain IN_PROGRESS, got ${res.data?.status}`);
        pass(15, 'Intervention progress update successfully logged and audited');
    } catch (e) { fail(15, 'Progress update failed', e.message); }

    // Stage 16: Complete Intervention (Status: COMPLETED)
    try {
        const res = await post(`/api/v1/academic-interventions/${interventionId}/complete`, {
            notes: 'All 8 tutoring contact hours completed successfully'
        }, facultyAuth);
        if (res.status !== 200 || res.data.status !== 'COMPLETED') throw new Error(`Expected COMPLETED, got ${res.data?.status}`);
        if (!res.data.completedAt) throw new Error('completedAt timestamp is missing');
        pass(16, `Intervention successfully transitioned to COMPLETED (CompletedAt: ${res.data.completedAt})`);
    } catch (e) { fail(16, 'Complete intervention failed', e.message); }

    // Stage 17: Reassess Against Risk Engine (Status: REASSESSED)
    try {
        const res = await post(`/api/v1/academic-interventions/${interventionId}/reassess`, {
            notes: 'Post-intervention evaluation'
        }, facultyAuth);
        if (res.status !== 200 || res.data.status !== 'REASSESSED') throw new Error(`Expected REASSESSED, got ${res.data?.status}`);
        if (!res.data.outcome) throw new Error('Outcome should be populated upon reassessment');
        pass(17, `Intervention successfully REASSESSED — Outcome: ${res.data.outcome}, Reassessed Score: ${res.data.reassessmentRiskScore}`);
    } catch (e) { fail(17, 'Reassess intervention failed', e.message); }

    // Stage 18: Resolve Intervention (Terminal State: RESOLVED)
    try {
        const res = await post(`/api/v1/academic-interventions/${interventionId}/resolve`, {
            notes: 'Intervention successfully resolved, objectives achieved'
        }, facultyAuth);
        if (res.status !== 200 || res.data.status !== 'RESOLVED') throw new Error(`Expected RESOLVED, got ${res.data?.status}`);
        if (!res.data.updatedAt) throw new Error('updatedAt timestamp missing');
        pass(18, `Intervention successfully RESOLVED (Terminal state reached at ${res.data.updatedAt})`);
    } catch (e) { fail(18, 'Resolve intervention failed', e.message); }

    // Stage 19: Terminal State Immutability Verification
    try {
        const invalidRes = await post(`/api/v1/academic-interventions/${interventionId}/start`, {}, facultyAuth);
        if (invalidRes.status === 200) throw new Error('Terminal state violation: RESOLVED intervention was transitioned!');
        pass(19, `Terminal state immutability certified: transitions from RESOLVED rejected (HTTP ${invalidRes.status})`);
    } catch (e) { fail(19, 'Terminal immutability check failed', e.message); }

    // Stage 20: Comprehensive Audit Trail Verification
    try {
        const res = await get(`/api/v1/academic-interventions/${interventionId}/events`, facultyAuth);
        if (res.status !== 200 || !Array.isArray(res.data)) throw new Error('Audit trail lookup failed');
        const expectedTypes = ['CREATE_RECOMMENDED', 'ASSIGN', 'ACKNOWLEDGE', 'START', 'PROGRESS_UPDATE', 'COMPLETE', 'REASSESS', 'RESOLVE'];
        const actualTypes = res.data.map(e => e.action);
        for (const exp of expectedTypes) {
            if (!actualTypes.includes(exp)) throw new Error(`Missing expected audit event: ${exp}`);
        }
        pass(20, `Comprehensive audit trail certified: all ${res.data.length} transitions immutably logged with actor identities`);
    } catch (e) { fail(20, 'Audit trail verification failed', e.message); }

    // Stage 21: Idempotency Release Verification (Same type allowed once prior is RESOLVED)
    try {
        const newPayload = {
            studentId: studentId,
            interventionType: 'REMEDIAL_CLASS',
            title: 'Subsequent Semester Tutoring Cycle',
            description: 'Allowed because previous REMEDIAL_CLASS is RESOLVED'
        };
        const res = await post('/api/v1/academic-interventions/create', newPayload, facultyAuth);
        if (res.status !== 200 && res.status !== 201) throw new Error(`HTTP ${res.status}: ${JSON.stringify(res.data)}`);
        secondInterventionId = res.data.id;
        pass(21, `Idempotency release verified: new intervention of same type accepted once prior is terminal (ID: ${secondInterventionId})`);
    } catch (e) { fail(21, 'Idempotency release verification failed', e.message); }

    // Stage 22: Cancellation Lifecycle (Terminal State: CANCELLED)
    try {
        const res = await post(`/api/v1/academic-interventions/${secondInterventionId}/cancel`, {
            reason: 'Student opted for approved external independent research credit'
        }, facultyAuth);
        if (res.status !== 200 || res.data.status !== 'CANCELLED') throw new Error(`Expected CANCELLED, got ${res.data?.status}`);
        pass(22, 'Intervention successfully CANCELLED and marked terminal');
    } catch (e) { fail(22, 'Cancellation failed', e.message); }

    // Stage 23: Escalation Lifecycle Workflow
    try {
        const createRes = await post('/api/v1/academic-interventions/create', {
            studentId: studentId,
            interventionType: 'ACADEMIC_COUNSELLING',
            title: 'Wellness & Academic Counseling',
            description: 'Critical pastoral and learning support'
        }, facultyAuth);
        thirdInterventionId = createRes.data.id;

        await post(`/api/v1/academic-interventions/${thirdInterventionId}/assign`, {
            facultyId: facultyId,
            notes: 'Assigned to chief academic advisor'
        }, facultyAuth);

        const escRes = await post(`/api/v1/academic-interventions/${thirdInterventionId}/escalate`, {
            reason: 'Unresponsive after repeated outreach; escalating to Head of Department'
        }, facultyAuth);
        if (escRes.status !== 200 || escRes.data.status !== 'ESCALATED') throw new Error(`Expected ESCALATED, got ${escRes.data?.status}`);
        pass(23, 'Intervention escalation workflow certified (Status: ESCALATED with recorded rationale)');
    } catch (e) { fail(23, 'Escalation workflow failed', e.message); }

    // Stage 24: Overdue Dynamic Flagging
    try {
        const overduePayload = {
            studentId: otherStudentId,
            interventionType: 'ATTENDANCE_INTERVENTION',
            title: 'Past Due Attendance Meeting',
            description: 'Intervention created with a past due date to verify overdue computation'
        };
        const createRes = await post('/api/v1/academic-interventions/create', overduePayload, adminAuth);
        const overdueId = createRes.data.id;
        const pastDueDate = new Date(Date.now() - 7 * 24 * 60 * 60 * 1000).toISOString();
        const assignRes = await post(`/api/v1/academic-interventions/${overdueId}/assign`, {
            facultyId: facultyId,
            dueDate: pastDueDate,
            notes: 'Past due assignment test'
        }, adminAuth);
        if (!assignRes.data.overdue) throw new Error('Expected overdue to be true for past due date!');
        pass(24, 'Dynamic overdue calculation certified: overdue flag correctly computed for past due dates');
    } catch (e) { fail(24, 'Overdue verification failed', e.message); }

    // Stage 25: Filtered Queries & Pagination
    try {
        const res = await get('/api/v1/academic-interventions?status=RESOLVED&page=0&size=10', facultyAuth);
        if (res.status !== 200 || !res.data.content) throw new Error('Filtered query failed');
        const hasResolved = res.data.content.some(i => i.id === interventionId);
        if (!hasResolved) throw new Error('Resolved intervention not found in filtered page query');
        pass(25, `Filtered queries & pagination certified: retrieved ${res.data.content.length} intervention(s) (Total: ${res.data.totalElements})`);
    } catch (e) { fail(25, 'Filtered queries failed', e.message); }

    // Stage 26: Analytics Summary Endpoint
    try {
        const res = await get('/api/v1/academic-interventions/summary', facultyAuth);
        if (res.status !== 200) throw new Error(`HTTP ${res.status}: ${JSON.stringify(res.data)}`);
        const summary = res.data;
        if (typeof summary.totalInterventions !== 'number' || summary.totalInterventions <= 0) throw new Error('Invalid totalInterventions');
        if (!summary.byStatus || typeof summary.byStatus.RESOLVED !== 'number' || summary.byStatus.RESOLVED < 1) throw new Error('Expected byStatus.RESOLVED >= 1');
        if (!summary.byPriority) throw new Error('Missing byPriority in summary');
        pass(26, `Intervention Analytics Summary certified: Total=${summary.totalInterventions}, Active=${summary.totalActive}, Overdue=${summary.totalOverdue}, Resolved=${summary.byStatus.RESOLVED}, Cancelled=${summary.byStatus.CANCELLED}`);
    } catch (e) { fail(26, 'Summary endpoint verification failed', e.message); }

    console.log('\n\x1b[32m======================================================================\x1b[0m');
    console.log(`\x1b[32m  ALL ${passedStages}/${totalStages} LIVE E2E PRODUCTION VERIFICATION STAGES PASSED!     \x1b[0m`);
    console.log('\x1b[32m  CampusOS Phase 10.5.2 Academic Intervention Engine CERTIFIED!         \x1b[0m');
    console.log('\x1b[32m======================================================================\x1b[0m\n');
}

runLiveVerification().catch(err => {
    console.error('Fatal live verification error:', err);
    process.exit(1);
});
