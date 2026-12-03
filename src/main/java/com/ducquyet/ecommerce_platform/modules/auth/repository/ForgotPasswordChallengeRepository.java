package com.ducquyet.ecommerce_platform.modules.auth.repository;

import com.ducquyet.ecommerce_platform.modules.auth.entity.ForgotPasswordChallenge;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.ForgotPasswordStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.time.Instant;

@Repository
public interface ForgotPasswordChallengeRepository extends JpaRepository<ForgotPasswordChallenge, Long> {
    Optional<ForgotPasswordChallenge> findByChallengeId(String challengeId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from ForgotPasswordChallenge c where c.challengeId = :challengeId")
    Optional<ForgotPasswordChallenge> findByChallengeIdForUpdate(@Param("challengeId") String challengeId);

    @Modifying(flushAutomatically = true)
    @Query("update ForgotPasswordChallenge c set c.status = :status where c.userId = :userId and c.status in :statuses")
    int updateStatusForUser(@Param("userId") String userId,
                            @Param("statuses") List<ForgotPasswordStatus> statuses,
                            @Param("status") ForgotPasswordStatus status);

    @Modifying(flushAutomatically = true)
    @Query(value = """
            WITH expired AS (
                SELECT id FROM forgot_password_challenges
                WHERE expires_at <= :cutoff
                ORDER BY expires_at
                LIMIT :batchSize
                FOR UPDATE SKIP LOCKED
            )
            DELETE FROM forgot_password_challenges c
            USING expired e
            WHERE c.id = e.id
            """, nativeQuery = true)
    int deleteExpiredBatch(Instant cutoff, int batchSize);
}
