package com.edube.backend.mapper;

import com.edube.backend.dto.CourseDto;
import com.edube.backend.dto.CourseReviewDto;
import com.edube.backend.dto.LearnerDto;
import com.edube.backend.model.CourseReview;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CourseReviewMapper {

    private final CourseMapper courseMapper;
    /**
     * Convert CourseReview entity to DTO
     *
     * @param review The review entity to convert
     * @return CourseReviewDto containing the review data
     */
    public CourseReviewDto convertToDto(CourseReview review) {
        CourseReviewDto dto = new CourseReviewDto();
        dto.setId(review.getId());

        // Map learner information
        if (review.getLearner() != null) {
            LearnerDto learnerDto = new LearnerDto();
            learnerDto.setId(review.getLearner().getId());
            if (review.getLearner().getUser() != null) {
                // Set minimal user info if needed
            }
            dto.setLearner(learnerDto);
        }

        // Map course information
        if (review.getCourse() != null) {
            CourseDto courseDto = courseMapper.toDto(review.getCourse(), null);
            dto.setCourse(courseDto);
        }

        dto.setRating(review.getRating());
        dto.setReviewText(review.getReviewText());
        dto.setHelpfulCount(review.getHelpfulCount());
        dto.setCreatedAt(review.getCreatedAt());
        dto.setUpdatedAt(review.getUpdatedAt());
        dto.setStatus(review.getStatus());

        return dto;
    }
}
