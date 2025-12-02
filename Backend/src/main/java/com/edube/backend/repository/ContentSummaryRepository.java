package com.edube.backend.repository;

import com.edube.backend.model.ContentSummary;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContentSummaryRepository extends JpaRepository<ContentSummary, Integer> {
}