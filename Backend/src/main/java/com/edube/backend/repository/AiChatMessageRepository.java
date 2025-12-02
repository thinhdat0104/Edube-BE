package com.edube.backend.repository;

import com.edube.backend.model.AiChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiChatMessageRepository extends JpaRepository<AiChatMessage, Integer> {
}