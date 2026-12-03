package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.common.error.exceptions.BusinessException;
import com.ducquyet.ecommerce_platform.common.error.exceptions.UserNotFoundException;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.RegisterUserRequest;
import com.ducquyet.ecommerce_platform.modules.auth.entity.UserCredential;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.UserStatus;
import com.ducquyet.ecommerce_platform.modules.auth.error.AuthErrorCode;
import com.ducquyet.ecommerce_platform.modules.auth.error.exceptions.EmailAlreadyExistException;
import com.ducquyet.ecommerce_platform.modules.auth.model.UserAuthenticationState;
import com.ducquyet.ecommerce_platform.modules.auth.repository.UserCredentialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserCredentialService {
    private final UserCredentialRepository userCredentialRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;

    @Transactional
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
    public UserCredential getUserByEmailForUpdate(String email) {
        return userCredentialRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(
                        String.format("user is not found with email: %s", email)
                ));
    }

    public UserCredential getUserByUserId(String userId) {
        return userCredentialRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException("user is not found"));
    }

    public UserCredential getUserByUserIdForUpdate(String userId) {
        return userCredentialRepository.findByUserIdForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException("user is not found"));
    }

    public boolean isActive(String userId) {
        return getAuthenticationState(userId).map(UserAuthenticationState::isActive).orElse(false);
    }

    public Optional<UserAuthenticationState> getAuthenticationState(String userId) {
        return userCredentialRepository.findByUserId(userId)
                .map(user -> new UserAuthenticationState(user.getStatus(), user.getAuthVersion()));
    }

    @Transactional
    public void updatePasswordAndRevokeSessions(String userId, String encodedPassword) {
        var user = getUserByUserIdForUpdate(userId);
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessException(AuthErrorCode.INVALID_USER, "Account is not eligible for this operation");
        }
        user.setPassword(encodedPassword);
        user.invalidateAccessTokens();
        refreshTokenService.revokeAllToken(userId);
    }

    @Transactional
    public void updateEmail(String userId, String newEmail) {
        var user = getUserByUserIdForUpdate(userId);
        if (userCredentialRepository.existsByEmail(newEmail)) {
            throw new EmailAlreadyExistException(newEmail);
        }
        user.setEmail(newEmail);
        try {
            userCredentialRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new EmailAlreadyExistException(newEmail);
        }
    }

    @Transactional
    public void revokeAllSessions(String userId) {
        var user = getUserByUserIdForUpdate(userId);
        user.invalidateAccessTokens();
        refreshTokenService.revokeAllToken(userId);
    }

    @Transactional
    public void updateStatus(String userId, UserStatus status) {
        var user = getUserByUserIdForUpdate(userId);
        user.setStatus(status);
        user.invalidateAccessTokens();
        if (status != UserStatus.ACTIVE) {
            refreshTokenService.revokeAllToken(userId);
        }
    }

    public String getEmailByUserId(String userId) {
        return userCredentialRepository.getEmailByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException("user is not found"));
    }
}
