package com.campus.erp.attendance;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.AcademicScopeService;
import com.campus.erp.common.DuplicateResourceException;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.enrollment.EnrollmentRepository;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.section.SectionRepository;
import com.campus.erp.student.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceSessionRepository sessionRepo;
    private final AttendanceRecordRepository recordRepo;
    private final AttendanceAuditLogRepository auditRepo;
    private final InstitutionalPolicyRepository policyRepo;
    private final SectionRepository sectionRepo;
    private final StudentRepository studentRepo;
    private final CourseRepository courseRepo;
    private final FacultyRepository facultyRepo;
    private final EnrollmentRepository enrollmentRepo;
    private final AcademicTermRepository termRepo;
    private final AuthorizationService authService;
    private final AcademicScopeService scopeService;

    public AttendanceServiceImpl(AttendanceSessionRepository sessionRepo,
                                  AttendanceRecordRepository recordRepo,
                                  AttendanceAuditLogRepository auditRepo,
                                  InstitutionalPolicyRepository policyRepo,
                                  SectionRepository sectionRepo,
                                  StudentRepository studentRepo,
                                  CourseRepository courseRepo,
                                  FacultyRepository facultyRepo,
                                  EnrollmentRepository enrollmentRepo,
                                  AcademicTermRepository termRepo,
                                  AuthorizationService authService,
                                  AcademicScopeService scopeService) {
        this.sessionRepo = sessionRepo;
        this.recordRepo = recordRepo;
        this.auditRepo = auditRepo;
        this.policyRepo = policyRepo;
        this.sectionRepo = sectionRepo;
        this.studentRepo = studentRepo;
        this.courseRepo = courseRepo;
        this.facultyRepo = facultyRepo;
        this.enrollmentRepo = enrollmentRepo;
        this.termRepo = termRepo;
        this.authService = authService;
        this.scopeService = scopeService;
    }

    @Override
    public AttendanceSessionDTO createSession(CreateSessionRequest request) {
        authService.checkCreateAttendanceSession();

        if (request.startTime() == null) {
            sessionRepo.findBySectionIdAndSessionDate(request.sectionId(), request.sessionDate())
                .stream()
                .filter(s -> s.getStartTime() == null)
                .findAny()
                .ifPresent(s -> {
                    throw new DuplicateResourceException(
                        "A session already exists for this section on " + request.sessionDate());
                });
        }

        sessionRepo.findBySectionIdAndAcademicTermIdAndSessionDateAndStartTime(
            request.sectionId(), request.academicTermId(), request.sessionDate(), request.startTime()
        ).ifPresent(s -> {
            throw new DuplicateResourceException(
                "A session already exists for this section on " + request.sessionDate());
        });

        var section = sectionRepo.findById(request.sectionId())
            .orElseThrow(() -> new ResourceNotFoundException("Section not found"));
        var course = courseRepo.findById(request.courseId())
            .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        var faculty = facultyRepo.findById(request.facultyId())
            .orElseThrow(() -> new ResourceNotFoundException("Faculty not found"));
        var academicTerm = termRepo.findById(request.academicTermId())
            .orElseThrow(() -> new ResourceNotFoundException("Academic term not found"));

        if (!section.getCourse().getId().equals(course.getId())
                || !section.getAcademicTermId().equals(academicTerm.getId())) {
            throw new IllegalArgumentException("The selected section must belong to the requested course and academic term");
        }
        scopeService.checkCourseAccess(course.getId());
        scopeService.checkSectionAccess(section.getId());

        if (section.getFaculty() != null && !section.getFaculty().getId().equals(request.facultyId())) {
            throw new AccessDeniedException("The selected faculty is not assigned to this section");
        }
        authService.checkFacultyOwnsSection(request.facultyId());

        var session = new AttendanceSession();
        session.setCourse(course);
        session.setSection(section);
        session.setFaculty(faculty);
        session.setAcademicTerm(academicTerm);
        session.setSessionDate(request.sessionDate());
        session.setStartTime(request.startTime());
        session.setEndTime(request.endTime());
        session.setTopic(request.topic());
        session.setStatus(SessionStatus.SCHEDULED);

        session = sessionRepo.save(session);

        logAudit(AuditOperation.SESSION_CREATED, AuditResourceType.SESSION, session.getId(), null, toJson(session));
        return AttendanceSessionDTO.from(session);
    }

    @Override
    @Transactional(readOnly = true)
    public AttendanceSessionDTO getSession(UUID id) {
        authService.checkListAccess();
        var session = sessionRepo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Attendance session not found"));
        checkSessionScope(session);
        return AttendanceSessionDTO.from(session);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AttendanceSessionDTO> listSessions(UUID courseId, UUID sectionId, UUID facultyId,
                                                     UUID termId, LocalDate dateFrom, LocalDate dateTo,
                                                     String status, Pageable pageable) {
        authService.checkListAccess();
        UUID scopedFacultyId = authService.scopeFacultySessions(facultyId);
        boolean enforceCourseScope = scopeService.isFacultyScoped() || scopeService.isDepartmentScoped();
        Set<UUID> accessibleCourseIds = scopeService.getAccessibleCourseIds();
        if (enforceCourseScope && (accessibleCourseIds == null || accessibleCourseIds.isEmpty())) {
            return Page.empty(pageable);
        }
        SessionStatus sessionStatus = null;
        if (status != null) {
            sessionStatus = SessionStatus.valueOf(status.toUpperCase());
        }
        return sessionRepo.findFiltered(enforceCourseScope, accessibleCourseIds, courseId, sectionId, scopedFacultyId,
                termId, dateFrom, dateTo, sessionStatus, pageable)
            .map(p -> {
                long total = recordRepo.countBySessionId(p.id());
                long present = recordRepo.countBySessionIdAndStatus(p.id(), AttendanceStatus.PRESENT);
                long excused = recordRepo.countBySessionIdAndStatus(p.id(), AttendanceStatus.EXCUSED);
                long absent = total - present - excused;
                return new AttendanceSessionDTO(
                    p.id(), p.courseId(), p.courseCode(), p.courseName(),
                    p.sectionId(), p.sectionName(), p.facultyId(), p.facultyName(),
                    p.termId(), p.termName(), p.sessionDate(), p.startTime(), p.endTime(),
                    p.topic(), p.status(), (int)total, (int)present, (int)absent, (int)excused, p.createdAt()
                );
            });
    }

    @Override
    public AttendanceSessionDTO updateSessionStatus(UUID id, String status) {
        authService.checkUpdateAttendanceSession();
        var session = sessionRepo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Attendance session not found"));
        checkSessionScope(session);
        var oldStatus = session.getStatus();
        session.setStatus(SessionStatus.valueOf(status.toUpperCase()));
        session = sessionRepo.save(session);
        logAudit(AuditOperation.SESSION_UPDATED, AuditResourceType.SESSION, id,
            "{\"status\":\"" + oldStatus + "\"}", "{\"status\":\"" + status + "\"}");
        return AttendanceSessionDTO.from(session);
    }

    @Override
    public void deleteSession(UUID id) {
        authService.checkDeleteAttendanceSession();
        if (!sessionRepo.existsById(id)) {
            throw new ResourceNotFoundException("Attendance session not found");
        }
        logAudit(AuditOperation.SESSION_DELETED, AuditResourceType.SESSION, id, null, null);
        sessionRepo.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AttendanceRecordDTO> getSessionRecords(UUID sessionId, Pageable pageable) {
        authService.checkListAccess();
        var session = sessionRepo.findById(sessionId)
            .orElseThrow(() -> new ResourceNotFoundException("Attendance session not found"));
        checkSessionScope(session);
        return recordRepo.findBySessionIdProjected(sessionId, pageable)
            .map(p -> new AttendanceRecordDTO(
                p.id(), p.sessionId(), p.studentId(), p.enrollmentNo(),
                p.studentName(), p.status(), p.notes(), p.markedBy(), p.createdAt()
            ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceRosterItemDTO> getSessionRoster(UUID sessionId) {
        authService.checkListAccess();
        var session = sessionRepo.findById(sessionId)
            .orElseThrow(() -> new ResourceNotFoundException("Attendance session not found"));
        checkSessionScope(session);

        var enrolledIds = enrollmentRepo.findStudentIdsByCourseAndTerm(
            session.getCourse().getId(), session.getAcademicTerm().getId());
        Map<UUID, AttendanceRecord> existing = recordRepo.findBySessionId(sessionId).stream()
            .collect(Collectors.toMap(r -> r.getStudent().getId(), r -> r, (a, b) -> a));

        List<AttendanceRosterItemDTO> roster = new ArrayList<>();
        for (UUID studentId : enrolledIds) {
            var student = studentRepo.findById(studentId).orElse(null);
            if (student == null) continue;
            AttendanceRecord rec = existing.get(studentId);
            roster.add(new AttendanceRosterItemDTO(
                studentId,
                student.getEnrollmentNo(),
                student.getFullName(),
                rec != null ? rec.getStatus() : null,
                rec != null ? rec.getNotes() : null,
                rec != null ? rec.getId() : null
            ));
        }
        roster.sort(Comparator.comparing(AttendanceRosterItemDTO::studentName));
        return roster;
    }

    @Override
    public void submitBatchAttendance(UUID sessionId, BatchAttendanceRequest request) {
        authService.checkMarkAttendance();

        var session = sessionRepo.findById(sessionId)
            .orElseThrow(() -> new ResourceNotFoundException("Attendance session not found"));
        checkSessionScope(session);

        Set<UUID> enrolledStudentIds = new HashSet<>(enrollmentRepo.findStudentIdsByCourseAndTerm(
                session.getCourse().getId(), session.getAcademicTerm().getId()));

        for (var mark : request.records()) {
            if (!enrolledStudentIds.contains(mark.studentId())) {
                throw new org.springframework.security.access.AccessDeniedException(
                        "Attendance can only be recorded for students enrolled in this course and term");
            }
            var existing = recordRepo.findBySessionIdAndStudentId(sessionId, mark.studentId());

            if (existing.isPresent()) {
                var record = existing.get();
                var oldStatus = record.getStatus();
                record.setStatus(mark.status());
                record.setNotes(mark.notes());
                record.setMarkedBy(authService.getCurrentUserEntity());
                recordRepo.save(record);

                if (oldStatus != mark.status()) {
                    logAudit(AuditOperation.ATTENDANCE_MODIFIED, AuditResourceType.RECORD, record.getId(),
                        "{\"status\":\"" + oldStatus + "\"}", "{\"status\":\"" + mark.status() + "\"}");
                }
            } else {
                var student = studentRepo.findById(mark.studentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + mark.studentId()));
                var record = new AttendanceRecord(session, student, mark.status(), authService.getCurrentUserEntity());
                record.setNotes(mark.notes());
                recordRepo.save(record);

                logAudit(AuditOperation.ATTENDANCE_MARKED, AuditResourceType.RECORD, record.getId(),
                    null, "{\"status\":\"" + mark.status() + "\",\"studentId\":\"" + mark.studentId() + "\"}");
            }
        }
    }

    @Override
    public void updateRecord(UUID recordId, AttendanceStatus status, String notes) {
        authService.checkUpdateAttendanceRecord();
        var record = recordRepo.findById(recordId)
            .orElseThrow(() -> new ResourceNotFoundException("Attendance record not found"));
        checkSessionScope(record.getSession());
        var oldStatus = record.getStatus();
        record.setStatus(status);
        record.setNotes(notes);
        record.setMarkedBy(authService.getCurrentUserEntity());
        recordRepo.save(record);
        logAudit(AuditOperation.ATTENDANCE_MODIFIED, AuditResourceType.RECORD, recordId,
            "{\"status\":\"" + oldStatus + "\"}", "{\"status\":\"" + status + "\"}");
    }

    @Override
    public void deleteRecord(UUID recordId) {
        authService.checkDeleteAttendanceRecord();
        if (!recordRepo.existsById(recordId)) {
            throw new ResourceNotFoundException("Attendance record not found");
        }
        logAudit(AuditOperation.ATTENDANCE_DELETED, AuditResourceType.RECORD, recordId, null, null);
        recordRepo.deleteById(recordId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AttendanceRecordDTO> getStudentAttendance(UUID studentId, Pageable pageable) {
        scopeService.checkStudentAccess(studentId);
        boolean restrictCourses = scopeService.isFacultyScoped() || scopeService.isDepartmentScoped();
        Set<UUID> accessibleCourseIds = restrictCourses ? scopeService.getAccessibleCourseIds() : null;
        if (restrictCourses && (accessibleCourseIds == null || accessibleCourseIds.isEmpty())) {
            return Page.empty(pageable);
        }
        Page<AttendanceRecordProjection> records = restrictCourses
                ? recordRepo.findByStudentIdAndCourseIdsProjected(studentId, accessibleCourseIds, pageable)
                : recordRepo.findByStudentIdProjected(studentId, pageable);
        return records
            .map(p -> new AttendanceRecordDTO(
                p.id(), p.sessionId(), p.studentId(), p.enrollmentNo(),
                p.studentName(), p.status(), p.notes(), p.markedBy(), p.createdAt()
            ));
    }

    @Override
    @Transactional(readOnly = true)
    public AttendanceSummaryDTO getStudentSummary(UUID studentId, UUID termId) {
        scopeService.checkStudentAccess(studentId);
        boolean restrictCourses = scopeService.isFacultyScoped() || scopeService.isDepartmentScoped();
        Set<UUID> accessibleCourseIds = restrictCourses ? scopeService.getAccessibleCourseIds() : null;
        if (restrictCourses && (accessibleCourseIds == null || accessibleCourseIds.isEmpty())) {
            return buildSummary(studentId, List.of());
        }
        var counts = restrictCourses
                ? recordRepo.countByStudentAndTermAndCourseIds(studentId, termId, accessibleCourseIds)
                : recordRepo.countByStudentAndTerm(studentId, termId);
        return buildSummary(studentId, counts);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceSummaryDTO> getSectionSummary(UUID sectionId, UUID termId) {
        authService.checkListAccess();
        var section = sectionRepo.findById(sectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));
        scopeService.checkSectionAccess(sectionId);
        var studentIds = enrollmentRepo.findStudentIdsByCourseAndTerm(section.getCourse().getId(), termId);
        return studentIds.stream()
            .map(studentId -> {
                var counts = recordRepo.countByStudentAndTerm(studentId, termId);
                return buildSummary(studentId, counts);
            })
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceSummaryDTO> getCourseSummary(UUID courseId, UUID termId) {
        authService.checkListAccess();
        scopeService.checkCourseAccess(courseId);
        var studentIds = enrollmentRepo.findStudentIdsByCourseAndTerm(courseId, termId);
        return studentIds.stream()
            .map(studentId -> {
                var counts = recordRepo.countByStudentAndTerm(studentId, termId);
                return buildSummary(studentId, counts);
            })
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public double getMinimumAttendanceThreshold() {
        return policyRepo.findByPolicyKey("minimum_attendance_percentage")
            .map(p -> Double.parseDouble(p.getPolicyValue()))
            .orElse(75.0);
    }

    @Override
    public void updateAttendanceThreshold(String value, UUID userId) {
        authService.checkUpdatePolicy();
        var policy = policyRepo.findByPolicyKey("minimum_attendance_percentage")
            .orElse(new InstitutionalPolicy("minimum_attendance_percentage", value, "Minimum attendance percentage"));
        var oldValue = policy.getPolicyValue();
        policy.setPolicyValue(value);
        policyRepo.save(policy);
        logAudit(AuditOperation.SESSION_UPDATED, AuditResourceType.POLICY, policy.getId(),
            "{\"value\":\"" + oldValue + "\"}", "{\"value\":\"" + value + "\"}");
    }

    private AttendanceSummaryDTO buildSummary(UUID studentId, List<Object[]> counts) {
        int present = 0, absent = 0, excused = 0;
        for (Object[] row : counts) {
            AttendanceStatus status = (AttendanceStatus) row[0];
            int count = ((Number) row[1]).intValue();
            switch (status) {
                case PRESENT -> present = count;
                case ABSENT -> absent = count;
                case EXCUSED -> excused = count;
            }
        }
        int total = present + absent + excused;
        double percentage = total > 0 ? (double) present / total * 100 : 0;
        double threshold = getMinimumAttendanceThreshold();
        return new AttendanceSummaryDTO(studentId, null, null, null,
            total, present, absent, excused, percentage, percentage < threshold);
    }

    private void checkSessionScope(AttendanceSession session) {
        scopeService.checkCourseAccess(session.getCourse().getId());
        authService.checkFacultyOwnsSession(session.getFaculty().getId());
    }

    private void logAudit(AuditOperation operation, AuditResourceType resourceType,
                          UUID resourceId, String before, String after) {
        var log = new AttendanceAuditLog();
        log.setOperation(operation);
        log.setResourceType(resourceType);
        log.setResourceId(resourceId);
        log.setBeforeState(before);
        log.setAfterState(after);
        log.setUser(authService.getCurrentUserEntity());
        auditRepo.save(log);
    }

    private String toJson(Object obj) {
        return "{\"id\":\"" + obj.toString() + "\"}";
    }
}
