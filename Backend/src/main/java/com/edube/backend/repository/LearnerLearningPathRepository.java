package com.edube.backend.repository;

import com.edube.backend.model.LearnerLearningPath;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LearnerLearningPathRepository extends JpaRepository<LearnerLearningPath, Integer> {
}