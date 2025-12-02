package com.edube.backend.controller;

import com.edube.backend.dto.ChatMessageDto;
import com.edube.backend.dto.Response;
import com.edube.backend.service.ChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class WebSocketChatController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;

    @MessageMapping("/chat.send-message")
    public void sendMessage(@Payload ChatMessageDto chatMessageDto) {
        try {
            Integer conversationId = chatMessageDto.getConversation().getId();
            Response response = chatService.sendMessage(conversationId, chatMessageDto);

            if (response.getStatusCode() == 201 && response.getChatMessage() != null) {
                // Gửi tin nhắn đến kênh riêng của conversation
                String destination = "/topic/conversation/" + conversationId;
                simpMessagingTemplate.convertAndSend(destination, response);

                log.info("Message sent to conversation {} via WebSocket", conversationId);
            } else {
                log.error("Failed to send message: {}", response.getMessage());
            }
        } catch (Exception e) {
            log.error("Error sending message via WebSocket: {}", e.getMessage(), e);
        }
    }

}
