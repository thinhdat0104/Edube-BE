package com.edube.backend.repository;

import com.edube.backend.model.User;
import com.edube.backend.model.ValidateEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


/**
 * Projection for {@link com.edube.backend.model.ValidateEntry}
 */
public interface ValidateEntryRepository extends JpaRepository<ValidateEntry, Integer> {

    ValidateEntry findByUserIdAndOtpAndIsUsed(Integer userId, String otp, Boolean isUsed);

    @Query("SELECT v FROM ValidateEntry v  WHERE v.user.username = :username AND v.user.email = :email AND v.isUsed = false" +
            " AND v.expiryDate > CURRENT_TIMESTAMP")
    ValidateEntry getValidateEntry(@Param("username") String username, @Param("email") String email);
}