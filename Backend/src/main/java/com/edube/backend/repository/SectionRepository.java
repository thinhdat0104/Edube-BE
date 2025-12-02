package com.edube.backend.repository;

import com.edube.backend.model.Section;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SectionRepository extends JpaRepository<Section, Integer> {
    Section getSectionById(int id);

    Section findByCourseIdAndTitle(Integer courseId, String title);

    @Query("SELECT MAX(s.orderIndex) FROM Section s WHERE s.course.id = :courseId")
    Integer findMaxOrderIndexByCourseId(@Param("courseId") Integer courseId);

    List<Section> findByCourseIdOrderByOrderIndexDesc(Integer courseId);
}