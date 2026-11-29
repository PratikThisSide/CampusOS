package com.campus.erp.auth;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;

/** One-shot first-admin bootstrap; only runs when explicitly requested on the command line. */
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class AdminBootstrapCommand implements ApplicationRunner {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final UserService userService;
    private final ConfigurableApplicationContext applicationContext;

    public AdminBootstrapCommand(UserRepository userRepository, UserService userService,
                                 ConfigurableApplicationContext applicationContext) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.applicationContext = applicationContext;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!args.containsOption("bootstrap-admin")) return;

        try {
            if (userRepository.existsByRoleAndEnabledTrue(UserRole.ADMIN)) {
                throw new IllegalStateException("An enabled admin already exists; refusing first-admin bootstrap");
            }
            String username = required(args, "bootstrap-admin-username");
            String email = required(args, "bootstrap-admin-email");
            String temporaryPassword = generatePassword();
            User admin = userService.createUser(username, email, temporaryPassword, UserRole.ADMIN, null, null, true);

            System.out.println("First admin created.");
            System.out.println("Username: " + admin.getUsername());
            System.out.println("Temporary password (shown once): " + temporaryPassword);
        } finally {
            SpringApplication.exit(applicationContext, () -> 0);
        }
    }

    private static String required(ApplicationArguments args, String name) {
        var values = args.getOptionValues(name);
        if (values == null || values.size() != 1 || values.getFirst().isBlank()) {
            throw new IllegalArgumentException("Provide exactly one --" + name + "=<value>");
        }
        return values.getFirst().trim();
    }

    private static String generatePassword() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
