package com.edube.backend.service;

import com.edube.backend.dto.CourseDto;
import com.edube.backend.dto.CourseReviewDto;
import com.edube.backend.dto.LearnerDto;
import com.edube.backend.dto.Response;
import com.edube.backend.enums.AvailableStatus;
import com.edube.backend.exception.ResourceNotFoundException;
import com.edube.backend.mapper.CourseMapper;
import com.edube.backend.mapper.CourseReviewMapper;
import com.edube.backend.model.Course;
import com.edube.backend.model.CourseReview;
import com.edube.backend.model.Enrollment;
import com.edube.backend.model.Learner;
import com.edube.backend.repository.CourseRepository;
import com.edube.backend.repository.CourseReviewRepository;
import com.edube.backend.repository.EnrollmentRepository;
import com.edube.backend.repository.LearnerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for managing course reviews
 */
@Service
@RequiredArgsConstructor
@Transactional
public class CourseReviewService {

    private final CourseReviewRepository courseReviewRepository;
    private final LearnerRepository learnerRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseReviewMapper courseReviewMapper;

    /**
     * Create a new course review by a learner
     * Validates that the learner is enrolled in the course before allowing review creation
     * New reviews are always set to inactive status
     *
     * @param courseReviewDto The review data to create
     * @return Response containing the created review or error message
     */
    @Transactional
    public Response createReview(CourseReviewDto courseReviewDto) {
        Response response = new Response();
        try {
            // Get the current authenticated learner
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            Learner learner = learnerRepository.findByUser_Username(username)
                    .orElseThrow(() -> new ResourceNotFoundException("Learner not found for username: " + username));

            // Validate course exists
            Integer courseId = courseReviewDto.getCourse().getId();
            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

            // Check if learner is enrolled in the course
            Optional<Enrollment> enrollment = enrollmentRepository.findByLearnerIdAndCourseIdAndStatusIn(
                    learner.getId(),
                    courseId,
                    Collections.singletonList("active")
            );

            if (enrollment.isEmpty()) {
                response.setStatusCode(400);
                response.setMessage("Cannot create review: Learner is not enrolled in this course");
                return response;
            }

            // Create new review
            CourseReview review = new CourseReview();
            review.setLearner(learner);
            review.setCourse(course);
            review.setRating(courseReviewDto.getRating());
            review.setReviewText(courseReviewDto.getReviewText());
            review.setHelpfulCount(0); // Initialize helpful count to 0
            review.setStatus(AvailableStatus.inactive); // Always set new reviews to inactive

            CourseReview savedReview = courseReviewRepository.save(review);
            CourseReviewDto savedReviewDto = courseReviewMapper.convertToDto(savedReview);

            response.setStatusCode(201);
            response.setMessage("Review created successfully");
            response.setData(savedReviewDto);
        } catch (ResourceNotFoundException e) {
            response.setStatusCode(404);
            response.setMessage(e.getMessage());
        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }

    /**
     * Get all course reviews filtered by status
     *
     * @param status The status to filter by (optional, if null returns all)
     * @return Response containing list of reviews
     */
    @Transactional(readOnly = true)
    public Response getAllReviews(AvailableStatus status) {
        Response response = new Response();
        try {
            List<CourseReview> reviews;
            if (status != null) {
                reviews = courseReviewRepository.findByStatus(status);
            } else {
                reviews = courseReviewRepository.findAll();
            }

            List<CourseReviewDto> reviewDtos = reviews.stream()
                    .map(courseReviewMapper::convertToDto)
                    .collect(Collectors.toList());

            response.setStatusCode(200);
            response.setMessage("Reviews retrieved successfully");
            response.setData(reviewDtos);
        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }

    /**
     * Get all reviews for a specific course
     *
     * @param courseId The ID of the course
     * @return Response containing list of reviews for the course
     */
    @Transactional(readOnly = true)
    public Response getReviewsByCourseId(Integer courseId) {
        Response response = new Response();
        try {
            // Validate course exists
            if (!courseRepository.existsById(courseId)) {
                throw new ResourceNotFoundException("Course not found with id: " + courseId);
            }

            List<CourseReview> reviews = courseReviewRepository.findByCourseId(courseId);
            List<CourseReviewDto> reviewDtos = reviews.stream()
                    .map(courseReviewMapper::convertToDto)
                    .collect(Collectors.toList());

            response.setStatusCode(200);
            response.setMessage("Reviews retrieved successfully");
            response.setData(reviewDtos);
        } catch (ResourceNotFoundException e) {
            response.setStatusCode(404);
            response.setMessage(e.getMessage());
        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }

    /**
     * Approve a course review (admin only)
     * Sets the review status to active
     *
     * @param reviewId The ID of the review to approve
     * @return Response containing success or error message
     */
    @Transactional
    public Response approveReview(Integer reviewId) {
        Response response = new Response();
        try {
            CourseReview review = courseReviewRepository.findById(reviewId)
                    .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + reviewId));

            if (review.getStatus() == AvailableStatus.active) {
                response.setStatusCode(400);
                response.setMessage("Review is already approved");
                return response;
            }

            if (review.getStatus() == AvailableStatus.deleted) {
                response.setStatusCode(400);
                response.setMessage("Cannot approve a deleted review");
                return response;
            }

            review.setStatus(AvailableStatus.active);
            CourseReview updatedReview = courseReviewRepository.save(review);
            CourseReviewDto reviewDto = courseReviewMapper.convertToDto(updatedReview);

            response.setStatusCode(200);
            response.setMessage("Review approved successfully");
            response.setData(reviewDto);
        } catch (ResourceNotFoundException e) {
            response.setStatusCode(404);
            response.setMessage(e.getMessage());
        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }

    /**
     * Get average rating for a course from active reviews only
     *
     * @param courseId The ID of the course
     * @return Response containing average rating and total review count
     */
    @Transactional(readOnly = true)
    public Response getAverageRatingByCourseId(Integer courseId) {
        Response response = new Response();
        try {
            // Validate course exists
            if (!courseRepository.existsById(courseId)) {
                throw new ResourceNotFoundException("Course not found with id: " + courseId);
            }

            // Calculate average rating from active reviews
            Double averageRating = courseReviewRepository.calculateAverageRatingByCourseIdAndStatus(
                    courseId,
                    AvailableStatus.active
            );

            // Count total active reviews
            Long totalReviews = courseReviewRepository.countByCourseIdAndStatus(
                    courseId,
                    AvailableStatus.active
            );

            // Round average rating to 2 decimal places if not null
            if (averageRating != null) {
                java.math.BigDecimal bd = new java.math.BigDecimal(averageRating);
                bd = bd.setScale(2, java.math.RoundingMode.HALF_UP);
                averageRating = bd.doubleValue();
            } else {
                averageRating = 0.0;
            }

            // Create response data
            CourseDto course = new CourseDto();
            course.setTotalReviews(totalReviews != null ? totalReviews : 0L);
            course.setAverageRating(averageRating);

            response.setStatusCode(200);
            response.setMessage("Average rating retrieved successfully");
            response.setCourse(course);
        } catch (ResourceNotFoundException e) {
            response.setStatusCode(404);
            response.setMessage(e.getMessage());
        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }

}

