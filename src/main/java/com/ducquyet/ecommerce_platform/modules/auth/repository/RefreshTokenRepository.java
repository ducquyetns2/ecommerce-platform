package com.ducquyet.ecommerce_platform.modules.auth.repository;

import com.ducquyet.ecommerce_platform.modules.auth.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByTokenHash(String tokenHash);

    @Modifying(flushAutomatically = true)
    @Query("""
            UPDATE RefreshToken r
            SET r.revoked = true
            WHERE r.id = :id AND r.revoked = false AND r.expiresAt > :now
            """)
    int revokeIfActive(@Param("id") Long id, @Param("now") Instant now);

    @Modifying(flushAutomatically = true)
    @Query("""
            UPDATE RefreshToken r
            SET r.revoked = true
            WHERE r.tokenHash = :tokenHash AND r.revoked = false
            """)
    int revokeByTokenHash(@Param("tokenHash") String tokenHash);

    @Modifying(flushAutomatically = true)
    @Query("""
            UPDATE RefreshToken r
            SET r.revoked = true
            WHERE r.userId = :userId
            """)
    void revokeAllToken(String userId);

    @Modifying(flushAutomatically = true)
    @Query(value = """
        WITH expired AS (
            SELECT id
            FROM refresh_tokens
            WHERE expiry_date <= :cutoff OR revoked = true
            LIMIT :batchSize
            FOR UPDATE SKIP LOCKED
        )
        DELETE FROM refresh_tokens
        USING expired
        WHERE refresh_tokens.id = expired.id
        """, nativeQuery = true)
    int deleteExpiredOrRevokedBatch(int batchSize,int retentionDays,Instant cutoff);
}
