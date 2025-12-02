package com.edube.backend.controller;

import com.edube.backend.dto.ChatConversationDto;
import com.edube.backend.dto.ChatMessageDto;
import com.edube.backend.dto.ConversationRequest;
import com.edube.backend.dto.Response;
import com.edube.backend.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @PostMapping("/conversation")
    public ResponseEntity<Response> createConversation(@RequestBody ChatConversationDto chatConversationDto) {
        Response response = chatService.createConversation(chatConversationDto);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @PostMapping("/message/{conversationId}")
    public ResponseEntity<Response> sendMessage(@PathVariable("conversationId") Integer conversationId,
                                                @RequestBody ChatMessageDto chatMessageDto) {
        Response response = chatService.sendMessage(conversationId, chatMessageDto);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @PostMapping("/conversations")
    public ResponseEntity<Response> getConversations(@RequestBody ConversationRequest conversationRequest) {
        // Support both userId and participantId
        Integer id = conversationRequest.getParticipantId() != null 
            ? conversationRequest.getParticipantId() 
            : conversationRequest.getUserId();
        
        if (id == null) {
            Response response = new Response();
            response.setStatusCode(400);
            response.setMessage("Either userId or participantId must be provided");
            return ResponseEntity.status(400).body(response);
        }
        
        Response response = chatService.getConversationsByUserId(id,
                conversationRequest.getPage(),
                conversationRequest.getSize());
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @PostMapping("/messages")
    public ResponseEntity<Response> getMessages(@RequestBody ConversationRequest conversationRequest) {
        Response response = chatService.loadMessagesByConversationId(conversationRequest.getConversationId(),
                conversationRequest.getPage(),
                conversationRequest.getSize());
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
