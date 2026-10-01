package com.ducquyet.ecommerce_platform.modules.user.repository;

import com.ducquyet.ecommerce_platform.modules.user.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Integer> {
}
