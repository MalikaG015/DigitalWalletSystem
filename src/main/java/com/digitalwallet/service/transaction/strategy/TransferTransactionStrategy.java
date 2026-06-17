package com.digitalwallet.service.transaction.strategy;

import com.digitalwallet.domain.enums.TransactionType;
import com.digitalwallet.exception.InvalidTransactionException;
import com.digitalwallet.repository.TransactionRepository;
import com.digitalwallet.repository.WalletRepository;
import com.digitalwallet.service.transaction.TransactionContext;
import com.digitalwallet.service.transaction.TransactionFactory;
import com.digitalwallet.service.transaction.TransactionLogService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class TransferTransactionStrategy extends AbstractTransactionStrategy {

    public TransferTransactionStrategy(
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
        return TransactionType.TRANSFER;
    }

    @Override
    protected void validate(TransactionContext context) {
        super.validate(context);

        if (context.getTargetWallet() == null) {
            throw new InvalidTransactionException("Target wallet is required for transfer");
        }
        if (context.getSourceWallet().getId().equals(context.getTargetWallet().getId())) {
            throw new InvalidTransactionException("Source and target wallets must be different");
        }
        context.getTargetWallet().assertActive();
        context.getTargetWallet().assertSameCurrency(context.getAmount());
    }

    @Override
    protected void applyBalanceChanges(TransactionContext context) {
        context.getSourceWallet().debit(context.getAmount());
        context.getTargetWallet().credit(context.getAmount());
    }

    @Override
    protected void saveAdditionalWallets(TransactionContext context) {
        walletRepository.save(context.getTargetWallet());
    }
}
