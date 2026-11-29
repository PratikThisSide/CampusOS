package com.campus.erp.attendance;

import jakarta.validation.constraints.NotNull;

public record ResolveConflictRequest(
    @NotNull ConflictResolution resolution,
    String reason
) {}
