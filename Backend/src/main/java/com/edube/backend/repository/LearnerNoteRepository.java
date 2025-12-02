package com.edube.backend.repository;

import com.edube.backend.model.LearnerNote;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LearnerNoteRepository extends JpaRepository<LearnerNote, Integer> {
}