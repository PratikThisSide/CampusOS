package com.campus.erp;

import com.campus.erp.auth.JwtSecretValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtSecretValidatorTests {
    @Test
    void acceptsSecretWithAtLeast32Bytes() {
        assertDoesNotThrow(() -> new JwtSecretValidator("0123456789abcdef0123456789abcdef"));
    }

    @Test
    void rejectsShortSecret() {
        assertThrows(IllegalStateException.class, () -> new JwtSecretValidator("short-secret"));
    }
}

