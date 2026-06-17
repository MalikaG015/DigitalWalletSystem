package com.digitalwallet.service.transaction;

import com.digitalwallet.domain.entity.Transaction;
import com.digitalwallet.domain.enums.TransactionType;
import com.digitalwallet.exception.DuplicateTransactionException;
import com.digitalwallet.repository.TransactionRepository;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class IdempotencyService {

    private final TransactionRepository transactionRepository;

    public Optional<Transaction> findExisting(String referenceNumber) {
        return transactionRepository.findByReferenceNumber(referenceNumber);
    }

    public Transaction resolveOrValidate(
            String referenceNumber,
            TransactionType expectedType,
            String expectedSourceWalletId,
            String expectedTargetWalletId,
            BigDecimal expectedAmount,
            String expectedCurrency
    ) {
        Optional<Transaction> existing = findExisting(referenceNumber);
        if (existing.isEmpty()) {
            return null;
        }

        Transaction transaction = existing.get();
        if (!matches(transaction, expectedType, expectedSourceWalletId, expectedTargetWalletId, expectedAmount, expectedCurrency)) {
            throw new DuplicateTransactionException(referenceNumber);
        }
        return transaction;
    }

    private boolean matches(
            Transaction transaction,
            TransactionType expectedType,
            String expectedSourceWalletId,
            String expectedTargetWalletId,
            BigDecimal expectedAmount,
            String expectedCurrency
    ) {
        if (transaction.getType() != expectedType) {
            return false;
        }
        if (!Objects.equals(transaction.getWallet().getId().toString(), expectedSourceWalletId)) {
            return false;
        }
        if (expectedTargetWalletId == null) {
            if (transaction.getTargetWallet() != null) {
                return false;
            }
        } else if (transaction.getTargetWallet() == null
                || !Objects.equals(transaction.getTargetWallet().getId().toString(), expectedTargetWalletId)) {
            return false;
        }
        return transaction.getAmount().getAmount().compareTo(expectedAmount) == 0
                && transaction.getAmount().getCurrency().equals(expectedCurrency);
    }
}
