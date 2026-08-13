package com.atuye_market.atuyemarket.repository;

import com.atuye_market.atuyemarket.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}