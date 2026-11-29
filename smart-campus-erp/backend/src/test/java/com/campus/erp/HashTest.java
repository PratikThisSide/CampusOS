package com.campus.erp;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class HashTest {
    @Test
    void generatedPasswordHashVerifiesWithoutLoggingCredentials() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = "Campus-Test-Password-2026!";
        String encoded = encoder.encode(password);

        assertTrue(encoder.matches(password, encoded));
        assertFalse(encoder.matches("incorrect-test-password", encoded));
    }
}

