package com.atuye_market.atuyemarket.service;

import com.atuye_market.atuyemarket.model.Product;
import com.atuye_market.atuyemarket.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {
    private final ProductRepository repo;

    public ProductService(ProductRepository repo) {
        this.repo = repo;
    }

    public Product create(Product p) {
        return repo.save(p);
    }

    public List<Product> findAll() {
        return repo.findAll();
    }

    public Optional<Product> findById(Long id) {
        return repo.findById(id);
    }

    public Product update(Long id, Product updated) {
        return repo.findById(id).map(existing -> {
            existing.setName(updated.getName());
            existing.setDescription(updated.getDescription());
            existing.setPrice(updated.getPrice());
            return repo.save(existing);
        }).orElseGet(() -> {
            updated.setId(id);
            return repo.save(updated);
        });
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }
}
