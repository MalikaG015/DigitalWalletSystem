package com.digitalwallet.infrastructure.redis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.digitalwallet.config.RedisProperties;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RateLimitServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @Mock
    private RedisProperties redisProperties;

    @InjectMocks
    private RateLimitService rateLimitService;

    private final UUID userId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        when(redisProperties.getRateLimitMaxRequests()).thenReturn(3);
        when(redisProperties.getRateLimitWindowSeconds()).thenReturn(60L);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    void shouldAllowRequestsWithinLimit() {
        when(valueOperations.increment(anyString())).thenReturn(1L, 2L, 3L);

        assertThat(rateLimitService.isAllowed(userId)).isTrue();
        assertThat(rateLimitService.isAllowed(userId)).isTrue();
        assertThat(rateLimitService.isAllowed(userId)).isTrue();

        verify(redisTemplate).expire(eq("rate:limit:" + userId), eq(Duration.ofSeconds(60)));
    }

    @Test
    void shouldRejectRequestsAboveLimit() {
        when(valueOperations.increment(anyString())).thenReturn(4L);

        assertThat(rateLimitService.isAllowed(userId)).isFalse();
    }
}
