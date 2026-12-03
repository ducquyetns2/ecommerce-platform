package com.ducquyet.ecommerce_platform.modules.auth.repository;

import com.ducquyet.ecommerce_platform.modules.auth.entity.ChangePasswordChallenge;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface ChangePasswordChallengeRepository extends JpaRepository<ChangePasswordChallenge, Long> {

    Optional<ChangePasswordChallenge> getByChallengeIdAndUserId(String challengeId, String userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from ChangePasswordChallenge c where c.challengeId = :challengeId and c.userId = :userId")
    Optional<ChangePasswordChallenge> getByChallengeIdAndUserIdForUpdate(String challengeId, String userId);

    @Modifying(flushAutomatically = true)
    @Query("update ChangePasswordChallenge c set c.revoked = true where c.userId = :userId and c.completed = false and c.revoked = false")
    int revokeOpenRequests(String userId);

    @Modifying(flushAutomatically = true)
    @Query(value = """
            WITH expired AS (
                SELECT id FROM change_password_challenges
                WHERE expires_at <= :cutoff
                ORDER BY expires_at
                LIMIT :batchSize
                FOR UPDATE SKIP LOCKED
            )
            DELETE FROM change_password_challenges c
            USING expired e
            WHERE c.id = e.id
            """, nativeQuery = true)
    int deleteExpiredBatch(Instant cutoff, int batchSize);
}
