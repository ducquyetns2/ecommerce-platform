package com.ducquyet.ecommerce_platform.modules.auth.repository;

import com.ducquyet.ecommerce_platform.modules.auth.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Set;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, Long> {
    @Query("""
            SELECT CAST(r.type AS string) FROM UserRole ur
            JOIN ur.role r
            WHERE ur.userId = :userId
            """)
    Set<String> findRoleNamesByUserId(String userId);
}
