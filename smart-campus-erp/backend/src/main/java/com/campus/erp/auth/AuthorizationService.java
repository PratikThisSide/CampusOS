package com.campus.erp.auth;

import com.campus.erp.common.ResourceNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthorizationService {

    private final UserRepository userRepository;

    public AuthorizationService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private boolean hasSecurityContext() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal());
    }

    public SecurityUser getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new AccessDeniedException("Not authenticated");
        }
        if (auth.getPrincipal() instanceof SecurityUser su) {
            return su;
        }
        if (auth.getPrincipal() instanceof User u) {
            return new SecurityUser(u);
        }
        if (auth.getPrincipal() instanceof org.springframework.security.core.userdetails.UserDetails ud) {
            User user = userRepository.findByUsername(ud.getUsername())
                    .orElseThrow(() -> new AccessDeniedException("Authenticated account is not linked to a user record"));
            return new SecurityUser(user);
        }
        throw new AccessDeniedException("Unsupported authentication principal type: " + auth.getPrincipal().getClass());
    }

    public UUID getCurrentUserId() {
        return getCurrentUser().getId();
    }

    public UserRole getCurrentUserRole() {
        return getCurrentUser().getRole();
    }

    public boolean isAdminOrPrincipal() {
        if (!hasSecurityContext()) return true;
        UserRole role = getCurrentUserRole();
        return role == UserRole.ADMIN || role == UserRole.PRINCIPAL;
    }

    public boolean isHodOrAbove() {
        if (!hasSecurityContext()) return true;
        UserRole role = getCurrentUserRole();
        return role == UserRole.HOD || role == UserRole.ADMIN || role == UserRole.PRINCIPAL;
    }

    public void checkStudentAccess(UUID studentId) {
        if (!hasSecurityContext()) return;
        SecurityUser user = getCurrentUser();
        if (user.getRole() == UserRole.STUDENT) {
            User fullUser = userRepository.findById(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            if (fullUser.getStudentId() == null || !fullUser.getStudentId().equals(studentId)) {
                throw new AccessDeniedException("Students can only access their own data");
            }
        }
    }

    public UUID getCurrentUserStudentId() {
        SecurityUser user = getCurrentUser();
        if (user.getRole() != UserRole.STUDENT) {
            throw new AccessDeniedException("Only students have an associated student profile");
        }
        User fullUser = userRepository.findById(user.getId())
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (fullUser.getStudentId() == null) {
            throw new AccessDeniedException("No student profile linked to authenticated account");
        }
        return fullUser.getStudentId();
    }

    public UUID resolveStudentScope(UUID requestedStudentId) {
        if (!hasSecurityContext()) return requestedStudentId;
        SecurityUser user = getCurrentUser();
        if (user.getRole() == UserRole.STUDENT) {
            UUID ownStudentId = getCurrentUserStudentId();
            if (requestedStudentId != null && !requestedStudentId.equals(ownStudentId)) {
                throw new AccessDeniedException("Access denied: You can only access your own student data");
            }
            return ownStudentId;
        }
        return requestedStudentId;
    }

    public void checkFacultyAccess(UUID facultyId) {
        if (!hasSecurityContext()) return;
        SecurityUser user = getCurrentUser();
        if (user.getRole() == UserRole.FACULTY) {
            User fullUser = userRepository.findById(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            if (fullUser.getFacultyId() == null || !fullUser.getFacultyId().equals(facultyId)) {
                throw new AccessDeniedException("Faculty can only access their own data");
            }
        }
    }

    public void checkListAccess() {
        if (!hasSecurityContext()) return;
        UserRole role = getCurrentUserRole();
        if (role == UserRole.STUDENT) {
            throw new AccessDeniedException("Students cannot list all students");
        }
    }

    public void checkFacultyOwnsSection(UUID sectionFacultyId) {
        if (!hasSecurityContext()) return;
        SecurityUser user = getCurrentUser();
        if (user.getRole() == UserRole.FACULTY) {
            UUID own = getLinkedFacultyId(user);
            if (own == null || !own.equals(sectionFacultyId)) {
                throw new AccessDeniedException("Faculty can only manage their own sections");
            }
        }
    }

    public void checkFacultyOwnsSession(UUID sessionFacultyId) {
        if (!hasSecurityContext()) return;
        SecurityUser user = getCurrentUser();
        if (user.getRole() == UserRole.FACULTY) {
            UUID own = getLinkedFacultyId(user);
            if (own == null || !own.equals(sessionFacultyId)) {
                throw new AccessDeniedException("Faculty can only manage their own sessions");
            }
        }
    }

    public UUID scopeFacultySessions(UUID requestedFacultyId) {
        if (!hasSecurityContext()) return requestedFacultyId;
        SecurityUser user = getCurrentUser();
        if (user.getRole() == UserRole.FACULTY) {
            UUID own = getLinkedFacultyId(user);
            if (requestedFacultyId != null && !requestedFacultyId.equals(own)) {
                throw new AccessDeniedException("Faculty can only view their own sessions");
            }
            return own;
        }
        return requestedFacultyId;
    }

    private UUID getLinkedFacultyId(SecurityUser user) {
        return userRepository.findById(user.getId())
            .orElseThrow(() -> new ResourceNotFoundException("User not found"))
            .getFacultyId();
    }

    public void checkFacultyListAccess() {
        if (!hasSecurityContext()) return;
        UserRole role = getCurrentUserRole();
        if (role == UserRole.STUDENT || role == UserRole.FACULTY) {
            throw new AccessDeniedException("Students and Faculty cannot list all faculty");
        }
    }

    public void checkCreateStudent() {
        if (!hasSecurityContext()) return;
        if (!isHodOrAbove()) {
            throw new AccessDeniedException("Only HOD or above can create students");
        }
    }

    public void checkUpdateStudent() {
        if (!hasSecurityContext()) return;
        if (!isHodOrAbove()) {
            throw new AccessDeniedException("Only HOD or above can update students");
        }
    }

    public void checkDeleteStudent() {
        if (!hasSecurityContext()) return;
        if (!isAdminOrPrincipal()) {
            throw new AccessDeniedException("Only Admin or Principal can delete students");
        }
    }

    public void checkCreateFaculty() {
        if (!hasSecurityContext()) return;
        if (!isAdminOrPrincipal()) {
            throw new AccessDeniedException("Only Admin or Principal can create faculty");
        }
    }

    public void checkUpdateFaculty() {
        if (!hasSecurityContext()) return;
        if (!isHodOrAbove()) {
            throw new AccessDeniedException("Only HOD or above can update faculty");
        }
    }

    public void checkDeleteFaculty() {
        if (!hasSecurityContext()) return;
        if (!isAdminOrPrincipal()) {
            throw new AccessDeniedException("Only Admin or Principal can delete faculty");
        }
    }

    public User getCurrentUserEntity() {
        if (!hasSecurityContext()) return null;
        return userRepository.findById(getCurrentUserId()).orElse(null);
    }

    public void checkCreateAttendanceSession() {
        if (!hasSecurityContext()) return;
        UserRole role = getCurrentUserRole();
        if (role == UserRole.STUDENT) {
            throw new AccessDeniedException("Students cannot create attendance sessions");
        }
    }

    public void checkUpdateAttendanceSession() {
        if (!hasSecurityContext()) return;
        UserRole role = getCurrentUserRole();
        if (role == UserRole.STUDENT) {
            throw new AccessDeniedException("Students cannot update attendance sessions");
        }
    }

    public void checkDeleteAttendanceSession() {
        if (!hasSecurityContext()) return;
        if (!isAdminOrPrincipal()) {
            throw new AccessDeniedException("Only Admin or Principal can delete attendance sessions");
        }
    }

    public void checkMarkAttendance() {
        if (!hasSecurityContext()) return;
        UserRole role = getCurrentUserRole();
        if (role == UserRole.STUDENT) {
            throw new AccessDeniedException("Students cannot mark attendance");
        }
    }

    public void checkUpdateAttendanceRecord() {
        if (!hasSecurityContext()) return;
        UserRole role = getCurrentUserRole();
        if (role == UserRole.STUDENT) {
            throw new AccessDeniedException("Students cannot update attendance records");
        }
    }

    public void checkDeleteAttendanceRecord() {
        if (!hasSecurityContext()) return;
        if (!isAdminOrPrincipal()) {
            throw new AccessDeniedException("Only Admin or Principal can delete attendance records");
        }
    }

    public void checkStudentAttendanceAccess(UUID studentId) {
        checkStudentAccess(studentId);
    }

    public void checkImportAttendance() {
        if (!hasSecurityContext()) return;
        UserRole role = getCurrentUserRole();
        if (role == UserRole.STUDENT) {
            throw new AccessDeniedException("Students cannot import attendance");
        }
    }

    public void checkConfirmImport() {
        if (!hasSecurityContext()) return;
        if (!isHodOrAbove()) {
            throw new AccessDeniedException("Only HOD or above can confirm imports");
        }
    }

    public void checkResolveConflict() {
        if (!hasSecurityContext()) return;
        if (!isHodOrAbove()) {
            throw new AccessDeniedException("Only HOD or above can resolve conflicts");
        }
    }

    public void checkUpdatePolicy() {
        if (!hasSecurityContext()) return;
        if (!isAdminOrPrincipal()) {
            throw new AccessDeniedException("Only Admin or Principal can update policies");
        }
    }
}
