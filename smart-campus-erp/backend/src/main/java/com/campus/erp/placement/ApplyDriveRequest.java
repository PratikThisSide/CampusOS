package com.campus.erp.placement;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class ApplyDriveRequest {

    @NotNull(message = "Drive ID is required")
    private UUID driveId;

    private UUID studentId; // Optional for student role (inferred from auth token)

    private String resumeUrl;

    public ApplyDriveRequest() {}

    public UUID getDriveId() { return driveId; }
    public void setDriveId(UUID driveId) { this.driveId = driveId; }

    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }

    public String getResumeUrl() { return resumeUrl; }
    public void setResumeUrl(String resumeUrl) { this.resumeUrl = resumeUrl; }
}
