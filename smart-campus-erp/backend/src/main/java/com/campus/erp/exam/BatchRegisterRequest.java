package com.campus.erp.exam;

import java.util.List;
import java.util.UUID;

public class BatchRegisterRequest {

    private UUID sectionId;
    private List<UUID> studentIds;

    public BatchRegisterRequest() {}

    public UUID getSectionId() { return sectionId; }
    public void setSectionId(UUID sectionId) { this.sectionId = sectionId; }

    public List<UUID> getStudentIds() { return studentIds; }
    public void setStudentIds(List<UUID> studentIds) { this.studentIds = studentIds; }
}
