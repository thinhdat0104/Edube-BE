package com.edube.backend.dto;

import com.edube.backend.enums.LearningPathStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for {@link com.edube.backend.model.LearnerLearningPath}
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LearnerLearningPathDto implements Serializable {
    private Integer id;
    private LearnerDto learner;
    private LearningPathDto path;
    private BigDecimal progressPercentage;
    private LocalDateTime startedAt;
    private LocalDateTime lastAccessed;
    private LocalDateTime completedAt;
    private LearningPathStatus status;
}