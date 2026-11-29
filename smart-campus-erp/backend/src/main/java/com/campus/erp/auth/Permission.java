package com.campus.erp.auth;

public enum Permission {

    USERS_CREATE("users:create", "Create user accounts"),
    USERS_READ("users:read", "Read user accounts"),
    USERS_MANAGE("users:manage", "Enable, disable, and manage user accounts"),

    ATTENDANCE_SELF_READ("attendance:self:read", "Read own attendance"),
    ATTENDANCE_ASSIGNED_READ("attendance:assigned:read", "Read attendance of assigned students"),
    ATTENDANCE_ASSIGNED_WRITE("attendance:assigned:write", "Mark/edit attendance of assigned students"),
    ATTENDANCE_DEPARTMENT_READ("attendance:department:read", "Read attendance across the department"),
    ATTENDANCE_INSTITUTION_READ("attendance:institution:read", "Read attendance across the institution"),

    RESULTS_SELF_READ("results:self:read", "Read own results"),

    FEES_SELF_READ("fees:self:read", "Read own fee information"),

    TIMETABLE_SELF_READ("timetable:self:read", "Read own timetable"),

    STUDENTS_ASSIGNED_READ("students:assigned:read", "Read details of assigned students"),
    STUDENTS_DEPARTMENT_READ("students:department:read", "Read students in the department"),
    STUDENTS_INSTITUTION_READ("students:institution:read", "Read all students in the institution"),

    FACULTY_DEPARTMENT_READ("faculty:department:read", "Read faculty members in the department"),
    FACULTY_INSTITUTION_READ("faculty:institution:read", "Read all faculty members in the institution"),

    ANALYTICS_INSTITUTION_READ("analytics:institution:read", "Read institutional analytics"),

    DECISION_SUPPORT_INSTITUTION_READ("decision-support:institution:read", "Access institutional decision-support data");

    private final String permissionString;
    private final String description;

    Permission(String permissionString, String description) {
        this.permissionString = permissionString;
        this.description = description;
    }

    public String getPermissionString() {
        return permissionString;
    }

    public String getDescription() {
        return description;
    }
}
