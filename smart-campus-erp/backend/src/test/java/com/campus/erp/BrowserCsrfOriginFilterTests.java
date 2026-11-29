package com.campus.erp;

import com.campus.erp.auth.BrowserCsrfOriginFilter;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

class BrowserCsrfOriginFilterTests {

    private final BrowserCsrfOriginFilter filter = new BrowserCsrfOriginFilter(
            "https://campus.example.edu,http://localhost:5173");

    @Test
    void allowsUnsafeCookieRequestFromConfiguredOrigin() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/attendance/mark");
        request.setCookies(new jakarta.servlet.http.Cookie("campus_access", "synthetic-test-cookie"));
        request.addHeader("Origin", "https://campus.example.edu");
        MockHttpServletResponse response = new MockHttpServletResponse();
        boolean[] continued = {false};

        filter.doFilter(request, response, (req, res) -> continued[0] = true);

        assertTrue(continued[0]);
        assertEquals(200, response.getStatus());
    }

    @Test
    void rejectsUnsafeCookieRequestFromUnlistedOrigin() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/attendance/mark");
        request.setCookies(new jakarta.servlet.http.Cookie("campus_access", "synthetic-test-cookie"));
        request.addHeader("Origin", "https://attacker.invalid");
        MockHttpServletResponse response = new MockHttpServletResponse();
        boolean[] continued = {false};

        filter.doFilter(request, response, (req, res) -> continued[0] = true);

        assertFalse(continued[0]);
        assertEquals(403, response.getStatus());
    }

    @Test
    void rejectsCookieMutationWithoutOriginOrReferer() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("DELETE", "/api/v1/auth/sessions/123");
        request.setCookies(new jakarta.servlet.http.Cookie("campus_refresh", "synthetic-test-cookie"));
        MockHttpServletResponse response = new MockHttpServletResponse();
        boolean[] continued = {false};

        filter.doFilter(request, response, (req, res) -> continued[0] = true);

        assertFalse(continued[0]);
        assertEquals(403, response.getStatus());
    }

    @Test
    void bearerApiRequestDoesNotDependOnBrowserOrigin() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/attendance/mark");
        request.addHeader("Authorization", "Bearer synthetic-test-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        boolean[] continued = {false};

        filter.doFilter(request, response, (req, res) -> continued[0] = true);

        assertTrue(continued[0]);
        assertEquals(200, response.getStatus());
    }

    @Test
    void safeMethodsDoNotRequireOrigin() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/students");
        request.setCookies(new jakarta.servlet.http.Cookie("campus_access", "synthetic-test-cookie"));
        MockHttpServletResponse response = new MockHttpServletResponse();
        boolean[] continued = {false};

        filter.doFilter(request, response, (req, res) -> continued[0] = true);

        assertTrue(continued[0]);
        assertEquals(200, response.getStatus());
    }

    @Test
    void localNoAuthDemoRequiresTrustedOriginForEveryMutation() throws Exception {
        BrowserCsrfOriginFilter demoFilter = new BrowserCsrfOriginFilter("http://127.0.0.1:15191", true);
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/attendance/mark");
        request.addHeader("Origin", "https://attacker.invalid");
        MockHttpServletResponse response = new MockHttpServletResponse();
        boolean[] continued = {false};

        demoFilter.doFilter(request, response, (req, res) -> continued[0] = true);

        assertFalse(continued[0]);
        assertEquals(403, response.getStatus());
    }
}

