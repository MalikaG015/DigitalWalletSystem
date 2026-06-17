package com.digitalwallet.service.impl;

import com.digitalwallet.domain.entity.Transaction;
import com.digitalwallet.domain.entity.Wallet;
import com.digitalwallet.domain.enums.TransactionStatus;
import com.digitalwallet.domain.enums.TransactionType;
import com.digitalwallet.domain.valueobject.Money;
import com.digitalwallet.exception.InvalidTransactionException;
import com.digitalwallet.repository.TransactionRepository;
import com.digitalwallet.service.TransactionService;
import com.digitalwallet.service.transaction.IdempotencyService;
import com.digitalwallet.service.transaction.TransactionContext;
import com.digitalwallet.service.transaction.WalletLockService;
import com.digitalwallet.service.transaction.strategy.TransactionProcessingStrategy;
import com.digitalwallet.service.transaction.strategy.TransactionStrategyRegistry;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final TransactionStrategyRegistry strategyRegistry;
    private final IdempotencyService idempotencyService;
    private final WalletLockService walletLockService;

    @Override
    @Transactional
    public Transaction credit(UUID walletId, BigDecimal amount, String referenceNumber, String description) {
        return processCredit(walletId, amount, referenceNumber, description);
    }

    @Override
    @Transactional
    public Transaction debit(UUID walletId, BigDecimal amount, String referenceNumber, String description) {
        return processDebit(walletId, amount, referenceNumber, description);
    }

    @Override
    @Transactional
    public Transaction transfer(
            UUID sourceWalletId,
            UUID targetWalletId,
            BigDecimal amount,
            String referenceNumber,
            String description
    ) {
        return processTransfer(sourceWalletId, targetWalletId, amount, referenceNumber, description);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Transaction> findById(UUID transactionId) {
        return transactionRepository.findById(transactionId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Transaction> findByReferenceNumber(String referenceNumber) {
        return transactionRepository.findByReferenceNumber(referenceNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Transaction> findByWalletId(UUID walletId) {
        return transactionRepository.findByWalletId(walletId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Transaction> findAllByWalletId(UUID walletId) {
        return transactionRepository.findAllByWalletId(walletId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Transaction> findByWalletIdAndStatus(UUID walletId, TransactionStatus status) {
        return transactionRepository.findByWalletIdAndStatus(walletId, status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Transaction> findByWalletIdAndType(UUID walletId, TransactionType type) {
        return transactionRepository.findByWalletIdAndType(walletId, type);
    }

    private Transaction processCredit(UUID walletId, BigDecimal amount, String referenceNumber, String description) {
        Wallet wallet = walletLockService.lockWallet(walletId);
        Money money = Money.of(normalizeAmount(amount), wallet.getBalance().getCurrency());

        Transaction existing = idempotencyService.resolveOrValidate(
                referenceNumber,
                TransactionType.CREDIT,
                wallet.getId().toString(),
                null,
                money.getAmount(),
                money.getCurrency()
        );
        if (existing != null) {
            return existing;
        }

        return executeStrategy(buildContext(TransactionType.CREDIT, wallet, null, money, referenceNumber, description));
    }

    private Transaction processDebit(UUID walletId, BigDecimal amount, String referenceNumber, String description) {
        Wallet wallet = walletLockService.lockWallet(walletId);
        Money money = Money.of(normalizeAmount(amount), wallet.getBalance().getCurrency());

        Transaction existing = idempotencyService.resolveOrValidate(
                referenceNumber,
                TransactionType.DEBIT,
                wallet.getId().toString(),
                null,
                money.getAmount(),
                money.getCurrency()
        );
        if (existing != null) {
            return existing;
        }

        return executeStrategy(buildContext(TransactionType.DEBIT, wallet, null, money, referenceNumber, description));
    }

    private Transaction processTransfer(
            UUID sourceWalletId,
            UUID targetWalletId,
            BigDecimal amount,
            String referenceNumber,
            String description
    ) {
        WalletLockService.LockedWalletPair lockedWallets = walletLockService.lockWalletPair(sourceWalletId, targetWalletId);
        Wallet sourceWallet = lockedWallets.resolve(sourceWalletId);
        Wallet targetWallet = lockedWallets.resolve(targetWalletId);
        if (!sourceWallet.getBalance().getCurrency().equals(targetWallet.getBalance().getCurrency())) {
            throw new InvalidTransactionException("Transfer requires both wallets to use the same currency");
        }

        Money money = Money.of(normalizeAmount(amount), sourceWallet.getBalance().getCurrency());

        Transaction existing = idempotencyService.resolveOrValidate(
                referenceNumber,
                TransactionType.TRANSFER,
                sourceWallet.getId().toString(),
                targetWallet.getId().toString(),
                money.getAmount(),
                money.getCurrency()
        );
        if (existing != null) {
            return existing;
        }

        return executeStrategy(
                buildContext(TransactionType.TRANSFER, sourceWallet, targetWallet, money, referenceNumber, description)
        );
    }

    private Transaction executeStrategy(TransactionContext context) {
        TransactionProcessingStrategy strategy = strategyRegistry.getStrategy(context.getType());
        try {
            return strategy.execute(context);
        } catch (DataIntegrityViolationException exception) {
            return idempotencyService.findExisting(context.getReferenceNumber())
                    .orElseThrow(() -> exception);
        }
    }

    private TransactionContext buildContext(
            TransactionType type,
            Wallet sourceWallet,
            Wallet targetWallet,
            Money amount,
            String referenceNumber,
            String description
    ) {
        return TransactionContext.builder()
                .type(type)
                .sourceWallet(sourceWallet)
                .targetWallet(targetWallet)
                .amount(amount)
                .referenceNumber(referenceNumber)
                .description(description)
                .build();
    }

    private BigDecimal normalizeAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException("Transaction amount must be greater than zero");
        }
        return amount.setScale(4, java.math.RoundingMode.HALF_UP);
    }
}
