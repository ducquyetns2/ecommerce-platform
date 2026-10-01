package com.ducquyet.ecommerce_platform.modules.auth.repository;

import com.ducquyet.ecommerce_platform.modules.auth.entity.ChangeEmailInfo;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.ChangeEmailStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ChangeEmailInfoRepository extends JpaRepository<ChangeEmailInfo, Long> {
    @Query("""
                SELECT c from ChangeEmailInfo c
                WHERE c.challengeId = :challengeId
                AND c.userId= :userId
                AND c.status= :status
            """)
    Optional<ChangeEmailInfo> searchEmailInfo(String challengeId, String userId, ChangeEmailStatus status);
}
