package com.campus.erp.auth;

import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.List;

/** Supplies a local-only admin identity for the unauthenticated UI walkthrough profile. */
@Component
@Profile("demo-no-auth")
public class NoAuthDemoIdentity {
    private static final String USERNAME = "local-demo-admin";
    private final UserRepository userRepository;

    public NoAuthDemoIdentity(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UsernamePasswordAuthenticationToken authentication() {
        User demoAdmin = userRepository.findByUsername(USERNAME)
                .filter(User::isEnabled)
                .filter(user -> user.getRole() == UserRole.ADMIN)
                .orElseThrow(() -> new IllegalStateException("Local demo identity has not been initialized"));
        return new UsernamePasswordAuthenticationToken(demoAdmin, null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
    }

    public static String username() {
        return USERNAME;
    }
}
