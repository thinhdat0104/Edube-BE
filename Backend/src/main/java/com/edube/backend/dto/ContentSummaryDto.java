package com.edube.backend.dto;

import com.edube.backend.enums.SummaryTypes;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * DTO for {@link com.edube.backend.model.ContentSummary}
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ContentSummaryDto implements Serializable {
    private Integer id;
    private LearnerDto learner;
    private CourseDto course;
    private LessonDto lesson;
    private String summaryContent;
    private SummaryTypes summaryType;
    private Boolean isAiGenerated;
    private Integer wordCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}