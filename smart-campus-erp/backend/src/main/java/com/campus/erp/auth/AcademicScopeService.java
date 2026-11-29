package com.campus.erp.auth;

import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyCourseAssignmentRepository;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.section.Section;
import com.campus.erp.section.SectionRepository;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class AcademicScopeService {

    private final AuthorizationService authService;
    private final UserRepository userRepository;
    private final FacultyCourseAssignmentRepository assignmentRepository;
    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;
    private final CourseRepository courseRepository;
    private final SectionRepository sectionRepository;

    public AcademicScopeService(
            AuthorizationService authService,
            UserRepository userRepository,
            FacultyCourseAssignmentRepository assignmentRepository,
            StudentRepository studentRepository,
            FacultyRepository facultyRepository,
            CourseRepository courseRepository,
            SectionRepository sectionRepository
    ) {
        this.authService = authService;
        this.userRepository = userRepository;
        this.assignmentRepository = assignmentRepository;
        this.studentRepository = studentRepository;
        this.facultyRepository = facultyRepository;
        this.courseRepository = courseRepository;
        this.sectionRepository = sectionRepository;
    }

    private boolean hasSecurityContext() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated()
                && !"anonymousUser".equals(auth.getPrincipal())
                && !"anonymousUser".equals(auth.getName())
                && !(auth instanceof AnonymousAuthenticationToken);
    }

    public boolean isInstitutionWide() {
        if (!hasSecurityContext()) return true;
        try {
            UserRole role = authService.getCurrentUserRole();
            return role == UserRole.ADMIN || role == UserRole.PRINCIPAL;
        } catch (RuntimeException e) {
            throw scopeResolutionFailure(e);
        }
    }

    public boolean isDepartmentScoped() {
        if (!hasSecurityContext()) return false;
        try {
            return authService.getCurrentUserRole() == UserRole.HOD;
        } catch (RuntimeException e) {
            throw scopeResolutionFailure(e);
        }
    }

    public boolean isFacultyScoped() {
        if (!hasSecurityContext()) return false;
        try {
            return authService.getCurrentUserRole() == UserRole.FACULTY;
        } catch (RuntimeException e) {
            throw scopeResolutionFailure(e);
        }
    }

    public boolean isStudentScoped() {
        if (!hasSecurityContext()) return false;
        try {
            return authService.getCurrentUserRole() == UserRole.STUDENT;
        } catch (RuntimeException e) {
            throw scopeResolutionFailure(e);
        }
    }

    public Set<UUID> getAccessibleStudentIds() {
        if (!hasSecurityContext()) {
            return null; // Unconstrained for unauthenticated/system test requests
        }

        try {
            UserRole role = authService.getCurrentUserRole();
            UUID userId = authService.getCurrentUserId();
            User user = userRepository.findById(userId).orElse(null);
            if (user == null) {
                throw new AccessDeniedException("Access denied: authenticated account is not linked to a user record");
            }

            if (role == UserRole.ADMIN || role == UserRole.PRINCIPAL) {
                return null; // unconstrained
            }

            if (role == UserRole.STUDENT) {
                if (user.getStudentId() == null) {
                    return Collections.emptySet();
                }
                return Set.of(user.getStudentId());
            }

            if (role == UserRole.FACULTY) {
                if (user.getFacultyId() == null) {
                    return Collections.emptySet();
                }
                return assignmentRepository.findAccessibleStudentIdsByFacultyId(user.getFacultyId());
            }

            if (role == UserRole.HOD) {
                if (user.getFacultyId() == null) {
                    return Collections.emptySet();
                }
                Faculty faculty = facultyRepository.findById(user.getFacultyId()).orElse(null);
                if (faculty == null || faculty.getDepartment() == null) {
                    return Collections.emptySet();
                }
                return studentRepository.findStudentIdsByDepartmentId(faculty.getDepartment().getId());
            }

            return Collections.emptySet();
        } catch (AccessDeniedException e) {
            throw e;
        } catch (RuntimeException e) {
            throw scopeResolutionFailure(e);
        }
    }

    public Set<UUID> getAccessibleCourseIds() {
        if (!hasSecurityContext()) return null;
        try {
            UserRole role = authService.getCurrentUserRole();
            if (role == UserRole.ADMIN || role == UserRole.PRINCIPAL) return null;
            User user = userRepository.findById(authService.getCurrentUserId()).orElse(null);
            if (user == null) {
                throw new AccessDeniedException("Access denied: authenticated account is not linked to a user record");
            }
            if (role == UserRole.FACULTY) {
                return user.getFacultyId() == null
                        ? Collections.emptySet()
                        : assignmentRepository.findActiveCourseIdsByFacultyId(user.getFacultyId());
            }
            if (role == UserRole.HOD) {
                Faculty faculty = user.getFacultyId() == null
                        ? null : facultyRepository.findById(user.getFacultyId()).orElse(null);
                return faculty == null || faculty.getDepartment() == null
                        ? Collections.emptySet()
                        : courseRepository.findIdsByDepartmentId(faculty.getDepartment().getId());
            }
            return Collections.emptySet();
        } catch (AccessDeniedException e) {
            throw e;
        } catch (RuntimeException e) {
            throw scopeResolutionFailure(e);
        }
    }

    public void checkStudentAccess(UUID studentId) {
        if (!hasSecurityContext()) return;

        try {
            UserRole role = authService.getCurrentUserRole();
            if (role == UserRole.ADMIN || role == UserRole.PRINCIPAL) {
                return;
            }

            UUID userId = authService.getCurrentUserId();
            User user = userRepository.findById(userId).orElse(null);
            if (user == null) {
                throw new AccessDeniedException("Access denied: authenticated account is not linked to a user record");
            }

            if (role == UserRole.STUDENT) {
                if (user.getStudentId() == null || !user.getStudentId().equals(studentId)) {
                    throw new AccessDeniedException("Access denied: Students can only access their own record");
                }
                return;
            }

            if (role == UserRole.FACULTY) {
                if (user.getFacultyId() == null) {
                    throw new AccessDeniedException("Access denied: No faculty profile linked to user");
                }
                Set<UUID> accessibleIds = assignmentRepository.findAccessibleStudentIdsByFacultyId(user.getFacultyId());
                if (!accessibleIds.contains(studentId)) {
                    throw new AccessDeniedException("Access denied: Faculty can only access students enrolled in their assigned classes");
                }
                return;
            }

            if (role == UserRole.HOD) {
                if (user.getFacultyId() == null) {
                    throw new AccessDeniedException("Access denied: No faculty profile linked to HOD user");
                }
                Faculty faculty = facultyRepository.findById(user.getFacultyId()).orElse(null);
                if (faculty == null || faculty.getDepartment() == null) {
                    throw new AccessDeniedException("Access denied: No department linked to HOD user");
                }
                Student student = studentRepository.findById(studentId).orElse(null);
                if (student == null || student.getDepartment() == null || !student.getDepartment().getId().equals(faculty.getDepartment().getId())) {
                    throw new AccessDeniedException("Access denied: HOD can only access students in their department");
                }
                return;
            }
            throw new AccessDeniedException("Access denied: unsupported role for student access");
        } catch (AccessDeniedException e) {
            throw e;
        } catch (RuntimeException e) {
            throw scopeResolutionFailure(e);
        }
    }

    public void checkSectionAccess(UUID sectionId) {
        if (!hasSecurityContext()) return;

        try {
            UserRole role = authService.getCurrentUserRole();
            if (role == UserRole.ADMIN || role == UserRole.PRINCIPAL) {
                return;
            }

            if (role == UserRole.HOD) {
                User user = userRepository.findById(authService.getCurrentUserId()).orElse(null);
                Faculty hod = user == null || user.getFacultyId() == null
                        ? null : facultyRepository.findById(user.getFacultyId()).orElse(null);
                Section section = sectionId == null ? null : sectionRepository.findById(sectionId).orElse(null);
                Course course = section == null ? null : section.getCourse();
                if (hod == null || hod.getDepartment() == null || course == null || course.getDepartment() == null
                        || !hod.getDepartment().getId().equals(course.getDepartment().getId())) {
                    throw new AccessDeniedException("Access denied: HOD can only access sections in their department");
                }
                return;
            }

            if (role == UserRole.FACULTY) {
                UUID userId = authService.getCurrentUserId();
                User user = userRepository.findById(userId).orElse(null);
                if (user == null || user.getFacultyId() == null) {
                    throw new AccessDeniedException("Access denied: No faculty profile linked");
                }
                Set<UUID> sectionIds = assignmentRepository.findActiveSectionIdsByFacultyId(user.getFacultyId());
                if (!sectionIds.contains(sectionId)) {
                    throw new AccessDeniedException("Access denied: You are not assigned to this section");
                }
                return;
            }

            throw new AccessDeniedException("Access denied: Insufficient privileges for section");
        } catch (AccessDeniedException e) {
            throw e;
        } catch (RuntimeException e) {
            throw scopeResolutionFailure(e);
        }
    }

    public void checkCourseAccess(UUID courseId) {
        if (!hasSecurityContext()) return;

        try {
            UserRole role = authService.getCurrentUserRole();
            if (role == UserRole.ADMIN || role == UserRole.PRINCIPAL) {
                return;
            }
            if (role == UserRole.HOD) {
                User user = userRepository.findById(authService.getCurrentUserId()).orElse(null);
                Faculty hod = user == null || user.getFacultyId() == null
                        ? null : facultyRepository.findById(user.getFacultyId()).orElse(null);
                Course course = courseId == null ? null : courseRepository.findById(courseId).orElse(null);
                if (hod == null || hod.getDepartment() == null || course == null || course.getDepartment() == null
                        || !hod.getDepartment().getId().equals(course.getDepartment().getId())) {
                    throw new AccessDeniedException("Access denied: HOD can only access courses in their department");
                }
                return;
            }

            if (role == UserRole.FACULTY) {
                UUID userId = authService.getCurrentUserId();
                User user = userRepository.findById(userId).orElse(null);
                if (user == null || user.getFacultyId() == null) {
                    throw new AccessDeniedException("Access denied: No faculty profile linked");
                }
                Set<UUID> courseIds = assignmentRepository.findActiveCourseIdsByFacultyId(user.getFacultyId());
                if (!courseIds.contains(courseId)) {
                    throw new AccessDeniedException("Access denied: You are not assigned to this course");
                }
                return;
            }

            throw new AccessDeniedException("Access denied: Insufficient privileges for course");
        } catch (AccessDeniedException e) {
            throw e;
        } catch (RuntimeException e) {
            throw scopeResolutionFailure(e);
        }
    }

    public void checkMarksEntryPermission(UUID courseId, UUID sectionId) {
        if (!hasSecurityContext()) return;

        try {
            UserRole role = authService.getCurrentUserRole();
            if (role == UserRole.ADMIN || role == UserRole.PRINCIPAL) {
                return;
            }
            if (role == UserRole.HOD) {
                checkCourseAccess(courseId);
                return;
            }

            if (role == UserRole.FACULTY) {
                UUID userId = authService.getCurrentUserId();
                User user = userRepository.findById(userId).orElse(null);
                if (user == null || user.getFacultyId() == null) {
                    throw new AccessDeniedException("Access denied: No faculty profile linked");
                }
                if (sectionId != null) {
                    boolean assigned = assignmentRepository.isFacultyAssignedToCourseAndSection(user.getFacultyId(), courseId, sectionId);
                    if (!assigned) {
                        throw new AccessDeniedException("Access denied: Faculty cannot enter marks for unassigned course/section");
                    }
                } else {
                    Set<UUID> courseIds = assignmentRepository.findActiveCourseIdsByFacultyId(user.getFacultyId());
                    if (!courseIds.contains(courseId)) {
                        throw new AccessDeniedException("Access denied: Faculty cannot enter marks for unassigned course");
                    }
                }
                return;
            }

            throw new AccessDeniedException("Access denied: Only assigned faculty, HOD, and Admin can enter marks");
        } catch (AccessDeniedException e) {
            throw e;
        } catch (RuntimeException e) {
            throw scopeResolutionFailure(e);
        }
    }

    private AccessDeniedException scopeResolutionFailure(RuntimeException cause) {
        return new AccessDeniedException("Access denied: unable to verify the caller's academic scope", cause);
    }
}
