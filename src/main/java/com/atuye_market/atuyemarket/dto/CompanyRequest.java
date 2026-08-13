// package: com.atuye_market.atuyemarket.dto
package com.atuye_market.atuyemarket.dto;

import com.atuye_market.atuyemarket.model.Company;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompanyRequest {
    private String name;
    private String ticker;
    private String description;
    private boolean active = true;

    public Company toEntity() {
        return Company.builder()
                .name(this.name)
                .ticker(this.ticker)
                .description(this.description)
                .active(this.active)
                .build();
    }
}
