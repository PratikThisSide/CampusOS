package com.campus.erp.attendance;

import java.util.UUID;

public record AttendancePolicyDTO(
    UUID id,
    String policyKey,
    String policyValue,
    String description
) {
    public static AttendancePolicyDTO from(InstitutionalPolicy p) {
        return new AttendancePolicyDTO(p.getId(), p.getPolicyKey(), p.getPolicyValue(), p.getDescription());
    }
}
