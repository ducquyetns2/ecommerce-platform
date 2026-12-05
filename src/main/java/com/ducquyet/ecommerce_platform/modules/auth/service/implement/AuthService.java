package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.event_contract.auth.EmailVerificationRequestedEvent;
import com.ducquyet.ecommerce_platform.infrustructure.outbox.service.OutboxWriter;
import com.ducquyet.ecommerce_platform.modules.auth.config.OpaqueProperties;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.LoginRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.RegisterUserRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.response.ChallengeCodeResponse;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.OtpPurpose;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.RoleType;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.UserStatus;
import com.ducquyet.ecommerce_platform.modules.auth.entity.EmailVerificationChallenge;
import com.ducquyet.ecommerce_platform.modules.auth.repository.EmailVerificationChallengeRepository;
import com.ducquyet.ecommerce_platform.modules.auth.error.exceptions.TokenNotValidException;
import com.ducquyet.ecommerce_platform.modules.auth.jwt.JwtService;
import com.ducquyet.ecommerce_platform.modules.auth.model.TokenPair;
import com.ducquyet.ecommerce_platform.modules.auth.model.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;
    private final RoleService roleService;
    private final RefreshTokenService refreshTokenService;
    private final OtpCodeService otpCodeService;
    private final OutboxWriter outboxWriter;
    private final EmailVerificationChallengeRepository verificationChallengeRepository;
    private final UserCredentialService userCredentialService;
    private final OpaqueProperties opaqueProperties;

    @Transactional
    public TokenPair login(LoginRequest loginRequest) {
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.email().value(), loginRequest.password())
        );
        var userPrincipal = (UserPrincipal) authentication.getPrincipal();
        assert userPrincipal != null;
        // Check status after successful password authentication to avoid revealing account state.
        if (userPrincipal.getStatus() != UserStatus.ACTIVE) {
            throw new BadCredentialsException("Invalid credentials");
        }
        SecurityContextHolder.getContext().setAuthentication(authentication);
        var accessToken = jwtService.generateToken(userPrincipal.getUserId(), userPrincipal.getRoles(), userPrincipal.getAuthVersion());
        var refreshToken = refreshTokenService.create(userPrincipal.getUserId());
        return new TokenPair(accessToken, refreshToken);
    }

    @Transactional
    public ChallengeCodeResponse register(RegisterUserRequest registeredRequest) {
        String email = registeredRequest.email().value();
        String userId = userService.create(registeredRequest);
        String challengeId = UUID.randomUUID().toString();
        Instant createdAt = Instant.now();
        verificationChallengeRepository.save(EmailVerificationChallenge.start(
                challengeId,
                userId,
                createdAt,
                createdAt.plus(opaqueProperties.challengeTtlHours(), ChronoUnit.HOURS)
        ));
        // assign role
        roleService.assignDefaultRole(userId, RoleType.USER);
        String code = otpCodeService.create(challengeId, userId, OtpPurpose.VERIFY_EMAIL);
        // Save outbox event
        String eventId= UUID.randomUUID().toString();
        outboxWriter.save(eventId,"AUTH", userId, "auth.email_verification_requested",
                new EmailVerificationRequestedEvent(eventId,userId, email, code));
        return new ChallengeCodeResponse(challengeId);
    }

    @Transactional
    public TokenPair refresh(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new TokenNotValidException("Refresh token is empty");
        }
        var refreshToken = refreshTokenService.getValidToken(rawToken);
        var authState = userCredentialService.getAuthenticationState(refreshToken.getUserId()).orElse(null);
        if (authState == null || !authState.isActive()) {
            refreshTokenService.revokeAllTokenInNewTransaction(refreshToken.getUserId());
            throw new TokenNotValidException("Token is not valid");
        }
        Set<String> authorities = roleService.getAuthorities(refreshToken.getUserId());
        var newAccessToken = jwtService.generateToken(refreshToken.getUserId(), authorities, authState.authVersion());
        var newRefreshToken = refreshTokenService.rotate(refreshToken);
        return new TokenPair(newAccessToken, newRefreshToken);
    }

    @Transactional
    public void logout(String refreshToken) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            refreshTokenService.revokeToken(refreshToken);
        }
    }
    @Transactional
    public void logoutAll(String userId) {
        userCredentialService.revokeAllSessions(userId);
    }
}
