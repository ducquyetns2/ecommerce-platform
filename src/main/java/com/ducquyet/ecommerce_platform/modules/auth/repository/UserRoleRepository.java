package com.ducquyet.ecommerce_platform.modules.auth.repository;

import com.ducquyet.ecommerce_platform.modules.auth.entity.UserRole;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.RoleType;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Set;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, Long> {
    @Modifying
    @Query("delete from UserRole ur where ur.userId = :userId")
    int deleteAllByUserId(@Param("userId") String userId);
    @Query("""
            SELECT CAST(r.type AS string) FROM UserRole ur
            JOIN ur.role r
            WHERE ur.userId = :userId
            """)
    Set<String> findRoleNamesByUserId(String userId);

    boolean existsByUserIdAndRole_Type(String userId, RoleType roleType);

    @Query("""
            select count(distinct ur.userId) from UserRole ur join UserCredential u on u.userId = ur.userId
            where ur.role.type = :roleType and u.status = :status
            """)
    long countUsersByRoleTypeAndStatus(@Param("roleType") RoleType roleType, UserStatus status);

    @Modifying
    @Query("delete from UserRole ur where ur.userId = :userId and ur.role.type = :roleType")
    int deleteByUserIdAndRole_Type(@Param("userId") String userId, @Param("roleType") RoleType roleType);

    @Query("select ur.userId as userId, ur.role.type as roleType from UserRole ur where ur.userId in :userIds")
    List<UserRoleAssignmentProjection> findAssignmentsByUserIds(@Param("userIds") Collection<String> userIds);
}
