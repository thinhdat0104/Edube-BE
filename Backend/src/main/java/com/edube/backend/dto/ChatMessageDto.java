package com.edube.backend.dto;

import com.edube.backend.enums.MessageTypes;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * DTO for {@link com.edube.backend.model.ChatMessage}
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChatMessageDto implements Serializable {
    private Integer id;
    private ChatConversationDto conversation;
    private Integer senderId;
    private String message;
    private MessageTypes messageType;
    private String fileUrl;
    private Boolean isRead;
    private LocalDateTime createdAt;
}