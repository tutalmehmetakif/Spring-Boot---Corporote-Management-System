package com.appointment.repository;

import com.appointment.model.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PasswordResetTokenRepository
        extends JpaRepository<PasswordResetToken, Integer> {
    PasswordResetToken findByToken(String token);
    void deleteByEmail(String email);
}