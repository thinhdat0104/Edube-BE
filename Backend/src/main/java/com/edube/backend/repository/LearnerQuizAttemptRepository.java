package com.edube.backend.repository;

import com.edube.backend.model.LearnerQuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LearnerQuizAttemptRepository extends JpaRepository<LearnerQuizAttempt, Integer> {
}