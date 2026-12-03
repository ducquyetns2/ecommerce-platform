package com.ducquyet.ecommerce_platform.modules.auth.repository;

import com.ducquyet.ecommerce_platform.modules.auth.entity.ResetPasswordChallenge;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.time.Instant;

public interface ResetPasswordChallengeRepository extends JpaRepository<ResetPasswordChallenge, Long> {
    Optional<ResetPasswordChallenge> findByChallengeIdAndTokenHash(String challengeId, String tokenHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from ResetPasswordChallenge r where r.challengeId = :challengeId and r.tokenHash = :tokenHash")
    Optional<ResetPasswordChallenge> findByChallengeIdAndTokenHashForUpdate(@Param("challengeId") String challengeId,
                                                                            @Param("tokenHash") String tokenHash);

    @Modifying(flushAutomatically = true)
    @Query("update ResetPasswordChallenge r set r.revoked = true where r.userId = :userId and r.completed = false and r.revoked = false")
    int revokeOpenByUserId(@Param("userId") String userId);

    @Modifying(flushAutomatically = true)
    @Query(value = """
            WITH expired AS (
                SELECT id FROM reset_password_challenges
                WHERE expires_at <= :cutoff
                ORDER BY expires_at
                LIMIT :batchSize
                FOR UPDATE SKIP LOCKED
            )
            DELETE FROM reset_password_challenges r
            USING expired e
            WHERE r.id = e.id
            """, nativeQuery = true)
    int deleteExpiredBatch(Instant cutoff, int batchSize);
}
