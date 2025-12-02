package com.edube.backend.controller;

import com.edube.backend.dto.CourseReviewDto;
import com.edube.backend.dto.Response;
import com.edube.backend.enums.AvailableStatus;
import com.edube.backend.service.CourseReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for managing course reviews
 */
@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class CourseReviewController {

    private final CourseReviewService courseReviewService;

    /**
     * Create a new course review
     * Only learners enrolled in the course can create reviews
     * POST /api/reviews
     *
     * @param courseReviewDto The review data to create
     * @return ResponseEntity containing the created review or error message
     */
    @PostMapping
    @PreAuthorize("hasAuthority('LEARNER')")
    public ResponseEntity<Response> createReview(@Valid @RequestBody CourseReviewDto courseReviewDto) {
        Response response = courseReviewService.createReview(courseReviewDto);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Get all course reviews filtered by status
     * GET /api/reviews?status=active
     *
     * @param status Optional status filter (active, inactive, deleted)
     * @return ResponseEntity containing list of reviews
     */
    @GetMapping
    public ResponseEntity<Response> getAllReviews(@RequestParam(required = false) AvailableStatus status) {
        Response response = courseReviewService.getAllReviews(status);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Get all reviews for a specific course
     * GET /api/reviews/course/{courseId}
     *
     * @param courseId The ID of the course
     * @return ResponseEntity containing list of reviews for the course
     */
    @GetMapping("/course/{courseId}")
    public ResponseEntity<Response> getReviewsByCourseId(@PathVariable Integer courseId) {
        Response response = courseReviewService.getReviewsByCourseId(courseId);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Approve a course review (admin only)
     * Sets the review status to active
     * PUT /api/reviews/{reviewId}/approve
     *
     * @param reviewId The ID of the review to approve
     * @return ResponseEntity containing success or error message
     */
    @PutMapping("/{reviewId}/approve")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Response> approveReview(@PathVariable Integer reviewId) {
        Response response = courseReviewService.approveReview(reviewId);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    /**
     * Get average rating for a specific course
     * GET /api/reviews/course/{courseId}/average-rating
     *
     * @param courseId The ID of the course
     * @return ResponseEntity containing average rating and total review count
     */
    @GetMapping("/course/{courseId}/average-rating")
    public ResponseEntity<Response> getAverageRatingByCourseId(@PathVariable Integer courseId) {
        Response response = courseReviewService.getAverageRatingByCourseId(courseId);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}

