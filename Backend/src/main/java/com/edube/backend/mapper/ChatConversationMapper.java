package com.edube.backend.mapper;

import com.edube.backend.dto.ChatConversationDto;
import com.edube.backend.dto.CourseDto;
import com.edube.backend.dto.LearnerDto;
import com.edube.backend.dto.MentorDto;
import com.edube.backend.model.ChatConversation;
import org.springframework.stereotype.Component;

@Component
public class ChatConversationMapper {

    public static ChatConversationDto toDto(ChatConversation chatConversation) {
        if (chatConversation == null) return null;

        ChatConversationDto dto = new ChatConversationDto();
        if (chatConversation.getLearner() != null) dto.setLearner(
                new LearnerDto().setId(chatConversation.getLearner().getId())
        );
        if (chatConversation.getMentor() != null) dto.setMentor(
                new MentorDto().setId(chatConversation.getMentor().getId())
        );
        if (chatConversation.getCourse() != null) dto.setCourse(
                new CourseDto().setId(chatConversation.getCourse().getId())
        );
        dto.setTitle(chatConversation.getTitle());
        dto.setId(chatConversation.getId());
        dto.setCreatedAt(chatConversation.getCreatedAt());
        return dto;
    }

    public static ChatConversation toEntity(ChatConversationDto dto) {
        if (dto == null) return null;

        ChatConversation chatConversation = new ChatConversation();
        chatConversation = updateEntityFromDto(dto, chatConversation);
        return chatConversation;
    }

    public static ChatConversation updateEntityFromDto(ChatConversationDto dto, ChatConversation chatConversation) {
        if (dto == null || chatConversation == null) return null;

        if (dto.getTitle() != null) chatConversation.setTitle(dto.getTitle());
        if (dto.getLastMessageAt() != null) chatConversation.setLastMessageAt(dto.getLastMessageAt());
        return chatConversation;
    }
}
