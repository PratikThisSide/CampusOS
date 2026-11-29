package com.campus.erp.auth;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserPasswordHistoryRepository extends JpaRepository<UserPasswordHistory, UUID> {
    boolean existsByUserIdAndPasswordHash(UUID userId, String passwordHash);
    List<UserPasswordHistory> findTop5ByUserIdOrderByCreatedAtDesc(UUID userId);
    List<UserPasswordHistory> findByUserIdOrderByCreatedAtDesc(UUID userId);
}
