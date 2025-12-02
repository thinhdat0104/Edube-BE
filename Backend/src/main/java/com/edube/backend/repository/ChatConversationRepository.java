package com.edube.backend.repository;

import com.edube.backend.model.ChatConversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChatConversationRepository extends JpaRepository<ChatConversation, Integer> {

    ChatConversation findByMentorIdAndLearnerId(Integer mentorId, Integer learnerId);

    ChatConversation getChatConversationByIdAndIsActive(Integer id, Boolean isActive);

    @Query("Select c from ChatConversation c " +
            "where (c.mentor.user.id = :userId or c.learner.user.id = :userId) " +
            "and c.isActive = true order by c.lastMessageAt desc")
    Page<ChatConversation> findChatConversationsByUserId(@Param("userId") Integer userId, Pageable pageable);
}