package com.digitalwallet.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app.redis")
@Getter
@Setter
public class RedisProperties {

    private long walletBalanceTtlSeconds;
    private long sessionTtlSeconds;
    private int rateLimitMaxRequests;
    private long rateLimitWindowSeconds;
}
