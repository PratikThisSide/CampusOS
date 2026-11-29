package com.campus.erp.auth;

public record AuthResponse(
    String accessToken,
    String refreshToken,
    String tokenType,
    long expiresIn,
    String role,
    String username,
    boolean requiresPasswordChange,
    boolean requiresMfaSetup
) {}
