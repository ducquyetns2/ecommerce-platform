package com.ducquyet.ecommerce_platform.modules.auth.repository;

import com.ducquyet.ecommerce_platform.modules.auth.entity.ChangePasswordInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ChangePasswordInfoRepository extends JpaRepository<ChangePasswordInfo, Long> {

    Optional<ChangePasswordInfo> getByChallengeIdAndUserId(String challengeId, String userId);
}
