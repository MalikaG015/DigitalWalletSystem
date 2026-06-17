package com.digitalwallet.service.transaction.strategy;

import com.digitalwallet.domain.entity.Transaction;
import com.digitalwallet.domain.enums.TransactionType;
import com.digitalwallet.exception.InvalidTransactionException;
import com.digitalwallet.repository.TransactionRepository;
import com.digitalwallet.repository.WalletRepository;
import com.digitalwallet.service.transaction.TransactionContext;
import com.digitalwallet.service.transaction.TransactionFactory;
import com.digitalwallet.service.transaction.TransactionLogService;
import com.digitalwallet.service.transaction.TransactionCompletedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public abstract class AbstractTransactionStrategy implements TransactionProcessingStrategy {

    protected final TransactionRepository transactionRepository;
    protected final WalletRepository walletRepository;
    protected final TransactionFactory transactionFactory;
    protected final TransactionLogService transactionLogService;
    protected final ApplicationEventPublisher eventPublisher;

    @Override
    public Transaction execute(TransactionContext context) {
        validate(context);

        Transaction transaction = transactionFactory.createPending(context);
        transaction = transactionRepository.save(transaction);
        transactionLogService.logInitiated(transaction);

        try {
            applyBalanceChanges(context);
            transactionFactory.markCompleted(transaction);
            transaction = transactionRepository.save(transaction);
            walletRepository.save(context.getSourceWallet());
            saveAdditionalWallets(context);
            transactionLogService.logCompleted(transaction);
            eventPublisher.publishEvent(TransactionCompletedEvent.from(context, transaction));
            return transaction;
        } catch (RuntimeException exception) {
            transactionFactory.markFailed(transaction, exception.getMessage());
            transactionRepository.save(transaction);
            transactionLogService.logFailed(transaction, exception.getMessage());
            throw exception;
        }
    }

    protected void validate(TransactionContext context) {
        if (context.getAmount() == null || !context.getAmount().isPositive()) {
            throw new InvalidTransactionException("Transaction amount must be greater than zero");
        }
        context.getSourceWallet().assertActive();
        context.getSourceWallet().assertSameCurrency(context.getAmount());
    }

    protected abstract void applyBalanceChanges(TransactionContext context);

    protected void saveAdditionalWallets(TransactionContext context) {
        // overridden by transfer strategy
    }
}
