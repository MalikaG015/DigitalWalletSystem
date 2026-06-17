package com.digitalwallet.infrastructure.kafka;

import com.digitalwallet.config.KafkaProperties;
import com.digitalwallet.infrastructure.kafka.event.WalletEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("!test")
@RequiredArgsConstructor
public class WalletEventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(
            topics = "${app.kafka.wallet-events-topic}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "walletEventKafkaListenerContainerFactory"
    )
    public void consume(WalletEvent event) {
        notificationService.notify(event);
    }

    @KafkaListener(
            topics = "${app.kafka.wallet-events-dlt-topic}",
            groupId = "${spring.kafka.consumer.group-id}-dlt"
    )
    public void consumeDeadLetter(WalletEvent event) {
        log.error("DLQ received wallet event: type={}, transactionId={}, reference={}",
                event.getEventType(), event.getTransactionId(), event.getReferenceNumber());
    }
}
