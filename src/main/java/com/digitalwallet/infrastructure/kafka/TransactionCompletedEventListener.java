package com.digitalwallet.infrastructure.kafka;

import com.digitalwallet.infrastructure.kafka.event.WalletEvent;
import com.digitalwallet.infrastructure.kafka.event.WalletEventType;
import com.digitalwallet.infrastructure.redis.WalletBalanceCacheService;
import com.digitalwallet.service.transaction.TransactionCompletedEvent;
import com.digitalwallet.domain.enums.TransactionType;
import com.digitalwallet.domain.valueobject.Money;
import java.time.Instant;
import java.util.UUID;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class TransactionCompletedEventListener {

    private final Optional<WalletEventProducer> walletEventProducer;
    private final WalletBalanceCacheService walletBalanceCacheService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTransactionCompleted(TransactionCompletedEvent event) {
        publishWalletEvent(event);
        invalidateAndRefreshCache(event);
    }

    private void publishWalletEvent(TransactionCompletedEvent event) {
        WalletEvent walletEvent = WalletEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(mapEventType(event.getType()))
                .transactionId(event.getTransactionId())
                .walletId(event.getSourceWalletId())
                .userId(event.getSourceUserId())
                .targetWalletId(event.getTargetWalletId())
                .targetUserId(event.getTargetUserId())
                .amount(event.getAmount())
                .currency(event.getCurrency())
                .referenceNumber(event.getReferenceNumber())
                .occurredAt(Instant.now())
                .build();

        walletEventProducer.ifPresent(producer -> producer.publish(walletEvent));
    }

    private void invalidateAndRefreshCache(TransactionCompletedEvent event) {
        walletBalanceCacheService.invalidate(event.getSourceWalletId());
        walletBalanceCacheService.cacheBalance(
                event.getSourceWalletId(),
                Money.of(event.getSourceBalanceAfter(), event.getCurrency())
        );

        if (event.getTargetWalletId() != null) {
            walletBalanceCacheService.invalidate(event.getTargetWalletId());
            walletBalanceCacheService.cacheBalance(
                    event.getTargetWalletId(),
                    Money.of(event.getTargetBalanceAfter(), event.getCurrency())
            );
        }
    }

    private WalletEventType mapEventType(TransactionType type) {
        return switch (type) {
            case CREDIT -> WalletEventType.WALLET_CREDITED;
            case DEBIT -> WalletEventType.WALLET_DEBITED;
            case TRANSFER -> WalletEventType.MONEY_TRANSFERRED;
        };
    }
}
