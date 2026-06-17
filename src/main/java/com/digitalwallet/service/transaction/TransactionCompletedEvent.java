package com.digitalwallet.service.transaction;

import com.digitalwallet.domain.enums.TransactionType;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TransactionCompletedEvent {

    private final UUID transactionId;
    private final TransactionType type;
    private final String referenceNumber;
    private final BigDecimal amount;
    private final String currency;
    private final UUID sourceWalletId;
    private final UUID sourceUserId;
    private final BigDecimal sourceBalanceAfter;
    private final UUID targetWalletId;
    private final UUID targetUserId;
    private final BigDecimal targetBalanceAfter;

    public static TransactionCompletedEvent from(TransactionContext context, com.digitalwallet.domain.entity.Transaction transaction) {
        var sourceWallet = context.getSourceWallet();
        var targetWallet = context.getTargetWallet();

        return TransactionCompletedEvent.builder()
                .transactionId(transaction.getId())
                .type(transaction.getType())
                .referenceNumber(transaction.getReferenceNumber())
                .amount(transaction.getAmount().getAmount())
                .currency(transaction.getAmount().getCurrency())
                .sourceWalletId(sourceWallet.getId())
                .sourceUserId(sourceWallet.getUser().getId())
                .sourceBalanceAfter(sourceWallet.getBalance().getAmount())
                .targetWalletId(targetWallet != null ? targetWallet.getId() : null)
                .targetUserId(targetWallet != null ? targetWallet.getUser().getId() : null)
                .targetBalanceAfter(targetWallet != null ? targetWallet.getBalance().getAmount() : null)
                .build();
    }
}
