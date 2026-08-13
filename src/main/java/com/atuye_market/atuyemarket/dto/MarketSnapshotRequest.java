package com.atuye_market.atuyemarket.dto;

import com.atuye_market.atuyemarket.model.MarketSnapshot;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MarketSnapshotRequest {
    @NotNull
    private Long companyId;

    @NotNull
    private BigDecimal price;

    private Long volume;

    private LocalDateTime timestamp;

    private String source;

    private String notes;

    public MarketSnapshot toEntity(com.atuye_market.atuyemarket.model.Company company) {
        return MarketSnapshot.builder()
                .company(company)
                .price(this.price)
                .volume(this.volume)
                .timestamp(this.timestamp != null ? this.timestamp : LocalDateTime.now())
                .source(this.source)
                .notes(this.notes)
                .build();
    }
}

