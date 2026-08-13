// java
package com.atuye_market.atuyemarket.dto;

import com.atuye_market.atuyemarket.model.Contact;
import java.time.LocalDateTime;
import lombok.*;

@Data
public class ContactDTO {
    private Long id;
    private String name;
    private String email;
    private String phoneNumber;
    private String message;
    private LocalDateTime createdAt;

    public ContactDTO() {}

    public ContactDTO(Long id, String name, String email, String phoneNumber, String message, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.message = message;
        this.createdAt = createdAt;
    }

    public static ContactDTO fromEntity(Contact c) {
        return new ContactDTO(c.getId(), c.getName(), c.getEmail(), c.getPhoneNumber(), c.getMessage(), c.getCreatedAt());
    }


}