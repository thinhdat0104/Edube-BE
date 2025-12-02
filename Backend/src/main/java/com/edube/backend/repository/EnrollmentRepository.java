package com.edube.backend.repository;

import com.edube.backend.enums.AvailableStatus;
import com.edube.backend.model.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.edube.backend.model.Learner; // <-- Thêm import
import org.springframework.data.domain.Page; // <-- Thêm import
import org.springframework.data.domain.Pageable; // <-- Thêm import

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Integer> {
    /**
     * Find enrollments by learner ID
     */
    List<Enrollment> findByLearnerId(Integer learnerId);

    /**
     * Find enrollments by course ID
     */
    List<Enrollment> findByCourseId(Integer courseId);

    /**
     * Find active enrollment for a learner in a specific course
     */
    /**
     * Find active enrollment for a learner in a specific course
     */
    @Query("SELECT e FROM Enrollment e WHERE e.learner.id = :learnerId AND e.course.id = :courseId AND e.status IN :statuses")
    Optional<Enrollment> findByLearnerIdAndCourseIdAndStatusIn(
            @Param("learnerId") Integer learnerId,
            @Param("courseId") Integer courseId,
            @Param("statuses") List<String> statuses
    );

    @Query("SELECT COUNT(DISTINCT e.learner.id) FROM Enrollment e WHERE e.course.mentor.id = :mentorId AND e.course.status = :status")
    long countDistinctLearnersByMentorAndCourseStatus(@Param("mentorId") Integer mentorId, @Param("status") AvailableStatus status);

    // --- THÊM PHƯƠNG THỨC MỚI ---
    @Query("SELECT DISTINCT e.learner FROM Enrollment e WHERE e.course.mentor.id = :mentorId")
    Page<Learner> findDistinctLearnersByMentorId(@Param("mentorId") Integer mentorId, Pageable pageable);
    // --- KẾT THÚC ---
}
