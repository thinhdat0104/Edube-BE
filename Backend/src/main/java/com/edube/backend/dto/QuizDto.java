package com.edube.backend.dto;

import com.edube.backend.model.Lesson;
import com.edube.backend.model.Mentor;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class QuizDto {
    private Integer id;
    private LessonDto lesson;
    private MentorDto mentor;
    private String title;
    private String description;
    private Boolean isAiGenerated;
    private Integer totalQuestions;
    private Integer timeLimitMinutes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<QuestionDto> questions;
}
