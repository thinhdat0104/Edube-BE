package com.edube.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for {@link com.edube.backend.model.ChatConversation}
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChatConversationDto implements Serializable {
    private Integer id;
    private LearnerDto learner;
    private MentorDto mentor;
    private CourseDto course;
    private String title;
    private LocalDateTime createdAt;
    private LocalDateTime lastMessageAt;
    private Boolean isActive;
    private ChatMessageDto chatMessage;
    private List<ChatMessageDto> messages;
}