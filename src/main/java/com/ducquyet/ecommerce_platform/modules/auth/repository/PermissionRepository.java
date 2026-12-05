package com.ducquyet.ecommerce_platform.modules.auth.repository;

import com.ducquyet.ecommerce_platform.modules.auth.entity.Permission;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.PermissionCode;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface PermissionRepository extends JpaRepository<Permission, Long> {
    Optional<Permission> findByCode(PermissionCode code);

    @Query("select p.code from RolePermission rp join rp.permission p where rp.roleType = :roleType")
    Set<String> findCodesByRoleType(@Param("roleType") RoleType roleType);

    @Query("""
            select distinct p.code from UserRole ur join ur.role r, RolePermission rp join rp.permission p
            where ur.userId = :userId and rp.roleType = r.type
            """)
    Set<String> findCodesByUserId(@Param("userId") String userId);

    @Query("select p from Permission p where p.code in :codes")
    List<Permission> findByCodeIn(@Param("codes") Collection<String> codes);
}
