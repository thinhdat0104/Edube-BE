package com.edube.backend.repository;

import com.edube.backend.model.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LessonRepository extends JpaRepository<Lesson, Integer> {
    Optional<Lesson> findById(int id);

    Lesson getLessonById(int id);

    List<Lesson> findBySectionIdOrderByOrderIndexDesc(Integer sectionId);

    @Query("SELECT MAX(l.orderIndex) FROM Lesson l WHERE l.section.id = :sectionId")
    Integer findMaxOrderIndexBySectionId(@Param("sectionId") Integer sectionId);

    boolean existsByTitleAndSectionId(String title, Integer sectionId);
}
