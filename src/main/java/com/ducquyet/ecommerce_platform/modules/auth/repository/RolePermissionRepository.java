package com.ducquyet.ecommerce_platform.modules.auth.repository;

import com.ducquyet.ecommerce_platform.modules.auth.entity.RolePermission;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RolePermissionRepository extends JpaRepository<RolePermission, Long> {
    boolean existsByRoleTypeAndPermission_Code(RoleType roleType, String permissionCode);

    @Query("select rp from RolePermission rp join fetch rp.permission order by rp.roleType, rp.permission.code")
    List<RolePermission> findAllWithPermissions();

    @Query("select rp from RolePermission rp join fetch rp.permission where rp.roleType = :roleType")
    List<RolePermission> findAllByRoleType(@Param("roleType") RoleType roleType);
}
