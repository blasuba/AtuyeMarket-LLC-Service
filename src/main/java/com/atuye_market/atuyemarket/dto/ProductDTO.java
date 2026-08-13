package com.atuye_market.atuyemarket.dto;

import com.atuye_market.atuyemarket.model.Product;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {
    private Long id;
    private String name;
    private String description;
    private double price;

    public static ProductDTO fromEntity(Product product) {
        if (product == null) return null;
        return new ProductDTO(product.getId(), product.getName(), product.getDescription(), product.getPrice());
    }
}