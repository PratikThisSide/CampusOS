package com.campus.erp;

import com.campus.erp.auth.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;

import static org.junit.jupiter.api.Assertions.*;

class SecurityCorsConfigurationTests {

    @Test
    void configuredPilotOriginIsAllowedAndUnlistedOriginIsRejected() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/test");
        CorsConfiguration configuration = new SecurityConfig()
                .corsConfigurationSource("https://pilot.example.edu")
                .getCorsConfiguration(request);

        assertNotNull(configuration);
        assertEquals("https://pilot.example.edu", configuration.checkOrigin("https://pilot.example.edu"));
        assertNull(configuration.checkOrigin("https://unlisted.example.edu"));
        assertTrue(configuration.getAllowCredentials());
        assertTrue(configuration.getAllowedMethods().contains("POST"));
    }
}

