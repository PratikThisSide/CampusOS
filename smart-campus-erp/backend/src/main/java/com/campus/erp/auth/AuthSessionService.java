package com.campus.erp.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.Duration;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;

@Service
public class AuthSessionService {
    private final AuthSessionRepository repository;
    private final Duration idleTimeout;

    public AuthSessionService(AuthSessionRepository repository,
                              @Value("${app.security.session.idle-timeout:PT30M}") Duration idleTimeout) {
        this.repository = repository;
        this.idleTimeout = idleTimeout;
    }

    public UUID newSessionId() {
        return UUID.randomUUID();
    }

    @Transactional
    public void create(User user, UUID sessionId, String refreshToken, Instant expiresAt) {
        repository.save(new AuthSession(sessionId, user.getId(), hash(refreshToken), expiresAt));
    }

    @Transactional
    public Optional<AuthSession> rotate(String refreshToken, UUID nextSessionId,
                                        String nextRefreshToken, Instant nextExpiry) {
        AuthSession current = repository.findByRefreshTokenHashForUpdate(hash(refreshToken)).orElse(null);
        if (current == null) return Optional.empty();
        if (current.isRevoked()) {
            repository.revokeByUserIdAndRevokedFalse(current.getUserId());
            return Optional.empty();
        }
        Instant now = Instant.now();
        if (!current.getExpiresAt().isAfter(now) || isIdle(current, now)) {
            current.setRevoked(true);
            repository.save(current);
            return Optional.empty();
        }

        current.setRevoked(true);
        current.setLastUsedAt(now);
        repository.save(current);
        repository.save(new AuthSession(nextSessionId, current.getUserId(), hash(nextRefreshToken), nextExpiry));
        return Optional.of(current);
    }

    @Transactional
    public boolean isActive(UUID sessionId) {
        Instant now = Instant.now();
        AuthSession session = repository.findById(sessionId).orElse(null);
        if (session == null || session.isRevoked() || !session.getExpiresAt().isAfter(now)) return false;
        if (isIdle(session, now)) {
            session.setRevoked(true);
            return false;
        }
        if (session.getLastUsedAt().plusSeconds(60).isBefore(now)) session.setLastUsedAt(now);
        return true;
    }

    @Transactional(readOnly = true)
    public List<AuthSession> listActive(User user) {
        Instant now = Instant.now();
        return repository.findByUserIdAndRevokedFalseAndExpiresAtAfterOrderByCreatedAtDesc(user.getId(), now)
                .stream().filter(session -> !isIdle(session, now)).toList();
    }

    @Transactional
    public boolean revoke(UUID sessionId, User user) {
        return repository.findByIdAndUserId(sessionId, user.getId()).map(session -> {
            session.setRevoked(true);
            return true;
        }).orElse(false);
    }

    @Transactional
    public boolean revokePresentedToken(String refreshToken, User user) {
        return repository.findByRefreshTokenHashForUpdate(hash(refreshToken))
                .filter(session -> session.getUserId().equals(user.getId()))
                .map(session -> { session.setRevoked(true); return true; })
                .orElse(false);
    }

    @Transactional
    public long revokeAll(User user) {
        return repository.revokeByUserIdAndRevokedFalse(user.getId());
    }

    private static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is unavailable", e);
        }
    }

    private boolean isIdle(AuthSession session, Instant now) {
        return !session.getLastUsedAt().plus(idleTimeout).isAfter(now);
    }
}
