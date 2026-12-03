package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.modules.auth.dto.request.RegisterUserRequest;
import com.ducquyet.ecommerce_platform.modules.user.service.UserProfileProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserCredentialService userCredentialService;
    private final UserProfileProvider userProfileProvider;

    @Transactional
    String create(RegisterUserRequest request) {
        String userId= UUID.randomUUID().toString();
        userCredentialService.create(userId, request);
        userProfileProvider.create(userId);
        return userId;
    }
}
