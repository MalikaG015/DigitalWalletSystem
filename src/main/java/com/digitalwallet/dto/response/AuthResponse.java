package com.digitalwallet.dto.response;

import com.digitalwallet.domain.enums.Role;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthResponse {

    private String accessToken;
    private String tokenType;
    private long expiresInMs;
    private UUID userId;
    private String email;
    private Role role;
}
