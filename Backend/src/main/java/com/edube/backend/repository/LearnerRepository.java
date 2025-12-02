package com.edube.backend.repository;

import com.edube.backend.model.Learner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.Optional;

public interface LearnerRepository extends JpaRepository<Learner, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Learner l where l.id = :id")
    Optional<Learner> findByIdForUpdate(@Param("id") Integer id);

    Learner getLearnerById(Integer id);

    Learner getLearnerByUserId(Integer userId);

    // --- THÊM ĐOẠN NÀY ---
    Optional<Learner> findByUser_Username(String username);
    // --- KẾT THÚC ---
}