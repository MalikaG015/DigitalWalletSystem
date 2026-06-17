package com.digitalwallet.service.transaction;

import com.digitalwallet.domain.entity.Transaction;
import com.digitalwallet.domain.entity.TransactionLog;
import com.digitalwallet.repository.TransactionLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransactionLogService {

    private static final String EVENT_INITIATED = "INITIATED";
    private static final String EVENT_COMPLETED = "COMPLETED";
    private static final String EVENT_FAILED = "FAILED";

    private final TransactionLogRepository transactionLogRepository;

    public void logInitiated(Transaction transaction) {
        persist(transaction, EVENT_INITIATED, "Transaction initiated");
    }

    public void logCompleted(Transaction transaction) {
        persist(transaction, EVENT_COMPLETED, "Transaction completed successfully");
    }

    public void logFailed(Transaction transaction, String reason) {
        persist(transaction, EVENT_FAILED, "Transaction failed: " + reason);
    }

    private void persist(Transaction transaction, String eventType, String message) {
        TransactionLog log = TransactionLog.builder()
                .transaction(transaction)
                .eventType(eventType)
                .message(message)
                .build();
        transactionLogRepository.save(log);
    }
}
