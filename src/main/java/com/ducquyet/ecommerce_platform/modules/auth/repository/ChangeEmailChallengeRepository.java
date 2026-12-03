package com.ducquyet.ecommerce_platform.modules.auth.repository;

import com.ducquyet.ecommerce_platform.modules.auth.entity.ChangeEmailChallenge;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.ChangeEmailStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.time.Instant;

@Repository
public interface ChangeEmailChallengeRepository extends JpaRepository<ChangeEmailChallenge, Long> {
    @Query("""
                SELECT c from ChangeEmailChallenge c
                WHERE c.challengeId = :challengeId
                AND c.userId= :userId
                AND c.status= :status
            """)
    Optional<ChangeEmailChallenge> searchEmailInfo(String challengeId, String userId, ChangeEmailStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT c FROM ChangeEmailChallenge c
            WHERE c.challengeId = :challengeId AND c.userId = :userId AND c.status = :status
            """)
    Optional<ChangeEmailChallenge> searchEmailInfoForUpdate(String challengeId, String userId, ChangeEmailStatus status);

    @Modifying(flushAutomatically = true)
    @Query("""
            UPDATE ChangeEmailChallenge c SET c.status = com.ducquyet.ecommerce_platform.modules.auth.enumeration.ChangeEmailStatus.REVOKED
            WHERE c.userId = :userId AND c.status IN :statuses
            """)
    int revokeOpenRequests(String userId, List<ChangeEmailStatus> statuses);

    @Modifying(flushAutomatically = true)
    @Query(value = """
            WITH expired AS (
                SELECT id FROM change_email_challenges
                WHERE expires_at <= :cutoff
                ORDER BY expires_at
                LIMIT :batchSize
                FOR UPDATE SKIP LOCKED
            )
            DELETE FROM change_email_challenges c
            USING expired e
            WHERE c.id = e.id
            """, nativeQuery = true)
    int deleteExpiredBatch(Instant cutoff, int batchSize);
}
