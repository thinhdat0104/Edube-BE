package com.edube.backend.dto;

import com.edube.backend.enums.AvailableStatus;
import com.edube.backend.model.Course;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for {@link com.edube.backend.model.Mentor}
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MentorDto implements Serializable {
    private Integer id;
    private UserDto user;
    private String bio;
    private String expertiseAreas;
    private String qualification;
    private BigDecimal rating;
    private Integer totalStudents;
    private AvailableStatus status;
    private LocalDateTime approvedAt;
    private List<Course> courses;
    //    private List<Quiz> quizzes;
    private List<ChatConversationDto> chatConversations;
    private List<LearningPathDto> learningPaths;
//    private List<MentorAnalytic> analytics;
}