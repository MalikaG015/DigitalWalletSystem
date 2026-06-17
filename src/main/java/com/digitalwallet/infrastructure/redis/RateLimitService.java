package com.digitalwallet.infrastructure.redis;

import com.digitalwallet.config.RedisProperties;
import java.time.Duration;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RateLimitService {

    private static final String KEY_PREFIX = "rate:limit:";

    private final StringRedisTemplate redisTemplate;
    private final RedisProperties redisProperties;

    public boolean isAllowed(UUID userId) {
        String key = rateLimitKey(userId);
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1L) {
            redisTemplate.expire(key, Duration.ofSeconds(redisProperties.getRateLimitWindowSeconds()));
        }
        return count != null && count <= redisProperties.getRateLimitMaxRequests();
    }

    public long remainingRequests(UUID userId) {
        String key = rateLimitKey(userId);
        String value = redisTemplate.opsForValue().get(key);
        if (value == null) {
            return redisProperties.getRateLimitMaxRequests();
        }
        long used = Long.parseLong(value);
        return Math.max(0, redisProperties.getRateLimitMaxRequests() - used);
    }

    private String rateLimitKey(UUID userId) {
        return KEY_PREFIX + userId;
    }
}
