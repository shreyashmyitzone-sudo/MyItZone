package com.myitzone.helper;

import com.myitzone.Repository.SuperAdminTwoRepository;
import com.myitzone.entity.SuperAdminTwo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class SuperAdminTwoInitializer implements CommandLineRunner {

    private final SuperAdminTwoRepository sa2Repo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        String username = "superadmin2";
        String rawPassword = "123456";

        sa2Repo.findByUsername(username).ifPresentOrElse(
                user -> log.info("🔑 SuperAdmin2 '{}' already exists. Skipping creation.", username),
                () -> {
                    SuperAdminTwo sa2 = new SuperAdminTwo();
                    sa2.setUsername(username);
                    sa2.setPassword(passwordEncoder.encode(rawPassword)); // encode password
                    sa2.setCurrentCompanySlug("default-slug");
                    sa2.setEmail("superadmin2@myitzone.com"); // ✅ Must set email

                    sa2Repo.save(sa2); // Corrected repository reference
                    log.info("✅ SuperAdmin2 '{}' created with default password '{}'", username, rawPassword);
                }
        );
    }
}
