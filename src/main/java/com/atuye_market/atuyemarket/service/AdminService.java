package com.atuye_market.atuyemarket.service;

import com.atuye_market.atuyemarket.model.Admin;
import com.atuye_market.atuyemarket.repository.AdminRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class AdminService {
    private final AdminRepository repo;
    private final PasswordEncoder encoder;

    public AdminService(AdminRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    public Admin createAdmin(String username, String rawPassword, String roles) {
        if (repo.existsByUsername(username)) {
            throw new IllegalArgumentException("username already exists");
        }
        Admin a = Admin.builder()
                .username(username)
                .passwordHash(encoder.encode(rawPassword))
                .roles(roles)
                .enabled(true)
                .createdAt(LocalDateTime.now())
                .build();
        return repo.save(a);
    }

    public Optional<Admin> findByUsername(String username) {
        return repo.findByUsername(username);
    }
}

