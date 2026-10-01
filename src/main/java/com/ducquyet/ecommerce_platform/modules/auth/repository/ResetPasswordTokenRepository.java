package com.ducquyet.ecommerce_platform.modules.auth.repository;

import com.ducquyet.ecommerce_platform.modules.auth.entity.ResetPasswordInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ResetPasswordTokenRepository extends JpaRepository<ResetPasswordInfo, Long> {
    Optional<ResetPasswordInfo> findByChallengeIdAndTokenHash(String challengeId, String tokenHash);
}
