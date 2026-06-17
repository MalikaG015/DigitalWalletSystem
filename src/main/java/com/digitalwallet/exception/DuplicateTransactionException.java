package com.digitalwallet.exception;

public class DuplicateTransactionException extends WalletException {

    public DuplicateTransactionException(String referenceNumber) {
        super(
                ErrorCode.DUPLICATE_TRANSACTION,
                "Transaction with idempotency key already exists with different parameters: " + referenceNumber
        );
    }
}
