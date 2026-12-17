package com.inventori.fnb.repository;

import com.inventori.fnb.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByUser_Id(Long userId);
    Optional<PasswordResetToken> findByTokenHash(String tokenHash);
}
