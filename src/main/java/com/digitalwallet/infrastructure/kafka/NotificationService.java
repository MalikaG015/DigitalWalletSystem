package com.digitalwallet.infrastructure.kafka;

import com.digitalwallet.infrastructure.kafka.event.WalletEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class NotificationService {

    public void notify(WalletEvent event) {
        log.info(
                "[NOTIFICATION] {} | user={} wallet={} amount={} {} ref={} txn={}",
                event.getEventType(),
                event.getUserId(),
                event.getWalletId(),
                event.getAmount(),
                event.getCurrency(),
                event.getReferenceNumber(),
                event.getTransactionId()
        );

        if (event.getTargetUserId() != null) {
            log.info(
                    "[NOTIFICATION] Transfer target user={} wallet={}",
                    event.getTargetUserId(),
                    event.getTargetWalletId()
            );
        }
    }
}
