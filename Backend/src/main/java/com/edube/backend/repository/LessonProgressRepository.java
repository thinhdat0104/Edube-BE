package com.edube.backend.repository;

import com.edube.backend.model.LessonProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;


public interface LessonProgressRepository extends JpaRepository<LessonProgress, Integer> {
    List<LessonProgress> findByEnrollmentId(Integer enrollmentId);

    List<LessonProgress> findByLessonId(Integer lessonId);

    Optional<LessonProgress> findByEnrollmentIdAndLessonId(Integer enrollmentId, Integer lessonId);

    @Query("SELECT AVG(lp.completionPercentage) FROM LessonProgress lp WHERE lp.enrollment.id = :enrollmentId")
    Double getAverageCompletionByEnrollmentId(@Param("enrollmentId") Integer enrollmentId);
}
