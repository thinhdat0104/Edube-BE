package com.edube.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for {@link com.edube.backend.model.AiChatSession}
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AiChatSessionDto implements Serializable {
    private Integer id;
    private LearnerDto learner;
    private CourseDto course;
    private LessonDto lesson;
    private String sessionTitle;
    private LocalDateTime createdAt;
    private LocalDateTime lastActive;
    private List<AiChatMessageDto> messages;
}