package com.digitalwallet.service;

import com.digitalwallet.domain.entity.Transaction;
import com.digitalwallet.domain.enums.TransactionStatus;
import com.digitalwallet.domain.enums.TransactionType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionService {

    Transaction credit(UUID walletId, BigDecimal amount, String referenceNumber, String description);

    Transaction debit(UUID walletId, BigDecimal amount, String referenceNumber, String description);

    Transaction transfer(
            UUID sourceWalletId,
            UUID targetWalletId,
            BigDecimal amount,
            String referenceNumber,
            String description
    );

    Optional<Transaction> findById(UUID transactionId);

    Optional<Transaction> findByReferenceNumber(String referenceNumber);

    List<Transaction> findByWalletId(UUID walletId);

    List<Transaction> findAllByWalletId(UUID walletId);

    List<Transaction> findByWalletIdAndStatus(UUID walletId, TransactionStatus status);

    List<Transaction> findByWalletIdAndType(UUID walletId, TransactionType type);
}
