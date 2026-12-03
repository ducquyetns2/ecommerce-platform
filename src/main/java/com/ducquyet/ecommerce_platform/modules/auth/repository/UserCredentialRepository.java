package com.ducquyet.ecommerce_platform.modules.auth.repository;

import com.ducquyet.ecommerce_platform.modules.auth.entity.UserCredential;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.UserStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserCredentialRepository extends JpaRepository<UserCredential, Long> {
    Optional<UserCredential> findByEmail(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from UserCredential u where u.userId = :userId")
    Optional<UserCredential> findByEmailForUpdate(String email);

    boolean existsByEmail(String email);

    Optional<UserCredential> findByUserId(String userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from UserCredential u where u.userId = :userId")
    Optional<UserCredential> findByUserIdForUpdate(String userId);

    @Query("select u.status from UserCredential u where u.userId = :userId")
    Optional<UserStatus> findStatusByUserId(String userId);

    @Query("""
                SELECT u.email from UserCredential u
                WHERE u.userId = :userId
            """)
    Optional<String> getEmailByUserId(String userId);
}
