package com.atuye_market.atuyemarket.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "market_snapshots")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarketSnapshot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "company_id")
    private Company company;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal price;

    @Column
    private Long volume;

    @Column(length = 255)
    private String source;

    @Column(length = 2000)
    private String notes;
}

