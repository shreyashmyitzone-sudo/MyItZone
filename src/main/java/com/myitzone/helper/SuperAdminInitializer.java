package com.myitzone.helper;
import com.myitzone.Repository.UserRepository;
import com.myitzone.entity.User;
import com.myitzone.entity.Role; // adjust if Role is an enum or entity
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SuperAdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        String username = "superadmin3";
        String rawPassword = "123456";

        userRepository.findByUsername(username).ifPresentOrElse(
                user -> {
                    log.info("🔑 SuperAdmin '{}' already exists. Skipping creation.", username);
                },
                () -> {
                    User superAdmin = new User();
                    superAdmin.setUsername(username);
                    superAdmin.setPassword(passwordEncoder.encode(rawPassword));
                    superAdmin.setRole(Role.SUPER_ADMIN_TWO); // ✅ adjust role as needed
                    userRepository.save(superAdmin);

                    log.info("✅ SuperAdmin '{}' created with default password '{}'", username, rawPassword);
                }
        );
    }
}
