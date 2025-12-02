package com.edube.backend.repository;

import com.edube.backend.model.AiChatSession;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiChatSessionRepository extends JpaRepository<AiChatSession, Integer> {
}