package com.digitalwallet.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.digitalwallet.config.JwtProperties;
import com.digitalwallet.domain.entity.User;
import com.digitalwallet.domain.enums.Role;
import com.digitalwallet.domain.valueobject.Email;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    @Mock
    private JwtProperties jwtProperties;

    @InjectMocks
    private JwtService jwtService;

    private User user;

    @BeforeEach
    void setUp() {
        when(jwtProperties.getSecret()).thenReturn("test-secret-key-for-jwt-signing-must-be-long-enough-256bits");
        when(jwtProperties.getExpirationMs()).thenReturn(3600000L);

        user = User.builder()
                .email(Email.of("alice@example.com"))
                .firstName("Alice")
                .lastName("Smith")
                .role(Role.USER)
                .active(true)
                .build();
        user.setId(UUID.randomUUID());
    }

    @Test
    void shouldGenerateAndValidateToken() {
        String token = jwtService.generateToken(user);

        assertThat(token).isNotBlank();
        assertThat(jwtService.extractUserId(token)).isEqualTo(user.getId());
        assertThat(jwtService.extractRole(token)).isEqualTo("USER");
        assertThat(jwtService.isTokenValid(token, user.getId())).isTrue();
    }
}
