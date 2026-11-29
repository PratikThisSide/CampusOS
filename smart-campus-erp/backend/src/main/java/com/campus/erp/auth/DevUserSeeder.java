package com.campus.erp.auth;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;

@Component
@Profile("!test")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class DevUserSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean enabled;
    private final Environment environment;
    private final String demoAdminPassword;
    private final String demoFacultyPassword;
    private final String demoStudentPassword;

    public DevUserSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder,
                         @Value("${campus.demo-seed-enabled:false}") boolean enabled,
                         Environment environment,
                         @Value("${DEMO_ADMIN_PASSWORD:}") String demoAdminPassword,
                         @Value("${DEMO_FACULTY_PASSWORD:}") String demoFacultyPassword,
                         @Value("${DEMO_STUDENT_PASSWORD:}") String demoStudentPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.enabled = enabled;
        this.environment = environment;
        this.demoAdminPassword = demoAdminPassword;
        this.demoFacultyPassword = demoFacultyPassword;
        this.demoStudentPassword = demoStudentPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (args.containsOption("bootstrap-admin")) return;
        if (!enabled) return;
        boolean devProfile = environment.acceptsProfiles(Profiles.of("dev"));
        boolean demoProfile = environment.acceptsProfiles(Profiles.of("demo"));
        if (!devProfile && !demoProfile) {
            throw new IllegalStateException("Demo account seeding requires the explicit dev or demo profile");
        }
        try {
            if (demoProfile) {
                ensureConfiguredPassword("DEMO_ADMIN_PASSWORD", demoAdminPassword);
                ensureConfiguredPassword("DEMO_FACULTY_PASSWORD", demoFacultyPassword);
                ensureConfiguredPassword("DEMO_STUDENT_PASSWORD", demoStudentPassword);
                ensureDemoUser("admin", "admin@example.test", demoAdminPassword, UserRole.ADMIN);
                ensureDemoUser("faculty1", "faculty1@example.test", demoFacultyPassword, UserRole.FACULTY);
                ensureDemoUser("student1", "student1@example.test", demoStudentPassword, UserRole.STUDENT);
                System.out.println("Configured synthetic demo accounts seeded.");
            } else {
                ensureDemoUser("admin", "admin@example.test", "admin123", UserRole.ADMIN);
                ensureDemoUser("faculty1", "faculty1@example.test", "faculty123", UserRole.FACULTY);
                ensureDemoUser("student1", "student1@example.test", "student123", UserRole.STUDENT);
                System.out.println("Development demo accounts seeded.");
            }
        } catch (Exception e) {
            throw new IllegalStateException("Development demo seeding failed", e);
        }
    }

    private void ensureConfiguredPassword(String propertyName, String password) {
        if (password == null || password.length() < 12) {
            throw new IllegalStateException(propertyName + " must be configured with at least 12 characters for the demo profile");
        }
    }

    private void ensureDemoUser(String username, String email, String password, UserRole role) {
        User user = userRepository.findByUsername(username).orElseGet(() -> new User(username, email, "", role));
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(role);
        user.setEnabled(true);
        userRepository.save(user);
    }
}
