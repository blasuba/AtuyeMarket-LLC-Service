package com.atuye_market.atuyemarket.service;

import com.atuye_market.atuyemarket.model.Settings;
import com.atuye_market.atuyemarket.repository.SettingsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SettingsService {

    @Autowired
    private SettingsRepository settingsRepo;

    public Settings getSettings() {
        return settingsRepo.findById(1L).orElseGet(() -> {
            Settings defaults = new Settings();
            defaults.setId(1L);
            return settingsRepo.save(defaults);
        });
    }

    @Transactional
    public Settings updateProfile(String name, String email) {
        Settings settings = getSettings();
        settings.setName(name);
        settings.setEmail(email);
        return settingsRepo.save(settings);
    }

    @Transactional
    public Settings updateChatConfig(boolean emailNotifications, String welcomeMessage) {
        Settings settings = getSettings();
        settings.setEmailNotifications(emailNotifications);
        settings.setWelcomeMessage(welcomeMessage);
        return settingsRepo.save(settings);
    }

    @Transactional
    public Settings patchEmailToggle(boolean enabled) {
        Settings settings = getSettings();
        settings.setEmailNotifications(enabled);
        return settingsRepo.save(settings);
    }
}
