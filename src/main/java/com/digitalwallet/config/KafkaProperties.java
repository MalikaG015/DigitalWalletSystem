package com.digitalwallet.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app.kafka")
@Getter
@Setter
public class KafkaProperties {

    private String walletEventsTopic;
    private String walletEventsDltTopic;
    private int retryAttempts;
    private long retryBackoffMs;
}
