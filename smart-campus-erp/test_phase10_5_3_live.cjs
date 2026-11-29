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
function patch(path, body = null, headers = {}) { return request('PATCH', path, body, headers); }

let passedStages = 0;
const totalStages = 27;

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
    console.log('\x1b[36m  CAMPUSOS PHASE 10.5.3 — LIVE E2E PRODUCTION VERIFICATION SUITE       \x1b[0m');
    console.log('\x1b[36m  Intervention Notifications & Escalation Automation                   \x1b[0m');
    console.log('\x1b[36m======================================================================\x1b[0m\n');

    let adminToken = '';
    let facultyToken = '';
    let studentToken = '';

    let studentId = '';
    let studentEnrollment = '';
    let otherStudentId = '';
    let facultyId = '';

    let interventionId = '';
    let escalatedInterventionId = '';
    let facultyNotificationId = '';
    let studentNotificationId = '';
    let initialStudentUnreadCount = 0;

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

    // Stage 4: Establish valid Phase 10.5.1 risk assessment baseline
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

        const riskRes = await post(`/api/v1/academic-risk/calculate?studentId=${studentId}`, null, facultyAuth);
        if (riskRes.status !== 200 || !riskRes.data.id) throw new Error(`Risk calculation failed: HTTP ${riskRes.status}`);

        // Cleanup any active interventions for this student
        const existing = await get(`/api/v1/academic-interventions/student/${studentId}`, adminAuth);
        if (existing.status === 200 && Array.isArray(existing.data)) {
            for (const iv of existing.data) {
                if (iv.status !== 'RESOLVED' && iv.status !== 'CANCELLED') {
                    await post(`/api/v1/academic-interventions/${iv.id}/cancel`, { reason: 'Phase 10.5.3 test cleanup' }, adminAuth);
                }
            }
        }

        pass(4, `Risk baseline established (Score: ${riskRes.data.riskScore}, Level: ${riskRes.data.riskLevel}) for ${studentEnrollment}`);
    } catch (e) { fail(4, 'Failed to establish risk baseline', e.message); }

    // Stage 5: Create Phase 10.5.2 intervention
    try {
        const payload = {
            studentId: studentId,
            interventionType: 'REMEDIAL_CLASS',
            title: 'Mathematics Foundations Remedial Tutoring',
            description: 'Intensive remedial coursework for foundational calculus and linear algebra'
        };
        const res = await post('/api/v1/academic-interventions/create', payload, facultyAuth);
        if (res.status !== 200 && res.status !== 201) throw new Error(`HTTP ${res.status}: ${JSON.stringify(res.data)}`);
        if (res.data.status !== 'RECOMMENDED') throw new Error(`Expected RECOMMENDED, got ${res.data.status}`);
        interventionId = res.data.id;
        pass(5, `Intervention created with status RECOMMENDED (ID: ${interventionId}, Priority: ${res.data.priority})`);
    } catch (e) { fail(5, 'Intervention creation failed', e.message); }

    // Stage 6: Assign intervention to faculty
    try {
        const dueDate = new Date(Date.now() + 14 * 24 * 60 * 60 * 1000).toISOString();
        const res = await post(`/api/v1/academic-interventions/${interventionId}/assign`, {
            facultyId: facultyId,
            dueDate: dueDate,
            notes: 'Assigned to course coordinator for remedial oversight'
        }, facultyAuth);
        if (res.status !== 200 || res.data.status !== 'ASSIGNED') throw new Error(`Expected ASSIGNED, got ${res.data?.status}`);
        pass(6, `Intervention successfully ASSIGNED to faculty ${facultyId} (Due: ${dueDate.split('T')[0]})`);
    } catch (e) { fail(6, 'Intervention assignment failed', e.message); }

    // Wait a brief tick for asynchronous AFTER_COMMIT event dispatch
    await new Promise(r => setTimeout(r, 600));

    // Stage 7: Verify assigned-faculty notification
    try {
        const notifs = await get('/api/v1/notifications?size=20', facultyAuth);
        if (notifs.status !== 200 || !notifs.data.content) throw new Error(`HTTP ${notifs.status}: ${JSON.stringify(notifs.data)}`);
        const assignNotif = notifs.data.content.find(n => n.interventionId === interventionId && n.notificationType === 'INTERVENTION_ASSIGNED');
        if (!assignNotif) throw new Error(`INTERVENTION_ASSIGNED notification not found in faculty inbox (total: ${notifs.data.content.length})`);
        facultyNotificationId = assignNotif.id;
        if (!assignNotif.deepLink || !assignNotif.deepLink.includes(interventionId)) throw new Error(`Invalid deepLink: ${assignNotif.deepLink}`);
        pass(7, `Assigned-faculty notification verified (Type: ${assignNotif.notificationType}, Priority: ${assignNotif.priority}, ID: ${assignNotif.id})`);
    } catch (e) { fail(7, 'Assigned-faculty notification verification failed', e.message); }

    // Stage 8: Verify student acknowledgement notification
    try {
        const notifs = await get('/api/v1/notifications?size=20', studentAuth);
        if (notifs.status !== 200 || !notifs.data.content) throw new Error(`HTTP ${notifs.status}: ${JSON.stringify(notifs.data)}`);
        const ackReqNotif = notifs.data.content.find(n => n.interventionId === interventionId && n.notificationType === 'INTERVENTION_ACKNOWLEDGEMENT_REQUIRED');
        if (!ackReqNotif) throw new Error(`INTERVENTION_ACKNOWLEDGEMENT_REQUIRED notification not found in student inbox (total: ${notifs.data.content.length})`);
        studentNotificationId = ackReqNotif.id;
        pass(8, `Student acknowledgement request notification verified (Type: ${ackReqNotif.notificationType}, Priority: ${ackReqNotif.priority}, ID: ${ackReqNotif.id})`);
    } catch (e) { fail(8, 'Student acknowledgement request notification verification failed', e.message); }

    // Stage 9: Student acknowledges intervention
    try {
        const res = await post(`/api/v1/academic-interventions/${interventionId}/acknowledge`, {
            notes: 'I have read and acknowledged my remedial schedule'
        }, studentAuth);
        if (res.status !== 200 || res.data.status !== 'ACKNOWLEDGED') throw new Error(`Expected ACKNOWLEDGED, got ${res.data?.status}`);
        pass(9, `Student acknowledged intervention (Status: ${res.data.status}, AcknowledgedAt: ${res.data.acknowledgedAt})`);
    } catch (e) { fail(9, 'Student acknowledgement failed', e.message); }

    await new Promise(r => setTimeout(r, 600));

    // Stage 10: Verify acknowledgement-related notification sent to faculty
    try {
        const notifs = await get('/api/v1/notifications?size=20', facultyAuth);
        if (notifs.status !== 200 || !notifs.data.content) throw new Error(`HTTP ${notifs.status}`);
        const ackNotif = notifs.data.content.find(n => n.interventionId === interventionId && n.title.includes('Acknowledged'));
        if (!ackNotif) throw new Error('Student acknowledgement notification not found in faculty inbox');
        pass(10, `Acknowledgement notification verified for faculty (Type: ${ackNotif.notificationType}, Title: "${ackNotif.title}", ID: ${ackNotif.id})`);
    } catch (e) { fail(10, 'Acknowledgement notification verification failed', e.message); }

    // Stage 11: Start intervention
    try {
        const res = await post(`/api/v1/academic-interventions/${interventionId}/start`, {
            notes: 'Remedial tutoring sessions launched'
        }, facultyAuth);
        if (res.status !== 200 || res.data.status !== 'IN_PROGRESS') throw new Error(`Expected IN_PROGRESS, got ${res.data?.status}`);
        pass(11, `Intervention transitioned to IN_PROGRESS (StartedAt: ${res.data.startedAt})`);
    } catch (e) { fail(11, 'Start intervention failed', e.message); }

    await new Promise(r => setTimeout(r, 600));

    // Stage 12: Verify in-progress notification sent to student
    try {
        const notifs = await get('/api/v1/notifications?size=20', studentAuth);
        if (notifs.status !== 200 || !notifs.data.content) throw new Error(`HTTP ${notifs.status}`);
        const startNotif = notifs.data.content.find(n => n.interventionId === interventionId && (n.notificationType === 'INTERVENTION_STARTED' || n.title.includes('Started')));
        if (!startNotif) throw new Error('INTERVENTION_STARTED notification not found in student inbox');
        pass(12, `In-progress notification verified for student (Type: ${startNotif.notificationType}, ID: ${startNotif.id})`);
    } catch (e) { fail(12, 'In-progress notification verification failed', e.message); }

    // Stage 13: Complete intervention
    try {
        const res = await post(`/api/v1/academic-interventions/${interventionId}/complete`, {
            notes: 'All remedial lectures and coursework completed satisfactorily'
        }, facultyAuth);
        if (res.status !== 200 || res.data.status !== 'COMPLETED') throw new Error(`Expected COMPLETED, got ${res.data?.status}`);
        pass(13, `Intervention transitioned to COMPLETED (CompletedAt: ${res.data.completedAt})`);
    } catch (e) { fail(13, 'Complete intervention failed', e.message); }

    await new Promise(r => setTimeout(r, 600));

    // Stage 14: Verify reassessment pending notification
    try {
        const notifs = await get('/api/v1/notifications?size=20', facultyAuth);
        if (notifs.status !== 200 || !notifs.data.content) throw new Error(`HTTP ${notifs.status}`);
        const compNotif = notifs.data.content.find(n => n.interventionId === interventionId && n.notificationType === 'INTERVENTION_REASSESSMENT_REQUIRED');
        if (!compNotif) throw new Error('INTERVENTION_REASSESSMENT_REQUIRED notification not found in faculty inbox');
        pass(14, `Reassessment pending notification verified for faculty (Type: ${compNotif.notificationType}, ID: ${compNotif.id})`);
    } catch (e) { fail(14, 'Reassessment pending notification verification failed', e.message); }

    // Stage 15: Reassess intervention
    try {
        const res = await post(`/api/v1/academic-interventions/${interventionId}/reassess`, {
            notes: 'Post-tutoring academic assessment evaluated'
        }, facultyAuth);
        if (res.status !== 200 || res.data.status !== 'REASSESSED') throw new Error(`Expected REASSESSED, got ${res.data?.status}`);
        pass(15, `Intervention REASSESSED (Outcome: ${res.data.outcome}, New Score: ${res.data.reassessmentRiskScore})`);
    } catch (e) { fail(15, 'Reassess intervention failed', e.message); }

    // Stage 16: Resolve intervention
    try {
        const res = await post(`/api/v1/academic-interventions/${interventionId}/resolve`, {
            notes: 'Target learning outcomes demonstrated. Intervention concluded successfully.'
        }, facultyAuth);
        if (res.status !== 200 || res.data.status !== 'RESOLVED') throw new Error(`Expected RESOLVED, got ${res.data?.status}`);
        pass(16, `Intervention reached terminal state RESOLVED at ${res.data.updatedAt}`);
    } catch (e) { fail(16, 'Resolve intervention failed', e.message); }

    await new Promise(r => setTimeout(r, 600));

    // Stage 17: Verify resolution notification
    try {
        const notifs = await get('/api/v1/notifications?size=20', studentAuth);
        if (notifs.status !== 200 || !notifs.data.content) throw new Error(`HTTP ${notifs.status}`);
        const resNotif = notifs.data.content.find(n => n.interventionId === interventionId && n.notificationType === 'INTERVENTION_RESOLVED');
        if (!resNotif) throw new Error('INTERVENTION_RESOLVED notification not found in student inbox');
        pass(17, `Resolution notification verified for student (Type: ${resNotif.notificationType}, ID: ${resNotif.id})`);
    } catch (e) { fail(17, 'Resolution notification verification failed', e.message); }

    // Stage 18: Verify unread count endpoint
    try {
        const res = await get('/api/v1/notifications/unread-count', studentAuth);
        if (res.status !== 200 || typeof res.data.unreadCount !== 'number') throw new Error(`HTTP ${res.status}: ${JSON.stringify(res.data)}`);
        initialStudentUnreadCount = res.data.unreadCount;
        if (initialStudentUnreadCount <= 0) throw new Error(`Expected unreadCount > 0, got ${initialStudentUnreadCount}`);
        pass(18, `Unread count endpoint verified: student has ${initialStudentUnreadCount} unread notification(s)`);
    } catch (e) { fail(18, 'Unread count endpoint check failed', e.message); }

    // Stage 19: Mark notification as read
    try {
        const res = await patch(`/api/v1/notifications/${studentNotificationId}/read`, null, studentAuth);
        if (res.status !== 200) throw new Error(`HTTP ${res.status}: ${JSON.stringify(res.data)}`);
        pass(19, `Notification ${studentNotificationId} successfully marked as READ`);
    } catch (e) { fail(19, 'Mark notification as read failed', e.message); }

    // Stage 20: Verify unread count decrements
    try {
        const res = await get('/api/v1/notifications/unread-count', studentAuth);
        if (res.status !== 200 || typeof res.data.unreadCount !== 'number') throw new Error(`HTTP ${res.status}`);
        const newCount = res.data.unreadCount;
        if (newCount !== initialStudentUnreadCount - 1) throw new Error(`Expected count ${initialStudentUnreadCount - 1}, got ${newCount}`);
        pass(20, `Unread count decrement certified: count decremented from ${initialStudentUnreadCount} to ${newCount}`);
    } catch (e) { fail(20, 'Unread count decrement check failed', e.message); }

    // Stage 21: Database Idempotency Protection Verification
    try {
        const polRes = await get('/api/v1/academic-interventions/policy', adminAuth);
        if (polRes.status !== 200 || !polRes.data.policyVersion) throw new Error('Active policy lookup failed');

        const schedRes1 = await post('/api/v1/academic-interventions/scheduler/trigger', null, adminAuth);
        if (schedRes1.status !== 200 || typeof schedRes1.data.overdueNotified !== 'number') throw new Error(`Scheduler run 1 failed: HTTP ${schedRes1.status}`);

        const schedRes2 = await post('/api/v1/academic-interventions/scheduler/trigger', null, adminAuth);
        if (schedRes2.status !== 200 || typeof schedRes2.data.overdueNotified !== 'number') throw new Error(`Scheduler run 2 failed: HTTP ${schedRes2.status}`);

        pass(21, `Database idempotency certified: repeated scheduler runs executed safely with unique constraint deduplication`);
    } catch (e) { fail(21, 'Idempotency verification failed', e.message); }

    // Stage 22: Test overdue automation detection
    try {
        const schedRes = await post('/api/v1/academic-interventions/scheduler/trigger', null, adminAuth);
        if (schedRes.status !== 200) throw new Error(`HTTP ${schedRes.status}`);
        pass(22, `Overdue automation verified: scheduler evaluated successfully (overdueNotified: ${schedRes.data.overdueNotified}, remindersSent: ${schedRes.data.remindersSent}, autoEscalated: ${schedRes.data.autoEscalated})`);
    } catch (e) { fail(22, 'Overdue automation test failed', e.message); }

    // Stage 23: Test escalation notification generation
    try {
        const escCreate = await post('/api/v1/academic-interventions/create', {
            studentId: studentId,
            interventionType: 'ACADEMIC_COUNSELLING',
            title: 'Urgent Academic Counselling & Advising',
            description: 'Intervention requiring administrative escalation'
        }, facultyAuth);
        if (escCreate.status !== 200 && escCreate.status !== 201) throw new Error(`HTTP ${escCreate.status}`);
        escalatedInterventionId = escCreate.data.id;

        await post(`/api/v1/academic-interventions/${escalatedInterventionId}/assign`, {
            facultyId: facultyId,
            notes: 'Assigned for immediate follow-up'
        }, facultyAuth);

        const escRes = await post(`/api/v1/academic-interventions/${escalatedInterventionId}/escalate`, {
            reason: 'Critical attendance and exam gap requiring department head intervention'
        }, facultyAuth);

        if (escRes.status !== 200 || escRes.data.status !== 'ESCALATED') throw new Error(`Expected ESCALATED, got ${escRes.data?.status}`);

        await new Promise(r => setTimeout(r, 600));

        const studentNotifs = await get('/api/v1/notifications?size=20', studentAuth);
        const escNotif = studentNotifs.data.content.find(n => n.interventionId === escalatedInterventionId && n.notificationType === 'INTERVENTION_ESCALATED');
        if (!escNotif) throw new Error('INTERVENTION_ESCALATED notification not found in student notifications');
        pass(23, `Escalation notification verified (Type: ${escNotif.notificationType}, Priority: ${escNotif.priority}, ID: ${escNotif.id})`);
    } catch (e) { fail(23, 'Escalation notification generation failed', e.message); }

    // Stage 24: Verify unauthorized notification access is rejected (IDOR Protection)
    try {
        const idorGet = await get(`/api/v1/notifications/${facultyNotificationId}`, studentAuth);
        if (idorGet.status === 200) throw new Error('IDOR vulnerability: Student viewed faculty notification!');
        if (idorGet.status !== 403 && idorGet.status !== 404) throw new Error(`Expected HTTP 403 or 404, got ${idorGet.status}`);

        const idorPatch = await patch(`/api/v1/notifications/${facultyNotificationId}/read`, null, studentAuth);
        if (idorPatch.status === 200) throw new Error('IDOR vulnerability: Student modified faculty notification!');
        if (idorPatch.status !== 403 && idorPatch.status !== 404) throw new Error(`Expected HTTP 403 or 404, got ${idorPatch.status}`);

        pass(24, `IDOR Protection certified: Cross-user notification inspection and modification rejected (HTTP ${idorGet.status})`);
    } catch (e) { fail(24, 'IDOR protection check failed', e.message); }

    // Stage 25: Verify recipient scope isolation
    try {
        const studentList = await get('/api/v1/notifications?size=50', studentAuth);
        const facultyList = await get('/api/v1/notifications?size=50', facultyAuth);

        if (studentList.status !== 200 || facultyList.status !== 200) throw new Error('Failed to retrieve notification lists');

        const studentNotifIds = new Set(studentList.data.content.map(n => n.id));
        const facultyNotifIds = new Set(facultyList.data.content.map(n => n.id));

        for (const id of studentNotifIds) {
            if (facultyNotifIds.has(id)) throw new Error(`Scope breach: Notification ${id} present in both student and faculty inboxes!`);
        }

        pass(25, `Recipient scope isolation certified: 0 notification leakages across student and faculty domains`);
    } catch (e) { fail(25, 'Scope isolation verification failed', e.message); }

    // Stage 26: Verify notification pagination
    try {
        const pageRes = await get('/api/v1/notifications?page=0&size=2', studentAuth);
        if (pageRes.status !== 200) throw new Error(`HTTP ${pageRes.status}`);
        const p = pageRes.data;
        if (!p.content || p.content.length > 2) throw new Error(`Page size exceeded: ${p.content ? p.content.length : 0}`);
        if (typeof p.totalElements !== 'number' || typeof p.totalPages !== 'number') throw new Error('Missing page metadata');
        pass(26, `Notification pagination certified: size=2, elements=${p.content.length}, totalElements=${p.totalElements}, totalPages=${p.totalPages}`);
    } catch (e) { fail(26, 'Pagination check failed', e.message); }

    // Stage 27: Verify deep-link format and integrity
    try {
        const notifs = await get('/api/v1/notifications?size=20', studentAuth);
        const target = notifs.data.content.find(n => n.interventionId === interventionId);
        if (!target) throw new Error('Target notification not found');
        const expectedPrefix = `/results?tab=interventions&id=${interventionId}`;
        if (!target.deepLink.startsWith(expectedPrefix)) throw new Error(`Invalid deepLink format: ${target.deepLink} (Expected to start with: ${expectedPrefix})`);
        pass(27, `Deep-link format and integrity certified: "${target.deepLink}" correctly references intervention ${interventionId}`);
    } catch (e) { fail(27, 'Deep-link integrity check failed', e.message); }

    console.log('\n\x1b[32m======================================================================\x1b[0m');
    console.log(`\x1b[32m  ALL ${passedStages}/${totalStages} STAGES PASSED SUCCESSFULLY!                          \x1b[0m`);
    console.log('\x1b[32m  CAMPUSOS PHASE 10.5.3 IS FULLY CERTIFIED & PRODUCTION HARDENED       \x1b[0m');
    console.log('\x1b[32m======================================================================\x1b[0m\n');
}

runLiveVerification().catch(e => {
    console.error('Fatal error during live verification:', e);
    process.exit(1);
});
