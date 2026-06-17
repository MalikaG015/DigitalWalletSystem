package com.digitalwallet.exception;

public class ConcurrencyException extends WalletException {

    public ConcurrencyException(String message) {
        super(ErrorCode.CONCURRENCY_CONFLICT, message);
    }
}
