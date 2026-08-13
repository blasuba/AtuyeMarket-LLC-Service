package com.atuye_market.atuyemarket.config;

import com.atuye_market.atuyemarket.model.Admin;
import com.atuye_market.atuyemarket.repository.AdminRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initAdmin(AdminRepository adminRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            String targetUser = "esuba@blata.net";
            if (adminRepository.findByUsername(targetUser).isEmpty()) {
                Admin admin = Admin.builder()
                        .username(targetUser)
                        .passwordHash(passwordEncoder.encode("Esuba@blata"))
                        .roles("ROLE_ADMIN,ROLE_SUPERADMIN")
                        .enabled(true)
                        .createdAt(LocalDateTime.now())
                        .build();

                adminRepository.save(admin);
                System.out.println(">>> Default admin user created successfully: " + targetUser);
            }
        };
    }
}