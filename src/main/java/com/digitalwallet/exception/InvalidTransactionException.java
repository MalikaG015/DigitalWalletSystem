package com.digitalwallet.exception;

public class InvalidTransactionException extends WalletException {

    public InvalidTransactionException(String message) {
        super(ErrorCode.INVALID_TRANSACTION, message);
    }
}
