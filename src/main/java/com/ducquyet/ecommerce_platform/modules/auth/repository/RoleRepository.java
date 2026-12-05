package com.ducquyet.ecommerce_platform.modules.auth.repository;

import com.ducquyet.ecommerce_platform.modules.auth.entity.Role;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.RoleType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role,Long> {
    Optional<Role> findByType(RoleType role);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Role r where r.type = :roleType")
    Optional<Role> findByTypeForUpdate(@Param("roleType") RoleType roleType);
}
