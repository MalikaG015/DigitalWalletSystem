package com.digitalwallet.infrastructure.redis;

import com.digitalwallet.config.RedisProperties;
import com.digitalwallet.domain.entity.Wallet;
import com.digitalwallet.domain.valueobject.Money;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class WalletBalanceCacheService {

    private static final String KEY_PREFIX = "wallet:balance:";

    private final StringRedisTemplate redisTemplate;
    private final RedisProperties redisProperties;

    public Optional<Money> getBalance(UUID walletId) {
        String key = cacheKey(walletId);
        String cached = redisTemplate.opsForValue().get(key);
        if (cached == null) {
            return Optional.empty();
        }

        String[] parts = cached.split(":");
        if (parts.length != 2) {
            invalidate(walletId);
            return Optional.empty();
        }

        return Optional.of(Money.of(new BigDecimal(parts[0]), parts[1]));
    }

    public void cache(Wallet wallet) {
        cacheBalance(wallet.getId(), wallet.getBalance());
    }

    public void cacheBalance(UUID walletId, Money balance) {
        String key = cacheKey(walletId);
        String value = balance.getAmount().toPlainString() + ":" + balance.getCurrency();
        redisTemplate.opsForValue().set(
                key,
                value,
                Duration.ofSeconds(redisProperties.getWalletBalanceTtlSeconds())
        );
        log.debug("Cached balance for wallet {}", walletId);
    }

    public void invalidate(UUID walletId) {
        redisTemplate.delete(cacheKey(walletId));
        log.debug("Invalidated balance cache for wallet {}", walletId);
    }

    public void invalidateAll(UUID... walletIds) {
        for (UUID walletId : walletIds) {
            invalidate(walletId);
        }
    }

    private String cacheKey(UUID walletId) {
        return KEY_PREFIX + walletId;
    }
}
