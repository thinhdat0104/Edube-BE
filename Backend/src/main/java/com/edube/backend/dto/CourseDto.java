package com.edube.backend.dto;

import com.edube.backend.enums.AvailableStatus;
import com.edube.backend.enums.DifficultyLevels;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for {@link com.edube.backend.model.Course}
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CourseDto implements Serializable {
    private Integer id;
    private MentorDto mentor;
    private String title;
    private String description;
    private BigDecimal price;
    private String thumbnailUrl;
    private DifficultyLevels level;
    private String category;
    private String tags;
    private AvailableStatus status;
    private Boolean isPremium;
    private Integer totalLessons;
    private Integer durationHours;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<SectionDto> sections;
    private List<EnrollmentDto> enrollments;
    //    private List<Payment> payments;
    private List<ChatConversationDto> chatConversations;
    private List<AiChatSessionDto> aiChatSessions;
    private List<ContentSummaryDto> contentSummaries;
    //    private List<MentorAnalytic> analytics;
    private List<LearnerAchievementDto> achievements;
    private List<CourseReviewDto> reviews;

    private Integer totalStudents;
    private Double courseProgress;

    private Integer totalSections;

    private Double averageRating;
    private Long totalReviews;
}