package com.digitalwallet.exception;

import com.digitalwallet.domain.valueobject.Money;
import java.util.UUID;

public class InsufficientBalanceException extends WalletException {

    public InsufficientBalanceException(UUID walletId, Money currentBalance, Money requestedAmount) {
        super(
                ErrorCode.INSUFFICIENT_BALANCE,
                String.format(
                        "Insufficient balance in wallet %s. Available: %s, requested: %s",
                        walletId,
                        currentBalance,
                        requestedAmount
                )
        );
    }
}
