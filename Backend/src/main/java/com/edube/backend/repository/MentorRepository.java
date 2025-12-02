package com.edube.backend.repository;

import com.edube.backend.enums.AvailableStatus;
import com.edube.backend.model.Mentor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MentorRepository extends JpaRepository<Mentor, Integer> {
    Mentor getMentorByIdAndStatus(Integer id, AvailableStatus status);

    Mentor getMentorByUserId(Integer userId);
}