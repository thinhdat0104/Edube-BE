package com.edube.backend.repository;

import com.edube.backend.model.LearnerMembership;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LearnerMembershipRepository extends JpaRepository<LearnerMembership, Integer> {
}