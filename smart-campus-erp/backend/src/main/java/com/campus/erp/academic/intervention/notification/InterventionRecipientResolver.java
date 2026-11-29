package com.campus.erp.academic.intervention.notification;

import com.campus.erp.academic.intervention.AcademicIntervention;
import com.campus.erp.academic.intervention.InterventionPriority;
import com.campus.erp.academic.intervention.InterventionStatus;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.notification.NotificationPriority;
import com.campus.erp.notification.NotificationType;
import com.campus.erp.student.Student;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class InterventionRecipientResolver {

    private final UserRepository userRepository;

    public InterventionRecipientResolver(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public record NotificationCandidate(
            UUID recipientUserId,
            String recipientEmail,
            String recipientRole,
            NotificationType type,
            NotificationPriority priority,
            String title,
            String message,
            String deepLink
    ) {}

    public List<NotificationCandidate> resolveRecipientsForTransition(
            AcademicIntervention intervention,
            String action,
            InterventionStatus fromStatus,
            InterventionStatus toStatus,
            String notes
    ) {
        List<NotificationCandidate> candidates = new ArrayList<>();
        Student student = intervention.getStudent();
        String studentName = student != null ? student.getFirstName() + " " + student.getLastName() : "Student";
        String interventionTitle = intervention.getTitle() != null ? intervention.getTitle() : "Academic Intervention";
        NotificationPriority notifPriority = mapPriority(intervention.getPriority());
        String deepLink = "/results?tab=interventions&id=" + intervention.getId();

        UUID assignedFacultyId = intervention.getAssignedFaculty() != null ? intervention.getAssignedFaculty().getId() : null;
        UUID departmentId = student != null && student.getDepartment() != null ? student.getDepartment().getId() : null;

        User studentUser = student != null ? userRepository.findFirstByStudentId(student.getId()).orElse(null) : null;
        User facultyUser = assignedFacultyId != null ? userRepository.findFirstByFacultyIdAndRole(assignedFacultyId, UserRole.FACULTY)
                .or(() -> userRepository.findFirstByFacultyId(assignedFacultyId)).orElse(null) : null;
        List<User> hodUsers = departmentId != null ? userRepository.findHodsByDepartmentId(departmentId) : Collections.emptyList();
        List<User> adminUsers = userRepository.findByRole(UserRole.ADMIN);

        switch (toStatus) {
            case ASSIGNED -> {
                // 1. Notify Assigned Faculty
                if (facultyUser != null) {
                    candidates.add(new NotificationCandidate(
                            facultyUser.getId(),
                            facultyUser.getEmail(),
                            facultyUser.getRole() != null ? facultyUser.getRole().name() : "FACULTY",
                            NotificationType.INTERVENTION_ASSIGNED,
                            notifPriority,
                            "New Academic Intervention Assigned",
                            "You have been assigned to guide " + studentName + " for: " + interventionTitle,
                            deepLink
                    ));
                }
                // 2. Notify Student for Acknowledgement
                if (studentUser != null) {
                    candidates.add(new NotificationCandidate(
                            studentUser.getId(),
                            studentUser.getEmail(),
                            studentUser.getRole() != null ? studentUser.getRole().name() : "STUDENT",
                            NotificationType.INTERVENTION_ACKNOWLEDGEMENT_REQUIRED,
                            notifPriority,
                            "Intervention Acknowledgement Required",
                            "An academic intervention (" + interventionTitle + ") has been assigned to you. Please acknowledge to proceed.",
                            deepLink
                    ));
                }
            }
            case ACKNOWLEDGED -> {
                // Notify Faculty that student acknowledged
                if (facultyUser != null) {
                    candidates.add(new NotificationCandidate(
                            facultyUser.getId(),
                            facultyUser.getEmail(),
                            facultyUser.getRole() != null ? facultyUser.getRole().name() : "FACULTY",
                            NotificationType.INTERVENTION_STARTED,
                            NotificationPriority.LOW,
                            "Intervention Acknowledged by Student",
                            studentName + " has acknowledged intervention: " + interventionTitle,
                            deepLink
                    ));
                }
            }
            case IN_PROGRESS -> {
                if ("PROGRESS".equalsIgnoreCase(action)) {
                    // Progress update notification to student
                    if (studentUser != null) {
                        candidates.add(new NotificationCandidate(
                                studentUser.getId(),
                                studentUser.getEmail(),
                                studentUser.getRole() != null ? studentUser.getRole().name() : "STUDENT",
                                NotificationType.INTERVENTION_PROGRESS_UPDATE,
                                NotificationPriority.LOW,
                                "Intervention Progress Update",
                                "A progress update was recorded for your intervention: " + interventionTitle + (notes != null ? " (" + notes + ")" : ""),
                                deepLink
                        ));
                    }
                } else {
                    // Started notification to student
                    if (studentUser != null) {
                        candidates.add(new NotificationCandidate(
                                studentUser.getId(),
                                studentUser.getEmail(),
                                studentUser.getRole() != null ? studentUser.getRole().name() : "STUDENT",
                                NotificationType.INTERVENTION_STARTED,
                                NotificationPriority.MEDIUM,
                                "Academic Intervention Started",
                                "Your academic intervention (" + interventionTitle + ") is now active and in progress.",
                                deepLink
                        ));
                    }
                }
            }
            case COMPLETED -> {
                // 1. Notify Student
                if (studentUser != null) {
                    candidates.add(new NotificationCandidate(
                            studentUser.getId(),
                            studentUser.getEmail(),
                            studentUser.getRole() != null ? studentUser.getRole().name() : "STUDENT",
                            NotificationType.INTERVENTION_COMPLETED,
                            NotificationPriority.MEDIUM,
                            "Academic Intervention Completed",
                            "Your intervention (" + interventionTitle + ") has been marked complete. Outcome reassessment will follow.",
                            deepLink
                    ));
                }
                // 2. Notify Assigned Faculty for Reassessment
                if (facultyUser != null) {
                    candidates.add(new NotificationCandidate(
                            facultyUser.getId(),
                            facultyUser.getEmail(),
                            facultyUser.getRole() != null ? facultyUser.getRole().name() : "FACULTY",
                            NotificationType.INTERVENTION_REASSESSMENT_REQUIRED,
                            NotificationPriority.MEDIUM,
                            "Intervention Reassessment Required",
                            "Intervention for " + studentName + " is completed. Authoritative reassessment is now required.",
                            deepLink
                    ));
                }
                // 3. Notify HODs
                for (User hod : hodUsers) {
                    candidates.add(new NotificationCandidate(
                            hod.getId(),
                            hod.getEmail(),
                            "HOD",
                            NotificationType.INTERVENTION_COMPLETED,
                            NotificationPriority.LOW,
                            "Departmental Intervention Completed",
                            "Intervention for " + studentName + " (" + interventionTitle + ") has been completed by faculty.",
                            deepLink
                    ));
                }
            }
            case ESCALATED -> {
                NotificationPriority escPriority = intervention.getPriority() == InterventionPriority.CRITICAL ?
                        NotificationPriority.CRITICAL : NotificationPriority.HIGH;
                // 1. Notify HODs or fallback to Admin if no HOD defined for department
                List<User> escalationAuthorities = !hodUsers.isEmpty() ? hodUsers : adminUsers;
                for (User authority : escalationAuthorities) {
                    candidates.add(new NotificationCandidate(
                            authority.getId(),
                            authority.getEmail(),
                            authority.getRole() != null ? authority.getRole().name() : "ADMIN",
                            NotificationType.INTERVENTION_ESCALATED,
                            escPriority,
                            "Academic Intervention Escalated",
                            "Intervention for " + studentName + " (" + interventionTitle + ") has been escalated for administrative review: " + (notes != null ? notes : "Action required."),
                            deepLink
                    ));
                }
                // 2. Notify Assigned Faculty
                if (facultyUser != null) {
                    candidates.add(new NotificationCandidate(
                            facultyUser.getId(),
                            facultyUser.getEmail(),
                            facultyUser.getRole() != null ? facultyUser.getRole().name() : "FACULTY",
                            NotificationType.INTERVENTION_ESCALATED,
                            escPriority,
                            "Intervention Escalated",
                            "Intervention for " + studentName + " (" + interventionTitle + ") has been escalated: " + (notes != null ? notes : "Under administrative review."),
                            deepLink
                    ));
                }
                // 3. Notify Student
                if (studentUser != null) {
                    candidates.add(new NotificationCandidate(
                            studentUser.getId(),
                            studentUser.getEmail(),
                            studentUser.getRole() != null ? studentUser.getRole().name() : "STUDENT",
                            NotificationType.INTERVENTION_ESCALATED,
                            escPriority,
                            "Academic Intervention Escalated",
                            "Your intervention (" + interventionTitle + ") has been escalated for senior review: " + (notes != null ? notes : "Please check details."),
                            deepLink
                    ));
                }
            }
            case RESOLVED -> {
                // 1. Notify Student
                if (studentUser != null) {
                    candidates.add(new NotificationCandidate(
                            studentUser.getId(),
                            studentUser.getEmail(),
                            studentUser.getRole() != null ? studentUser.getRole().name() : "STUDENT",
                            NotificationType.INTERVENTION_RESOLVED,
                            NotificationPriority.MEDIUM,
                            "Academic Intervention Resolved",
                            "Your intervention (" + interventionTitle + ") has been successfully resolved. Outcome: " + intervention.getOutcome(),
                            deepLink
                    ));
                }
                // 2. Notify Faculty
                if (facultyUser != null) {
                    candidates.add(new NotificationCandidate(
                            facultyUser.getId(),
                            facultyUser.getEmail(),
                            facultyUser.getRole() != null ? facultyUser.getRole().name() : "FACULTY",
                            NotificationType.INTERVENTION_RESOLVED,
                            NotificationPriority.LOW,
                            "Intervention Successfully Resolved",
                            "Intervention for " + studentName + " has been resolved. Outcome: " + intervention.getOutcome(),
                            deepLink
                    ));
                }
            }
            default -> {}
        }

        return candidates;
    }

    public List<NotificationCandidate> resolveCriticalRiskAlert(AcademicIntervention intervention) {
        List<NotificationCandidate> candidates = new ArrayList<>();
        Student student = intervention.getStudent();
        String studentName = student != null ? student.getFirstName() + " " + student.getLastName() : "Student";
        String deepLink = "/results?tab=interventions&id=" + intervention.getId();
        UUID departmentId = student != null && student.getDepartment() != null ? student.getDepartment().getId() : null;

        List<User> hodUsers = departmentId != null ? userRepository.findHodsByDepartmentId(departmentId) : Collections.emptyList();
        List<User> adminUsers = userRepository.findByRole(UserRole.ADMIN);

        for (User hod : hodUsers) {
            candidates.add(new NotificationCandidate(
                    hod.getId(),
                    hod.getEmail(),
                    "HOD",
                    NotificationType.INTERVENTION_CRITICAL_RISK,
                    NotificationPriority.CRITICAL,
                    "CRITICAL Academic Risk Intervention Created",
                    "A critical academic risk intervention has been initiated for " + studentName + " in your department.",
                    deepLink
            ));
        }

        for (User admin : adminUsers) {
            candidates.add(new NotificationCandidate(
                    admin.getId(),
                    admin.getEmail(),
                    "ADMIN",
                    NotificationType.INTERVENTION_CRITICAL_RISK,
                    NotificationPriority.CRITICAL,
                    "Institutional Critical Risk Alert",
                    "Critical academic intervention created for " + studentName + " (" + (student != null ? student.getEnrollmentNo() : "") + ").",
                    deepLink
            ));
        }

        return candidates;
    }

    public List<NotificationCandidate> resolveOverdueNotification(AcademicIntervention intervention, boolean escalateToHod) {
        List<NotificationCandidate> candidates = new ArrayList<>();
        Student student = intervention.getStudent();
        String studentName = student != null ? student.getFirstName() + " " + student.getLastName() : "Student";
        String deepLink = "/results?tab=interventions&id=" + intervention.getId();

        UUID assignedFacultyId = intervention.getAssignedFaculty() != null ? intervention.getAssignedFaculty().getId() : null;
        User facultyUser = assignedFacultyId != null ? userRepository.findFirstByFacultyIdAndRole(assignedFacultyId, UserRole.FACULTY)
                .or(() -> userRepository.findFirstByFacultyId(assignedFacultyId)).orElse(null) : null;

        if (facultyUser != null) {
            candidates.add(new NotificationCandidate(
                    facultyUser.getId(),
                    facultyUser.getEmail(),
                    "FACULTY",
                    NotificationType.INTERVENTION_OVERDUE,
                    NotificationPriority.HIGH,
                    "Intervention Overdue Alert",
                    "Intervention for " + studentName + " (" + intervention.getTitle() + ") is past its due date.",
                    deepLink
            ));
        }

        if (escalateToHod) {
            UUID departmentId = student != null && student.getDepartment() != null ? student.getDepartment().getId() : null;
            List<User> hodUsers = departmentId != null ? userRepository.findHodsByDepartmentId(departmentId) : Collections.emptyList();
            List<User> escalationTargets = !hodUsers.isEmpty() ? hodUsers : userRepository.findByRole(UserRole.ADMIN);
            for (User target : escalationTargets) {
                candidates.add(new NotificationCandidate(
                        target.getId(),
                        target.getEmail(),
                        target.getRole() != null ? target.getRole().name() : "ADMIN",
                        NotificationType.INTERVENTION_OVERDUE,
                        NotificationPriority.HIGH,
                        "Departmental Overdue Intervention Alert",
                        "Intervention for " + studentName + " is significantly overdue and requires administrative attention.",
                        deepLink
                ));
            }
        }

        return candidates;
    }

    public List<NotificationCandidate> resolveAcknowledgementReminder(AcademicIntervention intervention) {
        List<NotificationCandidate> candidates = new ArrayList<>();
        Student student = intervention.getStudent();
        if (student == null) return candidates;

        User studentUser = userRepository.findFirstByStudentId(student.getId()).orElse(null);
        if (studentUser != null) {
            candidates.add(new NotificationCandidate(
                    studentUser.getId(),
                    studentUser.getEmail(),
                    "STUDENT",
                    NotificationType.INTERVENTION_ACKNOWLEDGEMENT_REQUIRED,
                    NotificationPriority.MEDIUM,
                    "Reminder: Acknowledge Academic Intervention",
                    "Your assigned academic intervention (" + intervention.getTitle() + ") is awaiting your acknowledgement.",
                    "/results?tab=interventions&id=" + intervention.getId()
            ));
        }
        return candidates;
    }

    private NotificationPriority mapPriority(InterventionPriority priority) {
        if (priority == null) return NotificationPriority.MEDIUM;
        return switch (priority) {
            case LOW -> NotificationPriority.LOW;
            case MEDIUM -> NotificationPriority.MEDIUM;
            case HIGH -> NotificationPriority.HIGH;
            case CRITICAL -> NotificationPriority.CRITICAL;
        };
    }
}
