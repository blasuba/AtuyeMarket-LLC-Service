package com.atuye_market.atuyemarket.repository;

import com.atuye_market.atuyemarket.model.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    Optional<Conversation> findByUserEmailAndStatus(String email, String status);

    Optional<Conversation> findFirstByUserEmailOrderByIdDesc(String email);

    @Query("SELECT c FROM Conversation c WHERE c.id IN " +
            "(SELECT MAX(sub.id) FROM Conversation sub GROUP BY sub.userEmail)")
    List<Conversation> findLatestConversationsPerUser();

}