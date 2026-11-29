package com.campus.erp.attendance;

import jakarta.validation.constraints.NotBlank;

public record UpdatePolicyRequest(
    @NotBlank String policyValue
) {}
