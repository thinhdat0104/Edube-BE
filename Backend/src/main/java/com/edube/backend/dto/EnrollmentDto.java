package com.edube.backend.dto;

import com.edube.backend.enums.EnrollmentStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for {@link com.edube.backend.model.Enrollment}
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EnrollmentDto implements Serializable {
    private Integer id;
    private LearnerDto learner;
    private CourseDto course;
    private BigDecimal amountPaid;
    private LocalDateTime enrollmentDate;
    private EnrollmentStatus status;
    private BigDecimal progressPercentage;
    private LocalDateTime lastAccessed;
    private LocalDateTime completedAt;
//    private List<LessonProgress> lessonProgresses;
}