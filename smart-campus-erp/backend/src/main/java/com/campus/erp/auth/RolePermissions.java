package com.campus.erp.auth;

import java.util.EnumSet;
import java.util.Set;

public final class RolePermissions {

    private RolePermissions() {
    }

    public static Set<Permission> getPermissions(UserRole role) {
        return switch (role) {
            case STUDENT -> EnumSet.of(
                    Permission.ATTENDANCE_SELF_READ,
                    Permission.RESULTS_SELF_READ,
                    Permission.FEES_SELF_READ,
                    Permission.TIMETABLE_SELF_READ
            );

            case FACULTY -> EnumSet.of(
                    Permission.ATTENDANCE_ASSIGNED_READ,
                    Permission.ATTENDANCE_ASSIGNED_WRITE,
                    Permission.STUDENTS_ASSIGNED_READ
            );

            case HOD -> EnumSet.of(
                    Permission.ATTENDANCE_ASSIGNED_READ,
                    Permission.ATTENDANCE_ASSIGNED_WRITE,
                    Permission.STUDENTS_ASSIGNED_READ,
                    Permission.ATTENDANCE_DEPARTMENT_READ,
                    Permission.STUDENTS_DEPARTMENT_READ,
                    Permission.FACULTY_DEPARTMENT_READ
            );

            case ADMIN -> EnumSet.of(
                    Permission.USERS_CREATE,
                    Permission.USERS_READ,
                    Permission.USERS_MANAGE,
                    Permission.STUDENTS_INSTITUTION_READ,
                    Permission.FACULTY_INSTITUTION_READ,
                    Permission.ATTENDANCE_INSTITUTION_READ
            );

            case PRINCIPAL -> EnumSet.of(
                    Permission.ANALYTICS_INSTITUTION_READ,
                    Permission.DECISION_SUPPORT_INSTITUTION_READ
            );
        };
    }
}
