package com.campus.erp;

import com.campus.erp.auth.AcademicScopeService;
import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.section.SectionRepository;
import com.campus.erp.faculty.FacultyCourseAssignmentRepository;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.student.StudentRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AcademicScopeFailureClosedTests {

    private final AuthorizationService authorizationService = mock(AuthorizationService.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final FacultyCourseAssignmentRepository assignmentRepository = mock(FacultyCourseAssignmentRepository.class);
    private final StudentRepository studentRepository = mock(StudentRepository.class);
    private final FacultyRepository facultyRepository = mock(FacultyRepository.class);
    private final CourseRepository courseRepository = mock(CourseRepository.class);
    private final SectionRepository sectionRepository = mock(SectionRepository.class);
    private final AcademicScopeService scopeService = new AcademicScopeService(
            authorizationService,
            userRepository,
            assignmentRepository,
            studentRepository,
            facultyRepository,
            courseRepository,
            sectionRepository
    );

    @BeforeEach
    void authenticateRequest() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("test-user", "credentials", Set.of())
        );
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void roleLookupFailureDoesNotGrantInstitutionWideScope() {
        when(authorizationService.getCurrentUserRole()).thenThrow(new IllegalStateException("role lookup failed"));

        assertThrows(AccessDeniedException.class, scopeService::isInstitutionWide);
    }

    @Test
    void accessibleStudentLookupFailureDoesNotReturnUnrestrictedScope() {
        UUID userId = UUID.randomUUID();
        UUID facultyId = UUID.randomUUID();
        User user = new User("faculty", "faculty@example.test", "unused", UserRole.FACULTY);
        user.setFacultyId(facultyId);
        when(authorizationService.getCurrentUserRole()).thenReturn(UserRole.FACULTY);
        when(authorizationService.getCurrentUserId()).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(assignmentRepository.findAccessibleStudentIdsByFacultyId(facultyId))
                .thenThrow(new IllegalStateException("scope query failed"));

        assertThrows(AccessDeniedException.class, scopeService::getAccessibleStudentIds);
    }

    @Test
    void missingAuthenticatedUserRecordIsDenied() {
        UUID userId = UUID.randomUUID();
        when(authorizationService.getCurrentUserRole()).thenReturn(UserRole.STUDENT);
        when(authorizationService.getCurrentUserId()).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(AccessDeniedException.class, () -> scopeService.checkStudentAccess(UUID.randomUUID()));
    }

    @Test
    void facultyAssignmentLookupFailureDoesNotAuthorizeStudentAccess() {
        UUID userId = UUID.randomUUID();
        UUID facultyId = UUID.randomUUID();
        User user = new User("faculty", "faculty@example.test", "unused", UserRole.FACULTY);
        user.setFacultyId(facultyId);
        when(authorizationService.getCurrentUserRole()).thenReturn(UserRole.FACULTY);
        when(authorizationService.getCurrentUserId()).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(assignmentRepository.findAccessibleStudentIdsByFacultyId(facultyId))
                .thenThrow(new IllegalStateException("scope query failed"));

        assertThrows(AccessDeniedException.class, () -> scopeService.checkStudentAccess(UUID.randomUUID()));
    }

    @Test
    void missingAuthenticatedUserRecordIsDeniedForSectionAccess() {
        UUID userId = UUID.randomUUID();
        when(authorizationService.getCurrentUserRole()).thenReturn(UserRole.FACULTY);
        when(authorizationService.getCurrentUserId()).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(AccessDeniedException.class, () -> scopeService.checkSectionAccess(UUID.randomUUID()));
    }
}

