package com.atuye_market.atuyemarket.controller;

import com.atuye_market.atuyemarket.model.Settings;
import com.atuye_market.atuyemarket.service.SettingsService;
import com.atuye_market.atuyemarket.repository.ConversationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class SettingsController {

    @Autowired
    private SettingsService settingsService;

    @Autowired
    private ConversationRepository conversationRepo;

    @GetMapping("/settings/profile")
    public ResponseEntity<Map<String, String>> getProfileSettings() {
        Settings settings = settingsService.getSettings();
        Map<String, String> response = new HashMap<>();
        response.put("name", settings.getName());
        response.put("email", settings.getEmail());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/settings/profile")
    public ResponseEntity<Settings> saveProfile(@RequestBody Map<String, String> body) {
        Settings updated = settingsService.updateProfile(
                body.get("name"),
                body.get("email")
        );
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/settings/chat")
    public ResponseEntity<Map<String, Object>> getChatSettings() {
        Settings settings = settingsService.getSettings();
        Map<String, Object> response = new HashMap<>();
        response.put("emailNotifications", settings.isEmailNotifications());
        response.put("welcomeMessage", settings.getWelcomeMessage());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/settings/chat")
    public ResponseEntity<Settings> saveChatSettings(@RequestBody Map<String, Object> body) {
        Settings updated = settingsService.updateChatConfig(
                (Boolean) body.get("emailNotifications"),
                (String) body.get("welcomeMessage")
        );
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/settings/chat/toggle-email")
    public ResponseEntity<Settings> toggleEmailAlerts(@RequestBody Map<String, Boolean> body) {
        Settings updated = settingsService.patchEmailToggle(body.get("enabled"));
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/conversations/metrics/count")
    public ResponseEntity<Map<String, Long>> getSystemThreadsCount() {
        long count = conversationRepo.count();
        Map<String, Long> response = new HashMap<>();
        response.put("count", count);
        return ResponseEntity.ok(response);
    }
}