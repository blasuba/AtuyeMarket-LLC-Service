package com.atuye_market.atuyemarket.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "companies")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Company {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true, length = 50)
    private String ticker;

    @Column(columnDefinition = "TEXT") // Better for long descriptions
    private String description;

    @Column(nullable = false)
    private boolean active = true;

    // --- NEW: AUTO-DATES ---
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // --- NEW: FOR REAL-TIME UI ---
    @Transient // This is NOT saved to MySQL, but sent to Angular
    private Double currentPrice;

    @Transient
    private Double priceChange;
}