package com.edube.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * DTO for {@link com.edube.backend.model.LearnerAchievement}
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LearnerAchievementDto implements Serializable {
    private Integer id;
    private LearnerDto learner;
    private CourseDto course;
    private String achievementType;
    private String title;
    private String description;
    private String badgeUrl;
    private LocalDateTime earnedAt;
}