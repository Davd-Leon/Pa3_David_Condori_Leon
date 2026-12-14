package com.davidleon.config;

import com.davidleon.model.AppUser;
import com.davidleon.model.UserRole;
import com.davidleon.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {
    @Bean
    CommandLineRunner createInitialAdmin(AppUserRepository userRepository,
                                         PasswordEncoder passwordEncoder,
                                         @Value("${app.admin.email}") String email,
                                         @Value("${app.admin.password}") String password) {
        return args -> {
            if (!userRepository.existsByEmailIgnoreCase(email)) {
                AppUser admin = new AppUser("David Leon", email.trim().toLowerCase(), null,
                        passwordEncoder.encode(password), UserRole.ADMIN);
                userRepository.save(admin);
            }
        };
    }
}
