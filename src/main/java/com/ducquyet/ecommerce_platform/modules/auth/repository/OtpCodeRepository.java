package com.ducquyet.ecommerce_platform.modules.auth.repository;

import com.ducquyet.ecommerce_platform.modules.auth.entity.OtpCode;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.OtpPurpose;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OtpCodeRepository extends JpaRepository<OtpCode, Long> {
    @Query("""
                    SELECT o FROM OtpCode o
                    WHERE o.challengeId = :challengeId AND o.hashCode = :hashCode
                    AND o.purpose = :purpose
            """)
    Optional<OtpCode> searchOtpCode(String challengeId, String hashCode, OtpPurpose purpose);
    Optional<OtpCode> findFirstByChallengeIdAndPurpose(String challengeId, OtpPurpose purpose);

    @Query("""
                UPDATE OtpCode o
                SET o.revoked = true
                WHERE o.challengeId = :challengeId
                AND o.purpose =:purpose
            """)
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    void revokeAllCode(String challengeId, OtpPurpose purpose);
}
