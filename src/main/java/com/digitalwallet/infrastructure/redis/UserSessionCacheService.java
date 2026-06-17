package com.digitalwallet.infrastructure.redis;

import com.digitalwallet.config.RedisProperties;
import com.digitalwallet.domain.enums.Role;
import java.time.Duration;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserSessionCacheService {

    private static final String KEY_PREFIX = "session:";

    private final StringRedisTemplate redisTemplate;
    private final RedisProperties redisProperties;

    public void storeSession(UUID userId, String token, Role role) {
        String key = sessionKey(userId);
        String value = token + ":" + role.name();
        redisTemplate.opsForValue().set(
                key,
                value,
                Duration.ofSeconds(redisProperties.getSessionTtlSeconds())
        );
    }

    public boolean isSessionValid(UUID userId, String token) {
        String cached = redisTemplate.opsForValue().get(sessionKey(userId));
        if (cached == null) {
            return false;
        }
        return cached.startsWith(token + ":");
    }

    public void invalidateSession(UUID userId) {
        redisTemplate.delete(sessionKey(userId));
    }

    private String sessionKey(UUID userId) {
        return KEY_PREFIX + userId;
    }
}
