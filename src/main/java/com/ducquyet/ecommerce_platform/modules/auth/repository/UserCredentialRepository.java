package com.ducquyet.ecommerce_platform.modules.auth.repository;

import com.ducquyet.ecommerce_platform.modules.auth.entity.UserCredential;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.UserStatus;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserCredentialRepository extends JpaRepository<UserCredential, Long> {
    Optional<UserCredential> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<UserCredential> findByUserId(String userId);

    @Transactional
    @Modifying
    @Query("""
                UPDATE UserCredential u
                SET u.status = :status
                WHERE u.userId = :userId
            """)
    void updateStatus(String userId, UserStatus status);

    @Query("""
                SELECT u.email from UserCredential u
                WHERE u.userId = :userId
            """)
    Optional<String> getEmailByUserId(String userId);
}
