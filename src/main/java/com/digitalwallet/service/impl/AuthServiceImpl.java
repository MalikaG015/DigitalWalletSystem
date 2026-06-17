package com.digitalwallet.service.impl;

import com.digitalwallet.config.JwtProperties;
import com.digitalwallet.domain.entity.User;
import com.digitalwallet.domain.valueobject.Email;
import com.digitalwallet.dto.request.LoginRequest;
import com.digitalwallet.dto.response.AuthResponse;
import com.digitalwallet.exception.AuthenticationFailedException;
import com.digitalwallet.infrastructure.redis.UserSessionCacheService;
import com.digitalwallet.repository.UserRepository;
import com.digitalwallet.security.JwtService;
import com.digitalwallet.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final UserSessionCacheService sessionCacheService;

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(Email.of(request.getEmail()))
                .orElseThrow(() -> new AuthenticationFailedException("Invalid email or password"));

        if (user.getPasswordHash() == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new AuthenticationFailedException("Invalid email or password");
        }

        if (!user.isActive()) {
            throw new AuthenticationFailedException("User account is inactive");
        }

        String token = jwtService.generateToken(user);
        sessionCacheService.storeSession(user.getId(), token, user.getRole());

        return AuthResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresInMs(jwtProperties.getExpirationMs())
                .userId(user.getId())
                .email(user.getEmail().getValue())
                .role(user.getRole())
                .build();
    }
}
