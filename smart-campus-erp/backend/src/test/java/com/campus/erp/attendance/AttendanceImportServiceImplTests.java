package com.campus.erp.attendance;

import com.campus.erp.auth.AcademicScopeService;
import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.User;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.section.SectionRepository;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AttendanceImportServiceImplTests {

    @Mock private AttendanceImportRepository importRepo;
    @Mock private AttendanceImportRecordRepository importRecordRepo;
    @Mock private AttendanceConflictRepository conflictRepo;
    @Mock private AttendanceRecordRepository recordRepo;
    @Mock private AttendanceSessionRepository sessionRepo;
    @Mock private AttendanceAuditLogRepository auditRepo;
    @Mock private StudentRepository studentRepo;
    @Mock private CourseRepository courseRepo;
    @Mock private SectionRepository sectionRepo;
    @Mock private AuthorizationService authService;
    @Mock private AcademicScopeService scopeService;

    @InjectMocks private AttendanceImportServiceImpl service;

    @Test
    void getImportConflictsForwardsPageAndReturnsPageMetadata() {
        UUID importId = UUID.randomUUID();
        UUID conflictId = UUID.randomUUID();
        UUID importRecordId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        var pageable = PageRequest.of(2, 5);
        var importRecord = mock(AttendanceImportRecord.class);
        var session = mock(AttendanceSession.class);
        var student = mock(Student.class);
        var conflict = mock(AttendanceConflict.class);

        when(importRepo.findById(importId)).thenReturn(Optional.of(mock(AttendanceImport.class)));
        when(scopeService.isInstitutionWide()).thenReturn(true);
        when(conflictRepo.findByImportRecord_AttendanceImport_IdOrderByCreatedAtDesc(importId, pageable))
            .thenReturn(new PageImpl<>(List.of(conflict), pageable, 11));
        when(conflict.getId()).thenReturn(conflictId);
        when(conflict.getImportRecord()).thenReturn(importRecord);
        when(importRecord.getId()).thenReturn(importRecordId);
        when(conflict.getSession()).thenReturn(session);
        when(session.getId()).thenReturn(sessionId);
        when(conflict.getStudent()).thenReturn(student);
        when(student.getId()).thenReturn(studentId);
        when(student.getFullName()).thenReturn("Asha Kumar");
        when(student.getEnrollmentNo()).thenReturn("STU-17");
        when(conflict.getExistingStatus()).thenReturn(AttendanceStatus.PRESENT);
        when(conflict.getImportedStatus()).thenReturn(AttendanceStatus.ABSENT);
        when(conflict.getCreatedAt()).thenReturn(Instant.parse("2026-12-14T10:00:00Z"));

        Page<AttendanceConflictDTO> result = service.getImportConflicts(importId, pageable);

        assertEquals(11, result.getTotalElements());
        assertEquals(3, result.getTotalPages());
        assertEquals(2, result.getNumber());
        assertEquals(conflictId, result.getContent().getFirst().id());
        assertEquals("Asha Kumar", result.getContent().getFirst().studentName());
        assertEquals("PRESENT", result.getContent().getFirst().existingStatus());
        verify(conflictRepo).findByImportRecord_AttendanceImport_IdOrderByCreatedAtDesc(importId, pageable);
    }
}
