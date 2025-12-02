package com.edube.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * DTO for {@link com.edube.backend.model.AiChatMessage}
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AiChatMessageDto implements Serializable {
    private Integer id;

    @JsonProperty(value = "aiChatSession")
    private AiChatSessionDto aiChatsession;
    private String userMessage;
    private String aiResponse;
    private String contextData;
    private LocalDateTime createdAt;
}