package com.campus.erp.auth;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/** Per-process progressive login throttling by both source IP and normalized account identifier. */
@Component
public class LoginAttemptGuard {
    private final int maxAttempts;
    private final Duration baseLockout;
    private final Duration maxLockout;
    private final Map<String, AttemptState> attempts = new HashMap<>();

    public LoginAttemptGuard(
            @Value("${app.security.login.max-attempts:5}") int maxAttempts,
            @Value("${app.security.login.lockout-base:PT1M}") Duration baseLockout,
            @Value("${app.security.login.lockout-max:PT15M}") Duration maxLockout) {
        this.maxAttempts = Math.max(1, maxAttempts);
        this.baseLockout = baseLockout;
        this.maxLockout = maxLockout.compareTo(baseLockout) < 0 ? baseLockout : maxLockout;
    }

    public synchronized void check(HttpServletRequest request, String username) {
        Instant now = Instant.now();
        cleanup(now);
        for (String key : keys(request, username)) {
            AttemptState state = attempts.get(key);
            if (state != null && state.lockedUntil() != null && state.lockedUntil().isAfter(now)) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                        "Too many sign-in attempts. Try again later.");
            }
        }
    }

    public synchronized void failed(HttpServletRequest request, String username) {
        Instant now = Instant.now();
        for (String key : keys(request, username)) {
            AttemptState previous = attempts.get(key);
            int failures = previous == null ? 1 : previous.failures() + 1;
            int threshold = key.startsWith("ip:") ? maxAttempts * 4 : maxAttempts;
            Instant lockedUntil = null;
            if (failures >= threshold) {
                int escalation = Math.min(20, (failures - threshold) / threshold);
                long multiplier = 1L << escalation;
                Duration lockout;
                try {
                    lockout = baseLockout.multipliedBy(multiplier);
                } catch (ArithmeticException ex) {
                    lockout = maxLockout;
                }
                if (lockout.compareTo(maxLockout) > 0) lockout = maxLockout;
                lockedUntil = now.plus(lockout);
            }
            attempts.put(key, new AttemptState(failures, lockedUntil, now));
        }
    }

    public synchronized void succeeded(HttpServletRequest request, String username) {
        for (String key : keys(request, username)) attempts.remove(key);
    }

    private static String[] keys(HttpServletRequest request, String username) {
        String remoteAddress = request.getRemoteAddr() == null ? "unknown" : request.getRemoteAddr();
        String normalizedUsername = username == null ? "" : username.trim().toLowerCase();
        return new String[]{"ip:" + remoteAddress, "account:" + sha256(normalizedUsername)};
    }

    private void cleanup(Instant now) {
        attempts.entrySet().removeIf(entry -> entry.getValue().lockedUntil() == null
                && entry.getValue().lastAttempt().plus(maxLockout).isBefore(now));
    }

    private static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder encoded = new StringBuilder(digest.length * 2);
            for (byte part : digest) encoded.append(String.format("%02x", part));
            return encoded.toString();
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 is required by the Java runtime", impossible);
        }
    }

    private record AttemptState(int failures, Instant lockedUntil, Instant lastAttempt) { }
}
