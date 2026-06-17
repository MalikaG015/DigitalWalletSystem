package com.digitalwallet.infrastructure.kafka;

import com.digitalwallet.config.KafkaProperties;
import com.digitalwallet.infrastructure.kafka.event.WalletEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("!test")
@RequiredArgsConstructor
public class WalletEventProducer {

    private final KafkaTemplate<String, WalletEvent> walletEventKafkaTemplate;
    private final KafkaProperties kafkaProperties;

    public void publish(WalletEvent event) {
        String key = event.getWalletId().toString();

        walletEventKafkaTemplate.send(kafkaProperties.getWalletEventsTopic(), key, event)
                .whenComplete((result, exception) -> {
                    if (exception != null) {
                        log.error("Failed to publish wallet event {} for transaction {}",
                                event.getEventType(), event.getTransactionId(), exception);
                    } else {
                        log.debug("Published wallet event {} to partition {}",
                                event.getEventType(), result.getRecordMetadata().partition());
                    }
                });
    }
}
