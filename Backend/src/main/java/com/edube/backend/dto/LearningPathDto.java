package com.edube.backend.dto;

import com.edube.backend.enums.DifficultyLevels;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for {@link com.edube.backend.model.LearningPath}
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LearningPathDto implements Serializable {
    private Integer id;
    private MentorDto mentor;
    private String name;
    private String description;
    private String majorField;
    private String courseSequence;
    private DifficultyLevels difficultyLevel;
    private Boolean isAiSuggested;
    private Boolean isPublic;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<LearnerLearningPathDto> learnerPaths;
}