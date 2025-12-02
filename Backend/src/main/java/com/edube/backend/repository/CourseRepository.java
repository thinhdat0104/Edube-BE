package com.edube.backend.repository;

import com.edube.backend.enums.AvailableStatus;
import com.edube.backend.model.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Integer> {

    Course findByIdAndStatus(Integer id, AvailableStatus status);

    Page<Course> findByMentorId(Integer mentorId, Pageable pageable);

    Page<Course> findByMentorIdAndStatusOrderByCreatedAtDesc(Integer mentorId, AvailableStatus status, Pageable pageable);

    long countByMentorIdAndStatus(Integer mentorId, AvailableStatus status);
}