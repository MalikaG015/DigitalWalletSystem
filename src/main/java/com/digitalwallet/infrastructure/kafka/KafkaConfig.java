package com.digitalwallet.infrastructure.kafka;

import com.digitalwallet.config.KafkaProperties;
import com.digitalwallet.infrastructure.kafka.event.WalletEvent;
import java.util.HashMap;
import java.util.Map;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.beans.factory.annotation.Value;

@Configuration
@Profile("!test")
public class KafkaConfig {

    @Bean
    public NewTopic walletEventsTopic(KafkaProperties kafkaProperties) {
        return TopicBuilder.name(kafkaProperties.getWalletEventsTopic())
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic walletEventsDltTopic(KafkaProperties kafkaProperties) {
        return TopicBuilder.name(kafkaProperties.getWalletEventsDltTopic())
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public ProducerFactory<String, WalletEvent> walletEventProducerFactory(
            @Value("${spring.kafka.bootstrap-servers}") String bootstrapServers
    ) {
        Map<String, Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        config.put(ProducerConfig.ACKS_CONFIG, "all");
        config.put(ProducerConfig.RETRIES_CONFIG, 3);
        config.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        return new DefaultKafkaProducerFactory<>(config);
    }

    @Bean
    public KafkaTemplate<String, WalletEvent> walletEventKafkaTemplate(
            ProducerFactory<String, WalletEvent> walletEventProducerFactory
    ) {
        return new KafkaTemplate<>(walletEventProducerFactory);
    }
}
