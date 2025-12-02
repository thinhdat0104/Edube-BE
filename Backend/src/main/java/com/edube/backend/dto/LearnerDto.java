package com.edube.backend.dto;

import com.edube.backend.enums.AvailableStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for {@link com.edube.backend.model.Learner}
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LearnerDto implements Serializable {
    private Integer id;
    private UserDto user;
    private String majorField;
    private String educationLevel;
    private String learningPreferences;
    private BigDecimal creditBalance;
    private LocalDateTime joinedAt;
    private AvailableStatus status;
    private List<LearnerMembershipDto> memberships;
    private List<EnrollmentDto> enrollments;
    //    private List<Payment> payments;
    private List<CreditTransactionDto> creditTransactions;
    //    private List<LearnerQuizAttempt> quizAttempts;
    private List<ChatConversationDto> chatConversations;
    private List<AiChatSessionDto> aiChatSessions;
    private List<ContentSummaryDto> contentSummaries;
    private List<LearnerNoteDto> notes;
    private List<LearnerLearningPathDto> learningPaths;
    private List<LearnerAchievementDto> achievements;
    private List<CourseReviewDto> reviews;
}