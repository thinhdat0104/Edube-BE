package com.edube.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ConversationRequest {
    private Integer userId; // user_id (deprecated, use participantId instead)
    private Integer participantId; // learner_id hoặc mentor_id (không cần user_id)
    private Integer conversationId;
    private Integer page;
    private Integer size;
}
