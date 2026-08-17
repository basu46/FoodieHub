package com.fooddelivery.config;

import com.fooddelivery.entity.User;
import com.fooddelivery.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SeedDataConfig {

    @Bean
    public CommandLineRunner seedDemoUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            ensureUser(userRepository, passwordEncoder, "customer@foodiehub.com", "John Doe", "8888888888",
                    "ROLE_CUSTOMER", "customer123");
            ensureUser(userRepository, passwordEncoder, "admin@foodiehub.com", "Admin User", "9999999999",
                    "ROLE_ADMIN", "admin123");
        };
    }

    private void ensureUser(UserRepository userRepository, PasswordEncoder passwordEncoder, String email,
            String fullName, String phone, String role, String rawPassword) {
        if (userRepository.findByEmail(email).isPresent()) {
            return;
        }

        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhoneNumber(phone);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setStatus("Active");
        userRepository.save(user);
    }
}
