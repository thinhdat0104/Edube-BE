package com.edube.backend.repository;

import com.edube.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByUsernameAndIsActive(String username, boolean isActive);

    User getUserByIdAndIsActive(Integer id, boolean isActive);

    User getUserByUsernameAndEmail(String username, String email);

    Optional<User> findByEmail(String email);

    Optional<User> findByEmailAndIsActiveAndIsGoogleAccount(String email, Boolean isActive, Boolean isGoogleAccount);
}