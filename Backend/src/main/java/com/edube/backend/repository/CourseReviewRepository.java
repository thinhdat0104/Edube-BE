package com.edube.backend.repository;

import com.edube.backend.enums.AvailableStatus;
import com.edube.backend.model.CourseReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CourseReviewRepository extends JpaRepository<CourseReview, Integer> {
    /**
     * Find all reviews by course ID
     */
    List<CourseReview> findByCourseId(Integer courseId);

    /**
     * Find all reviews by status
     */
    List<CourseReview> findByStatus(AvailableStatus status);

    /**
     * Find all reviews by course ID and status
     */
    List<CourseReview> findByCourseIdAndStatus(Integer courseId, AvailableStatus status);

    /**
     * Calculate average rating for a course from active reviews only
     *
     * @param courseId The ID of the course
     * @return Average rating as Double, or null if no active reviews exist
     */
    @Query("SELECT AVG(cr.rating) FROM CourseReview cr WHERE cr.course.id = :courseId AND cr.status = :status AND cr.rating IS NOT NULL")
    Double calculateAverageRatingByCourseIdAndStatus(@Param("courseId") Integer courseId, @Param("status") AvailableStatus status);

    /**
     * Count total number of active reviews for a course
     *
     * @param courseId The ID of the course
     * @return Count of active reviews
     */
    @Query("SELECT COUNT(cr) FROM CourseReview cr WHERE cr.course.id = :courseId AND cr.status = :status")
    Long countByCourseIdAndStatus(@Param("courseId") Integer courseId, @Param("status") AvailableStatus status);
}