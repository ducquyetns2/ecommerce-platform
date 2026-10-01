package com.ducquyet.ecommerce_platform.modules.user.service.implement;

import com.ducquyet.ecommerce_platform.modules.user.entity.UserProfile;
import com.ducquyet.ecommerce_platform.modules.user.repository.UserProfileRepository;
import com.ducquyet.ecommerce_platform.modules.user.service.UserProfileProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserProfileService implements UserProfileProvider {
    private final UserProfileRepository userProfileRepository;

    @Override
    public void create(String userId) {
        var userProfile = UserProfile.builder()
                .userId(userId)
                .build();
        userProfileRepository.save(userProfile);
    }
}
