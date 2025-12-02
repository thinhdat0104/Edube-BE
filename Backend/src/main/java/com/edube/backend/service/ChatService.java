package com.edube.backend.service;

import com.edube.backend.dto.ChatConversationDto;
import com.edube.backend.dto.ChatMessageDto;
import com.edube.backend.dto.Response;
import com.edube.backend.enums.AvailableStatus;
import com.edube.backend.enums.MessageTypes;
import com.edube.backend.mapper.ChatConversationMapper;
import com.edube.backend.model.*;
import com.edube.backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private ChatConversationRepository chatConversationRepository;

    @Autowired
    private LearnerRepository learnerRepository;

    @Autowired
    private MentorRepository mentorRepository;

    @Autowired
    private CourseRepository courseRepository;

    public Response createConversation(ChatConversationDto chatConversationDto) {
        Response response = new Response();
        try {
            Learner learner = learnerRepository.getLearnerById(chatConversationDto.getLearner().getId());
            if (learner == null) {
                throw new NullPointerException("Learner not found");
            }
            Mentor mentor = mentorRepository.getMentorByIdAndStatus(chatConversationDto.getMentor().getId(),
                    AvailableStatus.active);
            if (mentor == null) {
                throw new NullPointerException("Mentor not found");
            }

            Course course = null;
            if (chatConversationDto.getCourse() != null && chatConversationDto.getCourse().getId() != null) {
                course = courseRepository.findByIdAndStatus(chatConversationDto.getCourse().getId(),
                        AvailableStatus.active);
            }
            ChatConversation existingConversation = chatConversationRepository.findByMentorIdAndLearnerId(
                    chatConversationDto.getMentor().getId(),
                    chatConversationDto.getLearner().getId());
            if (existingConversation != null) {
                response.setStatusCode(200);
                response.setMessage("Conversation already exists");
                response.setChatConversation(ChatConversationMapper.toDto(existingConversation));
                return response;
            }
            ChatConversation conversation = new ChatConversation();
            conversation.setLearner(learner);
            conversation.setMentor(mentor);
            if (chatConversationDto.getTitle() != null) conversation.setTitle(chatConversationDto.getTitle());
            if (course != null) conversation.setCourse(course);
            chatConversationRepository.save(conversation);

            // Only create message if chatMessage is provided
            if (chatConversationDto.getChatMessage() != null) {
                ChatMessage message = createMessage(conversation.getId(), chatConversationDto.getChatMessage());
                chatMessageRepository.save(message);
                conversation.setLastMessageAt(message.getCreatedAt());
                chatConversationRepository.save(conversation);
            }
            // Implementation for creating a conversation
            response.setStatusCode(201);
            response.setMessage("Conversation created successfully");
            response.setChatConversation(ChatConversationMapper.toDto(conversation));
        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }

    private ChatMessage createMessage(Integer conversationId, ChatMessageDto chatMessageDto) {
        ChatConversation conversation = chatConversationRepository.getChatConversationByIdAndIsActive(conversationId, true);
        if (conversation == null) {
            throw new NullPointerException("Conversation not found");
        }

        // Check if the sender is either the learner or the mentor in the conversation
        // Support both learner/mentor ID and user ID
        Integer senderId = chatMessageDto.getSenderId();
        boolean isAuthorized = false;
        
        // Check if senderId matches learner or mentor ID
        if (senderId.equals(conversation.getLearner().getId())
                || senderId.equals(conversation.getMentor().getId())) {
            isAuthorized = true;
        }
        
        // Check if senderId matches user ID
        if (!isAuthorized && conversation.getLearner().getUser() != null 
                && conversation.getLearner().getUser().getId() != null
                && senderId.equals(conversation.getLearner().getUser().getId())) {
            isAuthorized = true;
        }
        
        if (!isAuthorized && conversation.getMentor().getUser() != null 
                && conversation.getMentor().getUser().getId() != null
                && senderId.equals(conversation.getMentor().getUser().getId())) {
            isAuthorized = true;
        }
        
        if (!isAuthorized) {
            throw new IllegalArgumentException("Sender is not part of the conversation");
        }

        ChatMessage message = new ChatMessage();
        message.setConversation(conversation);
        message.setSenderId(chatMessageDto.getSenderId());
        message.setMessage(chatMessageDto.getMessage());
        message.setMessageType(MessageTypes.text);
        message.setIsRead(false);

        return message;
    }

    public Response sendMessage(Integer conversationId, ChatMessageDto chatMessageDto) {
        Response response = new Response();
        try {
            ChatMessage message = createMessage(conversationId, chatMessageDto);
            chatMessageRepository.save(message);

            ChatConversation conversation = message.getConversation();
            conversation.setLastMessageAt(message.getCreatedAt());
            chatConversationRepository.save(conversation);

            if (message.getId() > 0) {
                response.setStatusCode(201);
                response.setMessage("Message sent successfully");
                response.setChatMessage(new ChatMessageDto()
                        .setId(message.getId())
                        .setConversation(ChatConversationMapper.toDto(message.getConversation()))
                        .setSenderId(message.getSenderId())
                        .setMessage(message.getMessage())
                        .setMessageType(message.getMessageType())
                        .setIsRead(message.getIsRead())
                        .setCreatedAt(message.getCreatedAt())
                );
            }
        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }

    public Response getConversationsByUserId(Integer userId, Integer page, Integer size) {
        Response response = new Response();
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<ChatConversation> conversations
                    = chatConversationRepository.findChatConversationsByUserId(userId, pageable);
            
            if (conversations == null || conversations.isEmpty()) {
                response.setStatusCode(204);
                response.setMessage("No conversations found");
                return response;
            }

            List<ChatConversationDto> conversationDtos = conversations.getContent().stream()
                    .map(ChatConversationMapper::toDto)
                    .toList();

            response.setStatusCode(200);
            response.setMessage("Conversations retrieved successfully");
            response.setChatConversations(conversationDtos);
        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }

    public Response loadMessagesByConversationId(Integer conversationId, Integer page, Integer size) {
        Response response = new Response();
        try {
            ChatConversation conversation = chatConversationRepository.getChatConversationByIdAndIsActive(conversationId, true);
            if (conversation == null) {
                response.setStatusCode(404);
                response.setMessage("Conversation not found");
                return response;
            }

            Pageable pageable = PageRequest.of(page, size);
            Page<ChatMessage> messages = chatMessageRepository.getChatsByConversationId(conversationId, pageable);
            if (messages == null || messages.isEmpty()) {
                response.setStatusCode(204);
                response.setMessage("No messages found");
                return response;
            }

            List<ChatMessageDto> messageDtos = messages.getContent().stream()
                    .map(message -> new ChatMessageDto()
                            .setId(message.getId())
                            .setSenderId(message.getSenderId())
                            .setMessage(message.getMessage())
                            .setMessageType(message.getMessageType())
                            .setIsRead(message.getIsRead())
                            .setCreatedAt(message.getCreatedAt())
                    )
                    .toList();

            response.setStatusCode(200);
            response.setMessage("Messages retrieved successfully");
            response.setChatMessages(messageDtos);
        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }


}
