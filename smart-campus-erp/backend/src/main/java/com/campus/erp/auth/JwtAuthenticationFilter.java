package com.campus.erp.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Profile("!test & !demo-no-auth")
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final AuthSessionService sessionService;
    private final boolean adminMfaRequired;

    public JwtAuthenticationFilter(JwtService jwtService, UserDetailsService userDetailsService,
                                   AuthSessionService sessionService,
                                   @Value("${app.security.mfa.admin-required:true}") boolean adminMfaRequired) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.sessionService = sessionService;
        this.adminMfaRequired = adminMfaRequired;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        String token = authHeader != null && authHeader.startsWith("Bearer ")
                ? authHeader.substring(7) : accessTokenCookie(request);
        if (token == null || token.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            if (!"access".equals(jwtService.extractTokenType(token))) {
                sendError(response, "Invalid token type");
                return;
            }
            if (jwtService.isTokenExpired(token)) {
                sendError(response, "Token has expired");
                return;
            }

            String username = jwtService.extractUsername(token);

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                if (jwtService.isTokenValid(token)) {
                    if (!userDetails.isEnabled()) {
                        sendError(response, "Account is disabled");
                        return;
                    }
                    java.util.UUID sessionId = jwtService.extractSessionId(token);
                    if (sessionId != null && !sessionService.isActive(sessionId)) {
                        sendError(response, "Session has been revoked or expired");
                        return;
                    }
                    if (userDetails instanceof SecurityUser securityUser
                            && securityUser.mustChangePassword()
                            && !isAllowedDuringPasswordChange(request.getRequestURI()
                                    .substring(request.getContextPath().length()))) {
                        response.setStatus(HttpStatus.FORBIDDEN.value());
                        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                        response.getWriter().write("{\"status\":403,\"code\":\"PASSWORD_CHANGE_REQUIRED\",\"message\":\"Change your temporary password before continuing\"}");
                        return;
                    }
                    if (adminMfaRequired && userDetails instanceof SecurityUser securityUser
                            && securityUser.getRole() == UserRole.ADMIN && !securityUser.getUser().isMfaEnabled()
                            && !isAllowedDuringMfaSetup(request.getRequestURI().substring(request.getContextPath().length()))) {
                        response.setStatus(HttpStatus.FORBIDDEN.value());
                        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                        response.getWriter().write("{\"status\":403,\"code\":\"MFA_SETUP_REQUIRED\",\"message\":\"Set up authenticator MFA before continuing\"}");
                        return;
                    }
                    Object principal = (userDetails instanceof SecurityUser su && su.getUser() != null)
                            ? su.getUser()
                            : userDetails;
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    principal, null, userDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception e) {
            sendError(response, "Invalid token");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private static boolean isAllowedDuringPasswordChange(String path) {
        return path.equals("/api/v1/auth/change-password")
                || path.equals("/api/v1/auth/me")
                || path.equals("/api/v1/auth/logout");
    }

    private static boolean isAllowedDuringMfaSetup(String path) {
        return path.equals("/api/v1/auth/mfa/setup") || path.equals("/api/v1/auth/mfa/confirm")
                || path.equals("/api/v1/auth/me") || path.equals("/api/v1/auth/logout")
                || path.equals("/api/v1/auth/change-password");
    }

    private static String accessTokenCookie(HttpServletRequest request) {
        jakarta.servlet.http.Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;
        for (jakarta.servlet.http.Cookie cookie : cookies) {
            if ("campus_access".equals(cookie.getName())) return cookie.getValue();
        }
        return null;
    }

    private void sendError(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("{\"status\":401,\"code\":\"UNAUTHORIZED\",\"message\":\"" + message + "\"}");
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.equals("/api/v1/auth/login") || path.equals("/api/v1/auth/refresh");
    }
}
