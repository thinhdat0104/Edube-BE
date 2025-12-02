package com.edube.backend.repository;

import com.edube.backend.model.Payment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Integer> {
    @EntityGraph(attributePaths = {"learner", "course"})
    Optional<Payment> findByExternalReference(String externalReference);

    //--- START: THÊM PHẦN CODE MỚI ---
    @EntityGraph(attributePaths = {"learner", "course"})
    Optional<Payment> findWithLearnerAndCourseById(Integer id);
    //--- END: THÊM PHẦN CODE MỚI ---
}