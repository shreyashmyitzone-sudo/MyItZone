package com.myitzone.config;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class PasswordHashGenerator {

    @Bean
    CommandLineRunner generateHash() {
        return args -> {
            String raw = "123456";
            String hashed = new BCryptPasswordEncoder().encode(raw);
            System.out.println("✅ BCrypt hash for 123456 = " + hashed);
        };
    }
}
