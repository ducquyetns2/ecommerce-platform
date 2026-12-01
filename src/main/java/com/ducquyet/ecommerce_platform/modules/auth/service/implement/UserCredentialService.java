package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.common.error.exceptions.UserNotFoundException;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.RegisterUserRequest;
import com.ducquyet.ecommerce_platform.modules.auth.entity.UserCredential;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.UserStatus;
import com.ducquyet.ecommerce_platform.modules.auth.error.exceptions.EmailAlreadyExistException;
import com.ducquyet.ecommerce_platform.modules.auth.repository.UserCredentialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserCredentialService {
    private final UserCredentialRepository userCredentialRepository;
    private final PasswordEncoder passwordEncoder;

    public void create(String userId, RegisterUserRequest request) {
        String email = request.email().value();
        if (existsByEmail(email)) {
            throw new EmailAlreadyExistException(email);
        }
        UserCredential user = UserCredential.builder()
                .userId(userId)
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .status(UserStatus.PENDING)
                .build();
        userCredentialRepository.save(user);
    }

    public boolean existsByEmail(String email) {
        return userCredentialRepository.existsByEmail(email);
    }

    public UserCredential getUserByEmail(String email) {
        return userCredentialRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(
                        String.format("user is not found with email: %s", email)
                ));
    }

    public UserCredential getUserByUserId(String userId) {
        return userCredentialRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException("user is not found"));
    }

    public String getEmailByUserId(String userId) {
        return userCredentialRepository.getEmailByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException("user is not found"));
    }
}
