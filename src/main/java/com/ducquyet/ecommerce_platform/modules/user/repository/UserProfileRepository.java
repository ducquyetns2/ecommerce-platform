package com.ducquyet.ecommerce_platform.modules.user.repository;

import com.ducquyet.ecommerce_platform.modules.user.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Integer> {
    @Modifying
    @Query("delete from UserProfile p where p.userId = :userId")
    int deleteAllByUserId(@Param("userId") String userId);
}
