package com.edube.backend.repository;

import com.edube.backend.model.LearnerAchievement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LearnerAchievementRepository extends JpaRepository<LearnerAchievement, Integer> {
}