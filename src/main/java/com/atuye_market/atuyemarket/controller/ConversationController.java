package com.atuye_market.atuyemarket.controller;

import com.atuye_market.atuyemarket.dto.ConversationInitDTO;
import com.atuye_market.atuyemarket.dto.ReplyRequestDTO;
import com.atuye_market.atuyemarket.model.Conversation;
import com.atuye_market.atuyemarket.model.MessageEntry;
import com.atuye_market.atuyemarket.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:4200")
public class ConversationController {

    @Autowired
    private MessageService messageService;

    // 1. GET all conversations for the Inbox list
    @GetMapping("/admin/conversations")
    public List<Conversation> getAll() {
        return messageService.getAllConversations();
    }

    // 2. POST a reply to a specific conversation
    @PostMapping("/admin/conversations/{id}/reply")
    public ResponseEntity<?> reply(@PathVariable Long id, @RequestBody ReplyRequestDTO payload) {
        try {
            messageService.processAdminReply(id, payload.getMessage());
            return ResponseEntity.ok().body(Map.of(
                    "status", "success",
                    "message", "Reply saved and email sent."
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }

    // 3. NEW: Endpoint initialized by the Angular Shared Chat Bridge for legacy items
    @PostMapping("/conversations/init")
    public ResponseEntity<?> initializeThread(@RequestBody ConversationInitDTO dto) {
        try {
            // Delegating core data mutations directly to your transactional service layer
            Conversation savedConversation = messageService.initializeNewConversationChannel(dto);
            return ResponseEntity.ok(savedConversation);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", "Error initializing chat record: " + e.getMessage()
            ));
        }
    }

    // 4. Endpoint for the public website contact form
    @PostMapping("/public/contact")
    public ResponseEntity<?> publicContact(@RequestBody ConversationInitDTO payload) {
        messageService.processUserMessage(
                payload.getUserEmail(),
                payload.getUserName(),
                payload.getSubject(),
                payload.getFirstMessage()
        );
        return ResponseEntity.ok().body(Map.of("message", "We have received your message!"));
    }

    @GetMapping("/{id}/messages")
    public ResponseEntity<java.util.List<MessageEntry>> getConversationMessages(@PathVariable("id") Long id) {
        java.util.List<MessageEntry> messages = messageService.getMessagesByConversationId(id);
        return ResponseEntity.ok(messages);
    }
}