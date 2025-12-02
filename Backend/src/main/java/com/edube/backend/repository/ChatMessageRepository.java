package com.edube.backend.repository;

import com.edube.backend.model.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Integer> {


    @Query("Select m from ChatMessage m " +
            "where m.conversation.id = :conversationId " +
            "order by m.createdAt desc")
    Page<ChatMessage> getChatsByConversationId(@Param("conversationId") Integer conversationId, Pageable pageable);
}