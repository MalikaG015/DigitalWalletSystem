package com.digitalwallet.infrastructure.kafka.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalletEvent {

    private String eventId;
    private WalletEventType eventType;
    private UUID transactionId;
    private UUID walletId;
    private UUID targetWalletId;
    private UUID userId;
    private UUID targetUserId;
    private BigDecimal amount;
    private String currency;
    private String referenceNumber;
    private Instant occurredAt;
}
