package com.atuye_market.atuyemarket.controller;

import com.atuye_market.atuyemarket.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:4200")
public class EmailController {

    @Autowired
    private EmailService emailService; // Call the service instead of the mailSender directly

    @PostMapping("/send-reply")
    public ResponseEntity<?> sendReply(@RequestBody Map<String, String> request) {
        // 1. Extract data
        String to = request.get("to");
        String subject = request.get("subject");
        String message = request.get("message");

        // 2. Trigger the background process
        emailService.sendAsyncEmail(to, subject, message);

        // 3. Return response IMMEDIATELY
        return ResponseEntity.ok().body(Map.of(
                "status", "success",
                "message", "Process started. Email will be sent to " + to
        ));
    }
}