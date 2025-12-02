package com.edube.backend.dto;

import com.edube.backend.enums.AvailableStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * DTO for {@link com.edube.backend.model.CourseReview}
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CourseReviewDto implements Serializable {
    private Integer id;
    private LearnerDto learner;
    private CourseDto course;
    private Integer rating;
    private String reviewText;
    private Integer helpfulCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private AvailableStatus status;
}