package com.campus.erp.auth;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CookieValue;

import jakarta.validation.Valid;
import java.util.Map;
import java.time.Instant;
import java.util.UUID;
import java.util.List;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;
    private final AuthSessionService sessionService;
    private final LoginAttemptGuard loginAttemptGuard;
    private final MfaService mfaService;
    private final boolean secureCookies;
    private final boolean adminMfaRequired;

    public AuthController(UserService userService, JwtService jwtService, AuthSessionService sessionService,
                          LoginAttemptGuard loginAttemptGuard,
                          MfaService mfaService,
                          @Value("${app.security.cookies-secure:false}") boolean secureCookies,
                          @Value("${app.security.mfa.admin-required:true}") boolean adminMfaRequired) {
        this.userService = userService;
        this.jwtService = jwtService;
        this.sessionService = sessionService;
        this.loginAttemptGuard = loginAttemptGuard;
        this.mfaService = mfaService;
        this.secureCookies = secureCookies;
        this.adminMfaRequired = adminMfaRequired;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest) {
        loginAttemptGuard.check(servletRequest, request.username());
        SecurityUser securityUser;
        try {
            securityUser = userService.loadUserByUsername(request.username());
        } catch (org.springframework.security.core.userdetails.UsernameNotFoundException ex) {
            loginAttemptGuard.failed(servletRequest, request.username());
            throw new BadCredentialsException("Invalid username or password");
        }

        if (!securityUser.isEnabled()) {
            loginAttemptGuard.failed(servletRequest, request.username());
            throw new BadCredentialsException("Invalid username or password");
        }

        boolean passwordMatches = userService.checkPassword(request.password(), securityUser.getPassword());
        if (!passwordMatches) {
            loginAttemptGuard.failed(servletRequest, request.username());
            throw new BadCredentialsException("Invalid username or password");
        }
        User user = userService.findUserByUsername(request.username());
        if (user.isMfaEnabled() && !mfaService.verify(user, request.mfaCode())) {
            loginAttemptGuard.failed(servletRequest, request.username());
            throw new BadCredentialsException("Invalid username or password");
        }
        loginAttemptGuard.succeeded(servletRequest, request.username());
        UUID sessionId = sessionService.newSessionId();
        String accessToken = jwtService.generateAccessToken(user, sessionId);
        String refreshToken = jwtService.generateRefreshToken(user, sessionId);
        sessionService.create(user, sessionId, refreshToken, jwtService.extractExpiration(refreshToken).toInstant());

        AuthResponse response = new AuthResponse(
            null,
            null,
            "Bearer",
            jwtService.getAccessTokenExpiration(),
            user.getRole().name(),
            user.getUsername(),
            user.mustChangePassword(),
            requiresMfaSetup(user)
        );

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, accessCookie(accessToken).toString())
                .header(HttpHeaders.SET_COOKIE, refreshCookie(refreshToken).toString()).body(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody(required = false) RefreshTokenRequest request,
                                     @CookieValue(name = "campus_refresh", required = false) String refreshCookie) {
        try {
            String refreshToken = request != null && request.refreshToken() != null
                    ? request.refreshToken() : refreshCookie;
            if (refreshToken == null || refreshToken.isBlank()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid or expired refresh token"));
            }

            if (!jwtService.isTokenValid(refreshToken)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid or expired refresh token"));
            }

            String tokenType = jwtService.extractTokenType(refreshToken);
            if (!"refresh".equals(tokenType)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Token is not a refresh token"));
            }

            UUID currentSessionId = jwtService.extractSessionId(refreshToken);
            if (currentSessionId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid or expired refresh token"));
            }
            String username = jwtService.extractUsername(refreshToken);
            User user = userService.findUserByUsername(username);
            UUID nextSessionId = sessionService.newSessionId();
            String nextRefreshToken = jwtService.generateRefreshToken(user, nextSessionId);
            if (sessionService.rotate(refreshToken, nextSessionId, nextRefreshToken,
                    jwtService.extractExpiration(nextRefreshToken).toInstant()).isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid or expired refresh token"));
            }
            String newAccessToken = jwtService.generateAccessToken(user, nextSessionId);

            AuthResponse response = new AuthResponse(
                null,
                null,
                "Bearer",
                jwtService.getAccessTokenExpiration(),
                user.getRole().name(),
                user.getUsername(),
                user.mustChangePassword(),
                requiresMfaSetup(user)
            );

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, accessCookie(newAccessToken).toString())
                    .header(HttpHeaders.SET_COOKIE, refreshCookie(nextRefreshToken).toString()).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Invalid refresh token"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(@RequestBody(required = false) LogoutRequest request,
                                                       @CookieValue(name = "campus_refresh", required = false) String refreshCookie) {
        User user = authenticatedUser();
        String refreshToken = request != null && request.refreshToken() != null
                ? request.refreshToken() : refreshCookie;
        if (refreshToken != null && !refreshToken.isBlank()) {
            sessionService.revokePresentedToken(refreshToken, user);
        }
        ResponseCookie expiredCookie = ResponseCookie.from("campus_refresh", "")
                .httpOnly(true).secure(secureCookies).sameSite("Strict").path("/api/v1/auth")
                .maxAge(Duration.ZERO).build();
        ResponseCookie expiredAccessCookie = ResponseCookie.from("campus_access", "")
                .httpOnly(true).secure(secureCookies).sameSite("Strict").path("/api/v1")
                .maxAge(Duration.ZERO).build();
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, expiredCookie.toString(), expiredAccessCookie.toString())
                .body(Map.of("message", "Logged out successfully"));
    }

    @GetMapping("/sessions")
    public ResponseEntity<List<SessionResponse>> sessions() {
        return ResponseEntity.ok(sessionService.listActive(authenticatedUser()).stream()
                .map(session -> new SessionResponse(session.getId(), session.getCreatedAt(),
                        session.getLastUsedAt(), session.getExpiresAt()))
                .toList());
    }

    @DeleteMapping("/sessions/{sessionId}")
    public ResponseEntity<Void> revokeSession(@PathVariable UUID sessionId) {
        return sessionService.revoke(sessionId, authenticatedUser())
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @PostMapping("/logout-all")
    public ResponseEntity<Map<String, Long>> logoutAll() {
        return ResponseEntity.ok(Map.of("revokedSessions", sessionService.revokeAll(authenticatedUser())));
    }

    @PostMapping("/change-password")
    public ResponseEntity<Map<String, String>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();
        User user = principal instanceof User authenticatedUser
                ? authenticatedUser
                : principal instanceof SecurityUser securityUser
                    ? securityUser.getUser()
                    : userService.findUserByUsername(authentication.getName());
        userService.changePassword(user, request.currentPassword(), request.newPassword());
        return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Not authenticated"));
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof SecurityUser securityUser) {
            return ResponseEntity.ok(Map.of(
                "username", securityUser.getUsername(),
                "role", securityUser.getRole().name(),
                "enabled", securityUser.isEnabled(),
                "mustChangePassword", securityUser.getUser().mustChangePassword(),
                "requiresMfaSetup", requiresMfaSetup(securityUser.getUser())
            ));
        } else if (principal instanceof User user) {
            return ResponseEntity.ok(Map.of(
                "username", user.getUsername(),
                "role", user.getRole().name(),
                "enabled", user.isEnabled(),
                "mustChangePassword", user.mustChangePassword(),
                "requiresMfaSetup", requiresMfaSetup(user)
            ));
        } else {
            User user = userService.findUserByUsername(authentication.getName());
            return ResponseEntity.ok(Map.of(
                "username", user.getUsername(),
                "role", user.getRole().name(),
                "enabled", user.isEnabled(),
                "mustChangePassword", user.mustChangePassword(),
                "requiresMfaSetup", requiresMfaSetup(user)
            ));
        }
    }

    public record ChangePasswordRequest(
            @jakarta.validation.constraints.NotBlank String currentPassword,
            @jakarta.validation.constraints.NotBlank String newPassword) { }

    public record LogoutRequest(String refreshToken) { }
    public record SessionResponse(UUID id, Instant createdAt, Instant lastUsedAt, Instant expiresAt) { }

    private User authenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();
        return principal instanceof User user ? user
                : principal instanceof SecurityUser securityUser ? securityUser.getUser()
                : userService.findUserByUsername(authentication.getName());
    }

    private boolean requiresMfaSetup(User user) {
        return adminMfaRequired && user.getRole() == UserRole.ADMIN && !user.isMfaEnabled();
    }

    private ResponseCookie refreshCookie(String refreshToken) {
        return ResponseCookie.from("campus_refresh", refreshToken)
                .httpOnly(true)
                .secure(secureCookies)
                .sameSite("Strict")
                .path("/api/v1/auth")
                .maxAge(Duration.ofMillis(jwtService.getRefreshTokenExpiration()))
                .build();
    }

    private ResponseCookie accessCookie(String accessToken) {
        return ResponseCookie.from("campus_access", accessToken)
                .httpOnly(true)
                .secure(secureCookies)
                .sameSite("Strict")
                .path("/api/v1")
                .maxAge(Duration.ofMillis(jwtService.getAccessTokenExpiration()))
                .build();
    }
}
