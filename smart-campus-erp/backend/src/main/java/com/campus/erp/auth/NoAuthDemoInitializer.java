package com.campus.erp.auth;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;

/** Creates a non-login identity for local demos so existing audit attribution can remain intact. */
@Component
@Profile("demo-no-auth")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class NoAuthDemoInitializer implements ApplicationRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;
    private final boolean explicitlyEnabled;

    public NoAuthDemoInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder,
                                 Environment environment,
                                 @org.springframework.beans.factory.annotation.Value("${campus.demo-no-auth-enabled:false}") boolean explicitlyEnabled) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.environment = environment;
        this.explicitlyEnabled = explicitlyEnabled;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!explicitlyEnabled || environment.acceptsProfiles(org.springframework.core.env.Profiles.of("prod"))) {
            throw new IllegalStateException("The demo-no-auth profile requires explicit opt-in and must not run with prod");
        }
        userRepository.findByUsername(NoAuthDemoIdentity.username()).ifPresentOrElse(user -> {
            if (user.getRole() != UserRole.ADMIN || !user.isEnabled()) {
                throw new IllegalStateException("Local demo identity must remain an enabled admin account");
            }
        }, () -> {
            byte[] random = new byte[48];
            new SecureRandom().nextBytes(random);
            User demoAdmin = new User(NoAuthDemoIdentity.username(), "local-demo-admin@localhost.invalid",
                    passwordEncoder.encode(Base64.getUrlEncoder().withoutPadding().encodeToString(random)), UserRole.ADMIN);
            demoAdmin.setMustChangePassword(false);
            demoAdmin.setMfaEnabled(false);
            userRepository.save(demoAdmin);
        });
    }
}
