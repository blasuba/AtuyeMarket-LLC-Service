package com.atuye_market.atuyemarket.model;

import jakarta.persistence.*;
import lombok.Data; // IMPORT ADDED

@Entity
@Table(name = "system_settings")
@Data // LOMBOK ANNOTATION ADDED (Replaces all getters/setters)
public class Settings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name = "Admin User";
    private String email = "admin@atuyemarket.com";
    private boolean emailNotifications = false;

    @Column(columnDefinition = "TEXT")
    private String welcomeMessage = "Hi! Thank you for reaching out. We have received your inquiry and will respond shortly.";
}