package com.atuye_market.atuyemarket.repository;

import com.atuye_market.atuyemarket.model.MessageEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MessageRepository extends JpaRepository<MessageEntry, Long> {

    @Query("SELECT m FROM MessageEntry m WHERE m.conversation.id = :conversationId ORDER BY m.timestamp ASC")
    java.util.List<MessageEntry> findByConversationIdOrderByTimestampAsc(@Param("conversationId") Long conversationId);
}