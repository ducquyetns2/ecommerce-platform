package com.ducquyet.ecommerce_platform.modules.auth.repository;

import com.ducquyet.ecommerce_platform.modules.auth.entity.EmailVerificationChallenge;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.time.Instant;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.VerificationChallengeStatus;

@Repository
public interface EmailVerificationChallengeRepository extends JpaRepository<EmailVerificationChallenge, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from EmailVerificationChallenge c where c.challengeId = :challengeId")
    Optional<EmailVerificationChallenge> findByChallengeIdForUpdate(@Param("challengeId") String challengeId);

    Optional<EmailVerificationChallenge> findFirstByUserIdAndStatusOrderByCreatedAtDesc(String userId, VerificationChallengeStatus status);

    @Modifying
    @Query("delete from EmailVerificationChallenge c where c.userId = :userId")
    int deleteAllByUserId(@Param("userId") String userId);

    @Modifying(flushAutomatically = true)
    @Query(value = """
            WITH expired AS (
                SELECT id FROM email_verification_challenges
                WHERE expires_at <= :cutoff
                ORDER BY expires_at
                LIMIT :batchSize
                FOR UPDATE SKIP LOCKED
            )
            DELETE FROM email_verification_challenges c
            USING expired e
            WHERE c.id = e.id
            """, nativeQuery = true)
    int deleteExpiredBatch(Instant cutoff, int batchSize);
}
