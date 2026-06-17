package com.digitalwallet.service.transaction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.digitalwallet.domain.entity.Transaction;
import com.digitalwallet.domain.entity.Wallet;
import com.digitalwallet.domain.enums.TransactionStatus;
import com.digitalwallet.domain.enums.TransactionType;
import com.digitalwallet.domain.valueobject.Money;
import com.digitalwallet.exception.DuplicateTransactionException;
import com.digitalwallet.repository.TransactionRepository;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IdempotencyServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private IdempotencyService idempotencyService;

    @Test
    void shouldReturnExistingTransactionForMatchingPayload() {
        UUID sourceWalletId = UUID.randomUUID();
        UUID targetWalletId = UUID.randomUUID();

        Wallet sourceWallet = Wallet.builder().build();
        sourceWallet.setId(sourceWalletId);
        Wallet targetWallet = Wallet.builder().build();
        targetWallet.setId(targetWalletId);

        Transaction existing = Transaction.builder()
                .type(TransactionType.TRANSFER)
                .status(TransactionStatus.COMPLETED)
                .referenceNumber("transfer-001")
                .wallet(sourceWallet)
                .targetWallet(targetWallet)
                .amount(Money.of(new BigDecimal("10.0000"), "USD"))
                .build();
        existing.setId(UUID.randomUUID());

        when(transactionRepository.findByReferenceNumber("transfer-001")).thenReturn(Optional.of(existing));

        Transaction result = idempotencyService.resolveOrValidate(
                "transfer-001",
                TransactionType.TRANSFER,
                sourceWalletId.toString(),
                targetWalletId.toString(),
                new BigDecimal("10.0000"),
                "USD"
        );

        assertThat(result).isEqualTo(existing);
    }

    @Test
    void shouldThrowWhenReferenceExistsWithDifferentPayload() {
        UUID sourceWalletId = UUID.randomUUID();
        UUID targetWalletId = UUID.randomUUID();

        Wallet sourceWallet = Wallet.builder().build();
        sourceWallet.setId(sourceWalletId);
        Wallet targetWallet = Wallet.builder().build();
        targetWallet.setId(targetWalletId);

        Transaction existing = Transaction.builder()
                .type(TransactionType.TRANSFER)
                .status(TransactionStatus.COMPLETED)
                .referenceNumber("transfer-001")
                .wallet(sourceWallet)
                .targetWallet(targetWallet)
                .amount(Money.of(new BigDecimal("5.0000"), "USD"))
                .build();
        existing.setId(UUID.randomUUID());

        when(transactionRepository.findByReferenceNumber("transfer-001")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> idempotencyService.resolveOrValidate(
                "transfer-001",
                TransactionType.TRANSFER,
                sourceWalletId.toString(),
                targetWalletId.toString(),
                new BigDecimal("10.0000"),
                "USD"
        )).isInstanceOf(DuplicateTransactionException.class);

        verify(transactionRepository, never()).save(any());
    }
}
