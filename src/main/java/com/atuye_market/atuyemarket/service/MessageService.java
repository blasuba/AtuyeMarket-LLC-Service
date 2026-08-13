package com.atuye_market.atuyemarket.service;

import com.atuye_market.atuyemarket.dto.ConversationInitDTO;
import com.atuye_market.atuyemarket.model.Conversation;
import com.atuye_market.atuyemarket.model.MessageEntry;
import com.atuye_market.atuyemarket.repository.ConversationRepository;
import com.atuye_market.atuyemarket.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class MessageService {

    @Autowired
    private ConversationRepository conversationRepo;

    @Autowired
    private MessageRepository messageRepo;

    @Autowired
    private EmailService emailService;

    /**
     * Initializes a brand new chat conversation channel from a legacy record link
     * and processes the initial administrative outbound response.
     */
    @Transactional
    public Conversation initializeNewConversationChannel(ConversationInitDTO dto) {
        Conversation conversation = new Conversation();
        conversation.setUserEmail(dto.getUserEmail());
        conversation.setUserName(dto.getUserName());
        conversation.setSubject(dto.getSubject());
        conversation.setStatus("REPLIED");
        conversation.setMessages(new ArrayList<>());

        Conversation savedConversation = conversationRepo.save(conversation);

        MessageEntry message = new MessageEntry();
        message.setConversation(savedConversation);
        message.setContent(dto.getFirstMessage());
        message.setSenderType("ADMIN");
        message.setTimestamp(new java.util.Date());

        messageRepo.save(message);
        savedConversation.getMessages().add(message);

        emailService.sendAsyncEmail(
                savedConversation.getUserEmail(),
                "Re: " + savedConversation.getSubject(),
                dto.getFirstMessage()
        );

        return savedConversation;
    }

    /**
     * UPDATED: Handles user messages safely by locating the existing record history
     * instead of breaking it into fragmented pieces.
     */
    @Transactional
    public void processUserMessage(String email, String name, String subject, String content) {
        // Find the absolute latest conversation for this user email, regardless of its status.
        Conversation conversation = conversationRepo.findFirstByUserEmailOrderByIdDesc(email)
                .map(existingConv -> {
                    // FIX: If it was ARCHIVED or REPLIED, bring it back to LIVE/OPEN state
                    if (!"OPEN".equals(existingConv.getStatus())) {
                        existingConv.setStatus("OPEN");
                    }
                    return conversationRepo.save(existingConv);
                })
                .orElseGet(() -> {
                    // Create an completely fresh one if they have zero prior contact history
                    Conversation newConv = new Conversation();
                    newConv.setUserEmail(email);
                    newConv.setUserName(name);
                    newConv.setSubject(subject);
                    newConv.setStatus("OPEN");
                    return conversationRepo.save(newConv);
                });

        // 2. Map message entry directly to the unified persistent history thread
        MessageEntry message = new MessageEntry();
        message.setConversation(conversation);
        message.setContent(content);
        message.setSenderType("USER");
        message.setTimestamp(new java.util.Date());

        messageRepo.save(message);
    }

    /**
     * Handles the Admin's reply from the CRM dashboard.
     */
    @Transactional
    public void processAdminReply(Long conversationId, String adminMessage) {
        Conversation conversation = conversationRepo.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));

        MessageEntry reply = new MessageEntry();
        reply.setConversation(conversation);
        reply.setContent(adminMessage);
        reply.setSenderType("ADMIN");
        reply.setTimestamp(new java.util.Date());
        messageRepo.save(reply);

        conversation.setStatus("REPLIED");
        conversationRepo.save(conversation);

        emailService.sendAsyncEmail(
                conversation.getUserEmail(),
                "Re: " + conversation.getSubject(),
                adminMessage
        );
    }

    /**
     * UPDATED: Added explicitly managed transactional read-state to guarantee
     * Hibernate maps the nested message array collection smoothly for Angular.
     */
    @Transactional(readOnly = true)
    public List<Conversation> getAllConversations() {

        return conversationRepo.findLatestConversationsPerUser();
    }

    @Transactional(readOnly = true)
    public java.util.List<MessageEntry> getMessagesByConversationId(Long conversationId) {
        return messageRepo.findByConversationIdOrderByTimestampAsc(conversationId);
    }
}