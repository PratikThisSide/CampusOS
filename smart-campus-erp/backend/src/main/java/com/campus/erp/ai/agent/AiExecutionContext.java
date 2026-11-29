package com.campus.erp.ai.agent;

import com.campus.erp.auth.UserRole;
import java.time.LocalDateTime;
import java.util.UUID;

public record AiExecutionContext(
    UUID actorId,
    String actorUsername,
    UserRole actorRole,
    UUID studentId,
    UUID facultyId,
    UUID departmentId,
    String sourceIp,
    LocalDateTime initiatedAt
) {
    public static AiExecutionContext system() {
        return new AiExecutionContext(
            null,
            "system",
            UserRole.ADMIN,
            null,
            null,
            null,
            "127.0.0.1",
            LocalDateTime.now()
        );
    }
}
