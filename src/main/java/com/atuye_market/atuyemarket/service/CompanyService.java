package com.atuye_market.atuyemarket.service;

import com.atuye_market.atuyemarket.model.Company;
import com.atuye_market.atuyemarket.repository.CompanyRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CompanyService {
    private final CompanyRepository repo;

    public CompanyService(CompanyRepository repo) {
        this.repo = repo;
    }

    public Company create(Company c) {
        // 1. Validation check
        if (repo.existsByTicker(c.getTicker())) {
            throw new RuntimeException("Ticker " + c.getTicker() + " already exists!");
        }

        // 2. Logic (createdAt is handled by the DB if you used @PrePersist,
        // but manual setting works too!)
        c.setCreatedAt(LocalDateTime.now());
        c.setActive(true); // Ensure new companies start as active

        return repo.save(c);
    }

    public List<Company> findAll() {
        return repo.findAll();
    }

    public Optional<Company> findById(Long id) {
        return repo.findById(id);
    }

    public Optional<Company> update(Long id, Company updated) {
        return repo.findById(id).map(existing -> {
            existing.setName(updated.getName());
            existing.setDescription(updated.getDescription());
            existing.setTicker(updated.getTicker());
            existing.setActive(updated.isActive());
            existing.setUpdatedAt(LocalDateTime.now());
            return repo.save(existing);
        });
    }

    public void delete(Long id) {
        repo.deleteById(id); // ✅ This removes it from the database table permanently
    }
}

