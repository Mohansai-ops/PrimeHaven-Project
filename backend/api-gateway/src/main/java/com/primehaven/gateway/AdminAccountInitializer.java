package com.primehaven.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminAccountInitializer implements CommandLineRunner {

    private static final String ADMIN_EMAIL = "admin@primehaven.com";

    private final UserAccountRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String adminPassword;

    public AdminAccountInitializer(
            UserAccountRepository users,
            PasswordEncoder passwordEncoder,
            @Value("${primehaven.admin.password}") String adminPassword
    ) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (adminPassword.isBlank()) {
            throw new IllegalStateException("PRIMEHAVEN_ADMIN_PASSWORD must be configured");
        }

        if (!users.existsByEmail(ADMIN_EMAIL)) {
            users.save(new UserAccount(
                    "PrimeHaven Admin",
                    ADMIN_EMAIL,
                    passwordEncoder.encode(adminPassword),
                    "ADMIN"
            ));
        }
    }
}
