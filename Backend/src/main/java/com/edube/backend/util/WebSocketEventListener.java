package com.edube.backend.util;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WebSocketEventListener {

//    private final SimpMessageSendingOperations messagingTemplate;
//
//    @EventListener
//    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
////        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
////        String username = (String) headerAccessor.getSessionAttributes().get("username");
////        if (username != null) {
////            var chatMessage = ChatMessage.builder()
////                    .type(MessageType.LEAVE)
////                    .sender(username)
////                    .build();
////            messagingTemplate.convertAndSend("/topic/public", chatMessage);
////        }
//    }
}
