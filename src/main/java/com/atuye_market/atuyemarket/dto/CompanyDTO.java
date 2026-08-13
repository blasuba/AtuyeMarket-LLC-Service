package com.atuye_market.atuyemarket.dto;

import com.atuye_market.atuyemarket.model.Company;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompanyDTO {
    private Long id;
    private String name;
    private String ticker;
    private String description;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static CompanyDTO fromEntity(Company c) {
        return new CompanyDTO(c.getId(), c.getName(), c.getTicker(), c.getDescription(), c.isActive(), c.getCreatedAt(), c.getUpdatedAt());
    }
}

