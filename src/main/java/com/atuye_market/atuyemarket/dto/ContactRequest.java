// java
package com.atuye_market.atuyemarket.dto;

import com.atuye_market.atuyemarket.model.Contact;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
public class ContactRequest {
    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email")
    private String email;

    private String phoneNumber;

    @NotBlank(message = "Message is required")
    private String message;

    // Standard Getters and Setters (Do not use Lombok for 1 minute to test)
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Contact toEntity() {
        return Contact.builder()
                .name(this.name)
                .email(this.email)
                .phoneNumber(this.phoneNumber)
                .message(this.message)
                .createdAt(LocalDateTime.now())
                .build();
    }
}