package com.campus.erp.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.URI;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/** Rejects unsafe browser requests that rely on ambient authentication cookies from an untrusted origin. */
public final class BrowserCsrfOriginFilter extends OncePerRequestFilter {

    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");
    private static final String ACCESS_COOKIE = "campus_access";
    private static final String REFRESH_COOKIE = "campus_refresh";

    private final Set<String> allowedOrigins;
    private final boolean requireTrustedOriginForAllWrites;

    public BrowserCsrfOriginFilter(String configuredOrigins) {
        this(configuredOrigins, false);
    }

    public BrowserCsrfOriginFilter(String configuredOrigins, boolean requireTrustedOriginForAllWrites) {
        this.allowedOrigins = Arrays.stream(configuredOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
        this.requireTrustedOriginForAllWrites = requireTrustedOriginForAllWrites;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if (SAFE_METHODS.contains(request.getMethod().toUpperCase())) {
            filterChain.doFilter(request, response);
            return;
        }

        String path = request.getRequestURI();
        boolean authCookiePresent = hasAuthCookie(request);
        boolean authEndpoint = path.equals("/api/v1/auth/login") || path.equals("/api/v1/auth/refresh");
        boolean bearerRequest = request.getHeader(HttpHeaders.AUTHORIZATION) != null
                && request.getHeader(HttpHeaders.AUTHORIZATION).startsWith("Bearer ");

        if ((!requireTrustedOriginForAllWrites && !authCookiePresent && !authEndpoint)
                || bearerRequest || hasTrustedOrigin(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        response.getWriter().write("{\"status\":403,\"code\":\"CSRF_ORIGIN_REJECTED\",\"message\":\"Request origin is not allowed\"}");
    }

    private boolean hasAuthCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return false;
        return Arrays.stream(cookies).anyMatch(cookie ->
                (ACCESS_COOKIE.equals(cookie.getName()) || REFRESH_COOKIE.equals(cookie.getName()))
                        && cookie.getValue() != null && !cookie.getValue().isBlank());
    }

    private boolean hasTrustedOrigin(HttpServletRequest request) {
        String origin = request.getHeader(HttpHeaders.ORIGIN);
        if (origin != null && !origin.isBlank()) return allowedOrigins.contains(origin);

        String referer = request.getHeader(HttpHeaders.REFERER);
        if (referer == null || referer.isBlank()) return false;
        try {
            URI uri = URI.create(referer);
            if (uri.getScheme() == null || uri.getRawAuthority() == null) return false;
            String refererOrigin = uri.getScheme() + "://" + uri.getRawAuthority();
            return allowedOrigins.contains(refererOrigin);
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }
}
