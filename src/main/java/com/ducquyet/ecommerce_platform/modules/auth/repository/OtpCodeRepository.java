package com.ducquyet.ecommerce_platform.modules.auth.repository;

import com.ducquyet.ecommerce_platform.modules.auth.entity.OtpCode;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.OtpPurpose;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Repository
public interface OtpCodeRepository extends JpaRepository<OtpCode, Long> {
    @Modifying
    @Query("delete from OtpCode o where o.userId = :userId")
    int deleteAllByUserId(@Param("userId") String userId);
    @Query("""
            UPDATE OtpCode o
            SET o.used = true
            WHERE o.challengeId = :challengeId
            AND o.userId = :userId
            AND o.hashCode = :hashCode
            AND o.purpose = :purpose
            AND o.used = false
            AND o.revoked = false
            AND o.expiresAt >= :now
            """)
    @Modifying(flushAutomatically = true)
    int consumeValidCode(String challengeId, String userId, String hashCode, OtpPurpose purpose, Instant now);

    @Query("""
                UPDATE OtpCode o
                SET o.revoked = true
                WHERE o.challengeId = :challengeId
                AND o.purpose =:purpose
            """)
    @Modifying(flushAutomatically = true)
    void revokeAllCode(String challengeId, OtpPurpose purpose);

    @Modifying(flushAutomatically = true)
    @Query(value = """
            WITH expired AS (
                SELECT id FROM otp_codes
                WHERE expires_at <= :cutoff
                ORDER BY expires_at
                LIMIT :batchSize
                FOR UPDATE SKIP LOCKED
            )
            DELETE FROM otp_codes o
            USING expired e
            WHERE o.id = e.id
            """, nativeQuery = true)
    int deleteExpiredBatch(Instant cutoff, int batchSize);
}
