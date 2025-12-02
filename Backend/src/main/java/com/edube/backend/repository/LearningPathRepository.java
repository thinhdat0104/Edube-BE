package com.edube.backend.repository;

import com.edube.backend.model.LearningPath;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LearningPathRepository extends JpaRepository<LearningPath, Integer> {
}