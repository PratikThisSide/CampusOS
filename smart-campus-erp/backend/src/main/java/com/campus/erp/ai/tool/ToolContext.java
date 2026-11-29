package com.campus.erp.ai.tool;

import com.campus.erp.auth.SecurityUser;

/**
 * Authenticated context — built from JWT, never from frontend.
 */
public record ToolContext(
    SecurityUser principal
) {
    public String getUsername() {
        return principal != null ? principal.getUsername() : null;
    }

    public String getRole() {
        return principal != null ? principal.getRole().name() : null;
    }

    public java.util.UUID getUserId() {
        return principal != null ? principal.getId() : null;
    }
}
