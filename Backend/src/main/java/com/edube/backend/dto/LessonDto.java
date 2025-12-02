package com.edube.backend.dto;

import com.edube.backend.enums.LessonTypes;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for {@link com.edube.backend.model.Lesson}
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LessonDto implements Serializable {
    private Integer id;
    private SectionDto section;
    private String title;
    private String description;
    private LessonTypes contentType;
    private String contentUrl;
    private String contentText;
    private Integer orderIndex;
    private Integer durationMinutes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    //    private List<LessonProgress> lessonProgresses;
//    private List<Quiz> quizzes;
    private List<AiChatSessionDto> aiChatSessions;
    private List<ContentSummaryDto> contentSummaries;
    private List<LearnerNoteDto> notes;
}