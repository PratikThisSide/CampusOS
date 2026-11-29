package com.campus.erp.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/** Fails startup when the JWT signing key is absent or too short for HMAC signing. */
@Component
public class JwtSecretValidator {
    public JwtSecretValidator(@Value("${jwt.secret}") String secret) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("JWT_SECRET must contain at least 32 bytes");
        }
    }
}
