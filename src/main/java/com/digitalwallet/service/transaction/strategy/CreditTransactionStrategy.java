package com.digitalwallet.service.transaction.strategy;

import com.digitalwallet.domain.enums.TransactionType;
import com.digitalwallet.repository.TransactionRepository;
import com.digitalwallet.repository.WalletRepository;
import com.digitalwallet.service.transaction.TransactionFactory;
import com.digitalwallet.service.transaction.TransactionLogService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class CreditTransactionStrategy extends AbstractTransactionStrategy {

    public CreditTransactionStrategy(
            TransactionRepository transactionRepository,
            WalletRepository walletRepository,
            TransactionFactory transactionFactory,
            TransactionLogService transactionLogService,
            ApplicationEventPublisher eventPublisher
    ) {
        super(transactionRepository, walletRepository, transactionFactory, transactionLogService, eventPublisher);
    }

    @Override
    public TransactionType supportedType() {
        return TransactionType.CREDIT;
    }

    @Override
    protected void applyBalanceChanges(com.digitalwallet.service.transaction.TransactionContext context) {
        context.getSourceWallet().credit(context.getAmount());
    }
}
