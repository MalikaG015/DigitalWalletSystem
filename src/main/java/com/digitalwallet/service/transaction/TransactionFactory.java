package com.digitalwallet.service.transaction;

import com.digitalwallet.domain.entity.Transaction;
import com.digitalwallet.domain.enums.TransactionStatus;
import org.springframework.stereotype.Component;

@Component
public class TransactionFactory {

    public Transaction createPending(TransactionContext context) {
        return Transaction.builder()
                .wallet(context.getSourceWallet())
                .targetWallet(context.getTargetWallet())
                .type(context.getType())
                .status(TransactionStatus.PENDING)
                .amount(context.getAmount())
                .referenceNumber(context.getReferenceNumber())
                .description(context.getDescription())
                .build();
    }

    public void markCompleted(Transaction transaction) {
        transaction.setStatus(TransactionStatus.COMPLETED);
    }

    public void markFailed(Transaction transaction, String reason) {
        transaction.setStatus(TransactionStatus.FAILED);
        transaction.setFailureReason(reason);
    }
}
